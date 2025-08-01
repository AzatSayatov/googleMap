package com.example.map.helper

import android.content.Context
import android.location.Geocoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.Locale

object Helper {
    suspend fun getNearbyPlaces(
        latitude: Double,
        longitude: Double,
        apiKey: String
    ): List<String> = withContext(Dispatchers.IO) {
        val client = OkHttpClient()
        val url = "https://maps.googleapis.com/maps/api/geocode/json?latlng=$latitude,$longitude&key=$apiKey"

        val request = Request.Builder()
            .url(url)
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw Exception("Unexpected code $response")

            val responseData = response.body?.string() ?: ""
            val json = JSONObject(responseData)
            val results = json.getJSONArray("results")

            val placeNames = mutableListOf<String>()
            for (i in 0 until results.length()) {
                val place = results.getJSONObject(i)
                placeNames.add(place.getString("name"))
            }
            placeNames
        }
    }
}
