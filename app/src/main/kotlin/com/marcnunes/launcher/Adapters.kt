package com.marcnunes.launcher

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.GridView
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

interface HomeListener {
    fun onAppClick(app: AppEntry)
    fun onAppLongClick(app: AppEntry, anchor: View)
    fun onFolderClick(folder: LauncherLayout.HomeItem.Folder)
    fun onFolderLongClick(folder: LauncherLayout.HomeItem.Folder, anchor: View)
}

class HomePagerAdapter(
    private val appOf: (String) -> AppEntry?,
    private val listener: HomeListener
) : RecyclerView.Adapter<HomePagerAdapter.PageViewHolder>() {

    private var pages: List<List<LauncherLayout.HomeItem>> = emptyList()

    class PageViewHolder(val grid: GridView) : RecyclerView.ViewHolder(grid)

    fun submit(pages: List<List<LauncherLayout.HomeItem>>) {
        this.pages = pages
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = pages.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PageViewHolder {
        val grid = LayoutInflater.from(parent.context)
            .inflate(R.layout.page_home, parent, false) as GridView
        return PageViewHolder(grid)
    }

    override fun onBindViewHolder(holder: PageViewHolder, position: Int) {
        holder.grid.adapter = HomeGridAdapter(pages[position], appOf, listener)
    }
}

class HomeGridAdapter(
    private val items: List<LauncherLayout.HomeItem>,
    private val appOf: (String) -> AppEntry?,
    private val listener: HomeListener
) : BaseAdapter() {

    override fun getCount(): Int = items.size
    override fun getItem(position: Int): Any = items[position]
    override fun getItemId(position: Int): Long = position.toLong()
    override fun getViewTypeCount(): Int = 2
    override fun getItemViewType(position: Int): Int =
        if (items[position] is LauncherLayout.HomeItem.Folder) 1 else 0

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val context = parent.context
        val item = items[position]
        if (item is LauncherLayout.HomeItem.Folder) {
            val view = convertView
                ?: LayoutInflater.from(context).inflate(R.layout.item_home_folder, parent, false)
            val slots = listOf(R.id.slot_1, R.id.slot_2, R.id.slot_3, R.id.slot_4)
            slots.forEachIndexed { index, id ->
                val iconView = view.findViewById<ImageView>(id)
                val app = item.keys.getOrNull(index)?.let { appOf(it) }
                iconView.setImageDrawable(app?.icon)
                iconView.visibility = if (app == null) View.INVISIBLE else View.VISIBLE
            }
            view.findViewById<TextView>(R.id.item_label).text = item.name
            view.setOnClickListener { listener.onFolderClick(item) }
            view.setOnLongClickListener { listener.onFolderLongClick(item, view); true }
            return view
        }
        val key = (item as LauncherLayout.HomeItem.App).key
        val app = appOf(key)
        val view = convertView
            ?: LayoutInflater.from(context).inflate(R.layout.item_home_app, parent, false)
        if (app == null) {
            view.visibility = View.INVISIBLE
            return view
        }
        view.visibility = View.VISIBLE
        view.findViewById<ImageView>(R.id.app_icon).setImageDrawable(app.icon)
        view.findViewById<TextView>(R.id.item_label).text = app.label
        view.setOnClickListener { listener.onAppClick(app) }
        view.setOnLongClickListener { listener.onAppLongClick(app, view); true }
        return view
    }
}

class FolderAppsAdapter(val items: List<AppEntry>) : BaseAdapter() {

    override fun getCount(): Int = items.size
    override fun getItem(position: Int): AppEntry = items[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView
            ?: LayoutInflater.from(parent.context).inflate(R.layout.item_home_app, parent, false)
        val app = items[position]
        view.findViewById<ImageView>(R.id.app_icon).setImageDrawable(app.icon)
        view.findViewById<TextView>(R.id.item_label).text = app.label
        return view
    }
}

class DrawerAdapter(
    private val rows: List<Row>,
    private val listener: Listener
) : BaseAdapter() {

    sealed class Row {
        data class Header(val title: String) : Row()
        data class App(val app: AppEntry) : Row()
    }

    interface Listener {
        fun onDrawerAppClick(app: AppEntry)
        fun onDrawerAppLongClick(app: AppEntry, anchor: View)
    }

    override fun getCount(): Int = rows.size
    override fun getItem(position: Int): Row = rows[position]
    override fun getItemId(position: Int): Long = position.toLong()
    override fun getViewTypeCount(): Int = 2
    override fun getItemViewType(position: Int): Int =
        if (rows[position] is Row.Header) 1 else 0

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val row = rows[position]
        if (row is Row.Header) {
            val view = convertView
                ?: LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_drawer_header, parent, false)
            (view as TextView).text = row.title
            return view
        }
        val app = (row as Row.App).app
        val view = convertView
            ?: LayoutInflater.from(parent.context).inflate(R.layout.item_home_app, parent, false)
        view.findViewById<ImageView>(R.id.app_icon).setImageDrawable(app.icon)
        view.findViewById<TextView>(R.id.item_label).text = app.label
        view.setOnClickListener { listener.onDrawerAppClick(app) }
        view.setOnLongClickListener { listener.onDrawerAppLongClick(app, view); true }
        return view
    }
}
