package com.example.util

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

data class LocationResultData(
    val lat: String,
    val lng: String,
    val addressHint: String?
)

object LocationHelper {

    @SuppressLint("MissingPermission")
    suspend fun fetchBestLastKnownLocation(context: Context): LocationResultData? =
        withContext(Dispatchers.IO) {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                ?: return@withContext null

            val providers = listOf(
                LocationManager.GPS_PROVIDER,
                LocationManager.NETWORK_PROVIDER,
                LocationManager.PASSIVE_PROVIDER
            )

            val best: Location? = providers.mapNotNull { provider ->
                runCatching {
                    if (lm.isProviderEnabled(provider)) lm.getLastKnownLocation(provider) else null
                }.getOrNull()
            }.maxByOrNull { it.time }

            best ?: return@withContext null

            val addressHint = runCatching {
                @Suppress("DEPRECATION")
                val list = Geocoder(context, Locale("id", "ID"))
                    .getFromLocation(best.latitude, best.longitude, 1)
                list?.firstOrNull()?.let { addr ->
                    listOfNotNull(
                        addr.thoroughfare,
                        addr.subLocality,
                        addr.locality
                    ).joinToString(", ").ifBlank { null }
                }
            }.getOrNull()

            LocationResultData(
                lat = String.format(Locale.US, "%.6f", best.latitude),
                lng = String.format(Locale.US, "%.6f", best.longitude),
                addressHint = addressHint
            )
        }
}
