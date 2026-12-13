package iticbcn.appmototrack.utils

import android.content.Context
import iticbcn.appmototrack.models.Reminder
import org.json.JSONArray
import org.json.JSONObject

object RemindersStorage {

    private const val PREFS_NAME = "RemindersData"
    private const val KEY_REMINDERS = "reminders"

    fun getAll(context: Context): MutableList<Reminder> {
        val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!preferences.contains(KEY_REMINDERS)) {
            seedDefaults(context)
        }

        val json = preferences.getString(KEY_REMINDERS, "[]")
        val array = JSONArray(json)
        val reminders = mutableListOf<Reminder>()

        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)
            reminders.add(
                Reminder(
                    id = item.optString("id", System.currentTimeMillis().toString()),
                    subject = item.optString("subject", item.optString("title", "")),
                    description = item.optString("description", ""),
                    date = item.optString("date", ""),
                    time = item.optString("time", ""),
                    motorcycle = item.optString("motorcycle", ""),
                    category = item.optString("category", "General")
                )
            )
        }
        return reminders
    }

    fun saveAll(context: Context, reminders: List<Reminder>) {
        val array = JSONArray()
        for (reminder in reminders) {
            val item = JSONObject().apply {
                put("id", reminder.id)
                put("subject", reminder.subject)
                put("description", reminder.description)
                put("date", reminder.date)
                put("time", reminder.time)
                put("motorcycle", reminder.motorcycle)
                put("category", reminder.category)
            }
            array.put(item)
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_REMINDERS, array.toString())
            .commit()
    }

    fun add(context: Context, reminder: Reminder) {
        val list = getAll(context)
        list.add(0, reminder)
        saveAll(context, list)
    }

    fun delete(context: Context, id: String) {
        val list = getAll(context)
        list.removeAll { it.id == id }
        saveAll(context, list)
    }

    private fun seedDefaults(context: Context) {
        val today = DateUtils.getCurrentDateFormatted()
        val defaults = listOf(
            Reminder("1", "Cambio de aceite de motor", "Revisar nivel y filtro", today, "10:00", "Yamaha YZF-R1"),
            Reminder("2", "Revisión líquido de frenos delantero", "", today, "", "Yamaha YZF-R1"),
            Reminder("3", "Revisión líquido de frenos trasero", "", today, "", "Yamaha YZF-R1"),
            Reminder("4", "Inspección presión de neumáticos", "2.5 bar delante, 2.9 bar detrás", today, "09:00", "Yamaha YZF-R1"),
            Reminder("5", "Tensado y engrase de cadena", "", today, "", "Yamaha YZF-R1")
        )
        saveAll(context, defaults)
    }
}
