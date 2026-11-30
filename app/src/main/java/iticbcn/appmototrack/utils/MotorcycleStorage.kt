package iticbcn.appmototrack.utils

import android.content.Context
import iticbcn.appmototrack.models.Motorcycle
import org.json.JSONArray
import org.json.JSONObject

object MotorcycleStorage {

    private const val PREFS_NAME = "MotorcyclesData"
    private const val KEY_MOTORCYCLES = "motorcycles"

    private fun getPreferences(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getMotorcycles(context: Context): MutableList<Motorcycle> {
        val json = getPreferences(context)
            .getString(KEY_MOTORCYCLES, "[]") ?: "[]"

        val array = JSONArray(json)
        val motorcycles = mutableListOf<Motorcycle>()

        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)

            motorcycles.add(
                Motorcycle(
                    id = item.getString("id"),
                    name = item.getString("name"),
                    type = item.getString("type"),
                    imageUri = item.optString("imageUri").takeIf { it.isNotEmpty() },
                    totalKm = item.optString("totalKm"),
                    tripA = item.optString("tripA"),
                    tripB = item.optString("tripB"),
                    oilKm = item.optString("oilKm"),
                    rearBrakeKm = item.optString("rearBrakeKm"),
                    frontBrakeKm = item.optString("frontBrakeKm")
                )
            )
        }

        return motorcycles
    }

    fun saveMotorcycles(context: Context, motorcycles: List<Motorcycle>) {
        val array = JSONArray()

        for (motorcycle in motorcycles) {
            val item = JSONObject().apply {
                put("id", motorcycle.id)
                put("name", motorcycle.name)
                put("type", motorcycle.type)
                put("imageUri", motorcycle.imageUri ?: "")
                put("totalKm", motorcycle.totalKm)
                put("tripA", motorcycle.tripA)
                put("tripB", motorcycle.tripB)
                put("oilKm", motorcycle.oilKm)
                put("rearBrakeKm", motorcycle.rearBrakeKm)
                put("frontBrakeKm", motorcycle.frontBrakeKm)
            }

            array.put(item)
        }

        getPreferences(context).edit()
            .putString(KEY_MOTORCYCLES, array.toString())
            .apply()
    }

    fun addMotorcycle(context: Context, motorcycle: Motorcycle) {
        val motorcycles = getMotorcycles(context)
        motorcycles.add(motorcycle)
        saveMotorcycles(context, motorcycles)
    }
}
