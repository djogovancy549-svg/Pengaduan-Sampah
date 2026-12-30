package com.example.util

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Looper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

data class LocationResultData(
    val lat: String,
    val lng: String,
    val addressHint: String?
)

object LocationHelper {

    /**
     * Fetches the freshest accurate coordinates from the complainant's phone:
     * 1. Attempts a live single location fix (API 30+ getCurrentLocation, or legacy requestSingleUpdate)
     *    across GPS / Network providers with a short timeout.
     * 2. Falls back to best last-known location if a fresh fix isn't returned in time.
     * 3. Reverse-geocodes an Indonesian address hint when available.
     */
    @SuppressLint("MissingPermission")
    suspend fun fetchBestLocation(context: Context): LocationResultData? =
        withContext(Dispatchers.IO) {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                ?: return@withContext null

            val enabledProviders = listOf(
                LocationManager.GPS_PROVIDER,
                LocationManager.NETWORK_PROVIDER
            ).filter { provider ->
                runCatching { lm.isProviderEnabled(provider) }.getOrDefault(false)
            }

            // Try live fresh fix first (up to 7 seconds)
            val freshLocation: Location? = withTimeoutOrNull(7000L) {
                var result: Location? = null
                for (provider in enabledProviders) {
                    val candidate = requestFreshLocation(lm, provider)
                    if (candidate != null) {
                        result = candidate
                        break
                    }
                }
                result
            }

            val best: Location? = freshLocation ?: run {
                val allProviders = listOf(
                    LocationManager.GPS_PROVIDER,
                    LocationManager.NETWORK_PROVIDER,
                    LocationManager.PASSIVE_PROVIDER
                )
                allProviders.mapNotNull { provider ->
                    runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
                }.maxByOrNull { it.time }
            }

            best ?: return@withContext null

            val addressHint = runCatching {
                @Suppress("DEPRECATION")
                val list = Geocoder(context, Locale("id", "ID"))
                    .getFromLocation(best.latitude, best.longitude, 1)
                list?.firstOrNull()?.let { addr ->
                    listOfNotNull(
                        addr.thoroughfare,
                        addr.subLocality,
                        addr.locality,
                        addr.subAdminArea
                    ).distinct().joinToString(", ").ifBlank { null }
                }
            }.getOrNull()

            LocationResultData(
                lat = String.format(Locale.US, "%.6f", best.latitude),
                lng = String.format(Locale.US, "%.6f", best.longitude),
                addressHint = addressHint
            )
        }

    @SuppressLint("MissingPermission")
    private suspend fun requestFreshLocation(
        lm: LocationManager,
        provider: String
    ): Location? = withTimeoutOrNull(4500L) {
        suspendCancellableCoroutine { cont ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val signal = CancellationSignal()
                cont.invokeOnCancellation { signal.cancel() }
                runCatching {
                    lm.getCurrentLocation(
                        provider,
                        signal,
                        { runnable -> runnable.run() },
                        { loc -> if (cont.isActive) cont.resume(loc) }
                    )
                }.onFailure {
                    if (cont.isActive) cont.resume(null)
                }
            } else {
                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        runCatching { lm.removeUpdates(this) }
                        if (cont.isActive) cont.resume(location)
                    }
                    @Deprecated("Deprecated in Java")
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                }
                cont.invokeOnCancellation { runCatching { lm.removeUpdates(listener) } }
                runCatching {
                    @Suppress("DEPRECATION")
                    lm.requestSingleUpdate(provider, listener, Looper.getMainLooper())
                }.onFailure {
                    if (cont.isActive) cont.resume(null)
                }
            }
        }
    }
}
