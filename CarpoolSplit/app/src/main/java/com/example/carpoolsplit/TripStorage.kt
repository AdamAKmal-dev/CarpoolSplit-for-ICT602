package com.example.carpoolsplit

import android.content.Context

data class SavedTrip(
    val distanceKm: String,
    val tripType: String,
    val vehicle: String,
    val people: Int,
    val total: String,
    val perPerson: String,
    val perKm: String,
    val recommendation: String,
    val savedAt: Long
)

object TripStorage {
    private const val PREFS = "carpoolsplit_prefs"

    fun save(context: Context, trip: SavedTrip) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("distance", trip.distanceKm)
            .putString("tripType", trip.tripType)
            .putString("vehicle", trip.vehicle)
            .putInt("people", trip.people)
            .putString("total", trip.total)
            .putString("perPerson", trip.perPerson)
            .putString("perKm", trip.perKm)
            .putString("recommendation", trip.recommendation)
            .putLong("savedAt", trip.savedAt)
            .apply()
    }

    fun load(context: Context): SavedTrip? {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!p.contains("savedAt")) return null
        return SavedTrip(
            distanceKm = p.getString("distance", "") ?: "",
            tripType = p.getString("tripType", "") ?: "",
            vehicle = p.getString("vehicle", "") ?: "",
            people = p.getInt("people", 0),
            total = p.getString("total", "") ?: "",
            perPerson = p.getString("perPerson", "") ?: "",
            perKm = p.getString("perKm", "") ?: "",
            recommendation = p.getString("recommendation", "") ?: "",
            savedAt = p.getLong("savedAt", 0L)
        )
    }
}