package com.marcnunes.launcher

import android.app.Activity
import android.app.AlertDialog
import android.app.role.RoleManager
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.GridView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.viewpager2.widget.ViewPager2
import kotlin.math.abs
import kotlin.math.max

class MainActivity : Activity(), HomeListener, DrawerAdapter.Listener {

    private lateinit var allApps: List<AppEntry>
    private lateinit var appByKey: Map<String, AppEntry>
    private val layoutStore = LauncherLayout(this)
    private var homeItems = mutableListOf<LauncherLayout.HomeItem>()
    private var dockKeys = mutableListOf<String>()

    private lateinit var pager: ViewPager2
    private lateinit var pagerAdapter: HomePagerAdapter
    private lateinit var dotsLayout: LinearLayout
    private lateinit var emptyHome: TextView
    private lateinit var dockRow: LinearLayout
    private lateinit var drawer: ViewGroup
    private lateinit var drawerScrim: View
    private lateinit var drawerGrid: GridView
    private lateinit var searchInput: EditText
    private lateinit var sortToggle: ImageView
    private var drawerOpen = false
    private var colorSort = false
    private var rolePrompted = false

    private val gestureDetector by lazy {
        GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onFling(e1: MotionEvent?, e2: MotionEvent, vx: Float, vy: Float): Boolean {
                val dy = e2.y - (e1?.y ?: e2.y)
                if (abs(vy) > abs(vx)) {
                    if (dy < -140) {
                        openDrawer()
                        return true
                    }
                    if (dy > 140) {
                        closeDrawer()
                        return true
                    }
                }
                return false
            }
        })
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        applyInsets(findViewById(R.id.root))
        applyInsets(findViewById(R.id.drawer_content))

        allApps = loadApps()
        appByKey = allApps.associateBy { it.key() }
        restoreLayout()

        pager = findViewById(R.id.pager)
        pagerAdapter = HomePagerAdapter(appOf = { appByKey[it] }, listener = this)
        pager.adapter = pagerAdapter
        pager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) = renderDots()
        })

        dotsLayout = findViewById(R.id.page_dots)
        emptyHome = findViewById(R.id.empty_home)
        dockRow = findViewById(R.id.dock_row)
        drawer = findViewById(R.id.drawer)
        drawerScrim = findViewById(R.id.drawer_scrim)
        drawerGrid = findViewById(R.id.drawer_grid)
        searchInput = findViewById(R.id.search_input)
        sortToggle = findViewById(R.id.sort_toggle)

        drawer.visibility = View.GONE
        drawerScrim.visibility = View.GONE
        drawerScrim.alpha = 0f
        drawer.post { if (!drawerOpen) drawer.translationY = drawer.height.toFloat() }

        drawerScrim.setOnClickListener { closeDrawer() }
        sortToggle.setOnClickListener {
            colorSort = !colorSort
            sortToggle.alpha = if (colorSort) 1f else 0.55f
            refreshDrawer()
        }
        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) = refreshDrawer()
        })

        renderDock()
        rebuildPages()
        refreshDrawer()
        maybePromptDefaultLauncher()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        if (drawerOpen) closeDrawer()
        pager.post { pager.setCurrentItem(0, false) }
    }

    override fun onResume() {
        super.onResume()
        if (drawerOpen) closeDrawer()
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        gestureDetector.onTouchEvent(ev)
        return super.dispatchTouchEvent(ev)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (drawerOpen) closeDrawer() else moveTaskToBack(true)
    }

    private fun loadApps(): List<AppEntry> {
        val pm = packageManager
        val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return pm.queryIntentActivities(query, 0)
            .filter { it.activityInfo.packageName != packageName }
            .map { info ->
                val component =
                    ComponentName(info.activityInfo.packageName, info.activityInfo.name)
                val (hue, colorful) = AppEntry.hueOf(info.loadIcon(pm))
                AppEntry(
                    label = info.loadLabel(pm).toString(),
                    icon = info.loadIcon(pm),
                    component = component,
                    hue = hue,
                    isColorful = colorful
                )
            }
            .distinctBy { it.component.flattenToString() }
            .sortedBy { it.label.lowercase() }
    }

    private fun restoreLayout() {
        val snapshot = layoutStore.load()
        if (snapshot != null) {
            homeItems = snapshot.home.toMutableList()
            dockKeys = snapshot.dock.toMutableList()
        } else {
            dockKeys = allApps.take(DOCK_SIZE).map { it.key() }.toMutableList()
            homeItems = allApps.map { LauncherLayout.HomeItem.App(it.key()) }.toMutableList()
        }
    }

    private fun persist() = layoutStore.save(homeItems, dockKeys)

    private fun launch(app: AppEntry) {
        startActivity(
            Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)
                .setComponent(app.component)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        )
    }

    private fun openAppInfo(app: AppEntry) {
        startActivity(
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${app.component.packageName}")
            )
        )
    }

    private fun rebuildPages() {
        val resolved = homeItems.mapNotNull { item ->
            when (item) {
                is LauncherLayout.HomeItem.App ->
                    if (appByKey.containsKey(item.key)) item else null
                is LauncherLayout.HomeItem.Folder -> item
            }
        }
        emptyHome.visibility = if (resolved.isEmpty()) View.VISIBLE else View.GONE
        pagerAdapter.submit(resolved.chunked(PAGE_SIZE))
        renderDots()
    }

    private fun renderDots() {
        dotsLayout.removeAllViews()
        val count = pagerAdapter.itemCount
        if (count <= 1) {
            dotsLayout.visibility = View.GONE
            return
        }
        dotsLayout.visibility = View.VISIBLE
        for (i in 0 until count) {
            val dot = View(this)
            dot.setBackgroundResource(
                if (i == pager.currentItem) R.drawable.dot_active else R.drawable.dot_inactive
            )
            dotsLayout.addView(
                dot,
                LinearLayout.LayoutParams(dp(6), dp(6)).apply {
                    marginStart = dp(3)
                    marginEnd = dp(3)
                }
            )
        }
    }

    private fun renderDock() {
        dockRow.removeAllViews()
        dockKeys.mapNotNull { appByKey[it] }.take(DOCK_SIZE).forEach { app ->
            val view = layoutInflater.inflate(R.layout.item_dock_app, dockRow, false)
            view.findViewById<ImageView>(R.id.app_icon).setImageDrawable(app.icon)
            view.setOnClickListener { launch(app) }
            view.setOnLongClickListener { showHomeAppMenu(app, view); true }
            dockRow.addView(view)
        }
    }

    // --- HomeListener ---

    override fun onAppClick(app: AppEntry) = launch(app)

    override fun onAppLongClick(app: AppEntry, anchor: View) = showHomeAppMenu(app, anchor)

    override fun onFolderClick(folder: LauncherLayout.HomeItem.Folder) = showFolderDialog(folder)

    override fun onFolderLongClick(folder: LauncherLayout.HomeItem.Folder, anchor: View) =
        showFolderMenu(folder, anchor)

    // --- DrawerAdapter.Listener ---

    override fun onDrawerAppClick(app: AppEntry) = launch(app)

    override fun onDrawerAppLongClick(app: AppEntry, anchor: View) = showDrawerAppMenu(app, anchor)

    // --- Menus ---

    private fun showHomeAppMenu(app: AppEntry, anchor: View) {
        val popup = PopupMenu(this, anchor)
        popup.menu.add(0, MENU_OPEN, 0, getString(R.string.menu_open))
        popup.menu.add(0, MENU_APP_INFO, 0, getString(R.string.menu_app_info))
        popup.menu.add(
            0, MENU_DOCK, 0,
            getString(
                if (dockKeys.contains(app.key())) R.string.menu_remove_dock
                else R.string.menu_add_dock
            )
        )
        popup.menu.add(0, MENU_NEW_FOLDER, 0, getString(R.string.menu_new_folder))
        popup.menu.add(0, MENU_REMOVE_HOME, 0, getString(R.string.menu_remove_home))
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                MENU_OPEN -> launch(app)
                MENU_APP_INFO -> openAppInfo(app)
                MENU_DOCK -> {
                    if (dockKeys.contains(app.key())) dockKeys.remove(app.key())
                    else dockKeys.add(app.key())
                    persist()
                    renderDock()
                }
                MENU_NEW_FOLDER -> {
                    val index = homeItems.indexOfFirst {
                        it is LauncherLayout.HomeItem.App && it.key == app.key()
                    }
                    if (index >= 0) {
                        homeItems[index] = LauncherLayout.HomeItem.Folder(
                            getString(R.string.folder_default), listOf(app.key())
                        )
                    }
                    persist()
                    rebuildPages()
                }
                MENU_REMOVE_HOME -> {
                    homeItems.removeAll {
                        it is LauncherLayout.HomeItem.App && it.key == app.key()
                    }
                    persist()
                    rebuildPages()
                }
            }
            true
        }
        popup.show()
    }

    private fun showDrawerAppMenu(app: AppEntry, anchor: View) {
        val popup = PopupMenu(this, anchor)
        popup.menu.add(0, MENU_OPEN, 0, getString(R.string.menu_open))
        popup.menu.add(0, MENU_APP_INFO, 0, getString(R.string.menu_app_info))
        val onHome = homeItems.any {
            it is LauncherLayout.HomeItem.App && it.key == app.key()
        }
        if (!onHome) popup.menu.add(0, MENU_ADD_HOME, 0, getString(R.string.menu_add_home))
        if (!dockKeys.contains(app.key())) {
            popup.menu.add(0, MENU_DOCK, 0, getString(R.string.menu_add_dock))
        }
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                MENU_OPEN -> launch(app)
                MENU_APP_INFO -> openAppInfo(app)
                MENU_ADD_HOME -> {
                    homeItems.add(LauncherLayout.HomeItem.App(app.key()))
                    persist()
                    rebuildPages()
                }
                MENU_DOCK -> {
                    dockKeys.add(app.key())
                    persist()
                    renderDock()
                }
            }
            true
        }
        popup.show()
    }

    private fun showFolderMenu(folder: LauncherLayout.HomeItem.Folder, anchor: View) {
        val popup = PopupMenu(this, anchor)
        popup.menu.add(0, MENU_RENAME, 0, getString(R.string.menu_rename))
        popup.menu.add(0, MENU_DELETE_FOLDER, 0, getString(R.string.menu_delete_folder))
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                MENU_RENAME -> showFolderDialog(folder)
                MENU_DELETE_FOLDER -> {
                    val index = homeItems.indexOf(folder)
                    if (index >= 0) {
                        homeItems.removeAt(index)
                        homeItems.addAll(index, folder.keys.map { LauncherLayout.HomeItem.App(it) })
                    }
                    persist()
                    rebuildPages()
                }
            }
            true
        }
        popup.show()
    }

    private fun showFolderDialog(folder: LauncherLayout.HomeItem.Folder) {
        var keys = folder.keys.toMutableList()
        val view = layoutInflater.inflate(R.layout.dialog_folder, null)
        val nameEdit = view.findViewById<EditText>(R.id.folder_name)
        val grid = view.findViewById<GridView>(R.id.folder_grid)
        nameEdit.setText(folder.name)

        fun refresh() {
            grid.adapter = FolderAppsAdapter(keys.mapNotNull { appByKey[it] })
        }
        refresh()
        grid.setOnItemClickListener { _, _, position, _ ->
            (grid.adapter as FolderAppsAdapter).items.getOrNull(position)?.let { launch(it) }
        }
        view.findViewById<View>(R.id.folder_edit_apps).setOnClickListener {
            val labels = allApps.map { it.label }.toTypedArray()
            val checked = BooleanArray(allApps.size) { keys.contains(allApps[it].key()) }
            AlertDialog.Builder(this)
                .setTitle(getString(R.string.folder_pick_apps))
                .setMultiChoiceItems(labels, checked) { _, which, isChecked ->
                    val key = allApps[which].key()
                    if (isChecked && !keys.contains(key)) keys.add(key)
                    if (!isChecked) keys.removeAll { it == key }
                    refresh()
                }
                .setPositiveButton(android.R.string.ok, null)
                .show()
        }
        AlertDialog.Builder(this)
            .setView(view)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                val updated = LauncherLayout.HomeItem.Folder(
                    nameEdit.text.toString().ifBlank { getString(R.string.folder_default) },
                    keys.distinct()
                )
                val index = homeItems.indexOf(folder)
                if (index >= 0) homeItems[index] = updated else homeItems.add(updated)
                persist()
                rebuildPages()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    // --- Drawer ---

    private fun openDrawer() {
        if (drawerOpen) return
        drawerOpen = true
        drawer.translationY = drawer.height.toFloat()
        drawer.visibility = View.VISIBLE
        drawerScrim.visibility = View.VISIBLE
        drawer.animate().translationY(0f).setDuration(220).start()
        drawerScrim.animate().alpha(1f).setDuration(220).start()
        searchInput.setText("")
        refreshDrawer()
    }

    private fun closeDrawer() {
        if (!drawerOpen) return
        drawerOpen = false
        drawer.animate().translationY(drawer.height.toFloat()).setDuration(220)
            .withEndAction {
                if (!drawerOpen) {
                    drawer.visibility = View.GONE
                    drawerScrim.visibility = View.GONE
                }
            }
            .start()
        drawerScrim.animate().alpha(0f).setDuration(220).start()
    }

    private fun refreshDrawer() {
        val query = searchInput.text?.toString()?.trim().orEmpty()
        val apps = allApps.filter { query.isEmpty() || it.label.contains(query, ignoreCase = true) }
        val rows = if (colorSort && query.isEmpty()) {
            groupByColor(apps)
        } else {
            apps.map { DrawerAdapter.Row.App(it) }
        }
        drawerGrid.adapter = DrawerAdapter(rows, this)
    }

    private fun groupByColor(apps: List<AppEntry>): List<DrawerAdapter.Row> {
        val names = listOf(
            getString(R.string.color_red),
            getString(R.string.color_orange),
            getString(R.string.color_yellow),
            getString(R.string.color_green),
            getString(R.string.color_cyan),
            getString(R.string.color_blue),
            getString(R.string.color_purple),
            getString(R.string.color_pink)
        )
        fun bucket(app: AppEntry): Int =
            if (!app.isColorful) names.size
            else (((app.hue + 15) % 360) / 45).toInt().coerceIn(0, names.size - 1)

        val rows = mutableListOf<DrawerAdapter.Row>()
        apps.groupBy { bucket(it) }.toSortedMap().forEach { (bucketIndex, group) ->
            rows.add(
                DrawerAdapter.Row.Header(
                    if (bucketIndex == names.size) getString(R.string.color_gray)
                    else names[bucketIndex]
                )
            )
            group.sortedBy { it.label.lowercase() }
                .forEach { rows.add(DrawerAdapter.Row.App(it)) }
        }
        return rows
    }

    private fun applyInsets(view: View) {
        ViewCompat.setOnApplyWindowInsetsListener(view) { target, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
                        or WindowInsetsCompat.Type.displayCutout()
            )
            val imeBottom = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom
            target.setPadding(bars.left, bars.top, bars.right, max(bars.bottom, imeBottom))
            insets
        }
    }

    private fun maybePromptDefaultLauncher() {
        if (rolePrompted) return
        try {
            val roleManager = getSystemService(RoleManager::class.java) ?: return
            if (roleManager.isRoleAvailable(RoleManager.ROLE_HOME) &&
                !roleManager.isRoleHeld(RoleManager.ROLE_HOME)
            ) {
                rolePrompted = true
                startActivity(roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME))
            }
        } catch (e: Exception) {
            rolePrompted = true
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private companion object {
        const val PAGE_SIZE = 20
        const val DOCK_SIZE = 5
        const val MENU_OPEN = 1
        const val MENU_APP_INFO = 2
        const val MENU_DOCK = 3
        const val MENU_ADD_HOME = 4
        const val MENU_NEW_FOLDER = 5
        const val MENU_REMOVE_HOME = 6
        const val MENU_RENAME = 7
        const val MENU_DELETE_FOLDER = 8
    }
}
