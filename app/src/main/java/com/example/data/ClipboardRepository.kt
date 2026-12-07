package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

data class ClipboardItem(
    val id: String,
    val text: String,
    val timestamp: Long,
    val isPinned: Boolean = false
)

class ClipboardRepository(context: Context) {
    private val prefs = context.getSharedPreferences("glass_keyboard_clipboard", Context.MODE_PRIVATE)
    
    private val _items = MutableStateFlow<List<ClipboardItem>>(loadItems())
    val items: Flow<List<ClipboardItem>> = _items.asStateFlow()

    private fun loadItems(): List<ClipboardItem> {
        val jsonStr = prefs.getString("clip_list", "[]") ?: "[]"
        val list = mutableListOf<ClipboardItem>()
        try {
            val arr = JSONArray(jsonStr)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    ClipboardItem(
                        id = obj.optString("id", System.currentTimeMillis().toString()),
                        text = obj.optString("text", ""),
                        timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                        isPinned = obj.optBoolean("isPinned", false)
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        if (list.isEmpty()) {
            list.add(ClipboardItem("1", "Hello from Liquid Glass Keyboard!", System.currentTimeMillis(), true))
            list.add(ClipboardItem("2", "السلام عليكم - Welcome to Urdu & English typing!", System.currentTimeMillis() - 1000, false))
        }
        return list
    }

    fun addItem(text: String) {
        if (text.isBlank()) return
        val current = _items.value.toMutableList()
        // Check if already top
        if (current.isNotEmpty() && current[0].text == text) return
        // Remove duplicate if exists
        current.removeAll { it.text == text }
        current.add(0, ClipboardItem(System.currentTimeMillis().toString(), text, System.currentTimeMillis(), false))
        if (current.size > 50) current.removeAt(current.size - 1)
        save(current)
    }

    fun togglePin(id: String) {
        val current = _items.value.map {
            if (it.id == id) it.copy(isPinned = !it.isPinned) else it
        }
        save(current)
    }

    fun removeItem(id: String) {
        val current = _items.value.filter { it.id != id }
        save(current)
    }

    fun clearHistory() {
        val pinned = _items.value.filter { it.isPinned }
        save(pinned)
    }

    private fun save(list: List<ClipboardItem>) {
        _items.value = list
        try {
            val arr = JSONArray()
            for (item in list) {
                val obj = JSONObject().apply {
                    put("id", item.id)
                    put("text", item.text)
                    put("timestamp", item.timestamp)
                    put("isPinned", item.isPinned)
                }
                arr.put(obj)
            }
            prefs.edit().putString("clip_list", arr.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
