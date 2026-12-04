package com.marcnunes.launcher

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class LauncherLayout(context: Context) {

    sealed class HomeItem {
        data class App(val key: String) : HomeItem()
        data class Folder(val name: String, val keys: List<String>) : HomeItem()
    }

    data class Snapshot(val home: List<HomeItem>, val dock: List<String>)

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): Snapshot? {
        val raw = prefs.getString(KEY_LAYOUT, null) ?: return null
        return try {
            val root = JSONObject(raw)
            val home = mutableListOf<HomeItem>()
            val homeArray = root.getJSONArray("home")
            for (i in 0 until homeArray.length()) {
                val item = homeArray.getJSONObject(i)
                when (item.getString("type")) {
                    "app" -> home.add(HomeItem.App(item.getString("component")))
                    "folder" -> {
                        val keys = mutableListOf<String>()
                        val keysArray = item.getJSONArray("apps")
                        for (j in 0 until keysArray.length()) keys.add(keysArray.getString(j))
                        home.add(HomeItem.Folder(item.getString("name"), keys))
                    }
                }
            }
            val dock = mutableListOf<String>()
            val dockArray = root.getJSONArray("dock")
            for (i in 0 until dockArray.length()) dock.add(dockArray.getString(i))
            Snapshot(home, dock)
        } catch (e: Exception) {
            null
        }
    }

    fun save(home: List<HomeItem>, dock: List<String>) {
        val root = JSONObject()
        val homeArray = JSONArray()
        home.forEach { item ->
            when (item) {
                is HomeItem.App -> homeArray.put(
                    JSONObject().put("type", "app").put("component", item.key)
                )
                is HomeItem.Folder -> {
                    val keysArray = JSONArray()
                    item.keys.forEach { keysArray.put(it) }
                    homeArray.put(
                        JSONObject()
                            .put("type", "folder")
                            .put("name", item.name)
                            .put("apps", keysArray)
                    )
                }
            }
        }
        root.put("home", homeArray)
        val dockArray = JSONArray()
        dock.forEach { dockArray.put(it) }
        root.put("dock", dockArray)
        prefs.edit().putString(KEY_LAYOUT, root.toString()).apply()
    }

    private companion object {
        const val PREFS_NAME = "launcher_prefs"
        const val KEY_LAYOUT = "layout"
    }
}
