package com.example.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

sealed class GasResult {
    data class Success(val message: String) : GasResult()
    data class Error(val message: String) : GasResult()
}

class GasApiClient {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(45, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    /**
     * Checks whether the Google Apps Script Web App responds with "API SAPU aktif" on GET.
     */
    suspend fun pingEndpoint(rawUrl: String): GasResult = withContext(Dispatchers.IO) {
        val url = rawUrl.trim()
        if (!url.startsWith("https://")) {
            return@withContext GasResult.Error("URL harus diawali https:// (URL Web App Google Apps Script).")
        }
        try {
            val request = Request.Builder().url(url).get().build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (response.isSuccessful && body.contains("API SAPU", ignoreCase = true)) {
                    GasResult.Success("Terhubung: ${body.trim().take(80)}")
                } else if (response.isSuccessful) {
                    GasResult.Success("Server merespons (HTTP ${response.code}). Pastikan endpoint adalah URL /exec.")
                } else {
                    GasResult.Error("Server mengembalikan HTTP ${response.code}.")
                }
            }
        } catch (e: Exception) {
            GasResult.Error(e.localizedMessage ?: "Gagal terhubung ke server Apps Script.")
        }
    }

    /**
     * Sends a complaint using the exact form parameters expected by the user's GAS doPost(e):
     * action=lapor, nama, laporan, lat, lng, foto (optional data:image/jpeg;base64,...), alamat, hp.
     * Note: GAS automatically computes `kategori` (lunas / belum / tidak) from INDEX_Wajib Retribusi & bayar sheets.
     */
    suspend fun submitComplaint(
        rawUrl: String,
        nama: String,
        hp: String,
        alamat: String,
        laporan: String,
        lat: String,
        lng: String,
        fotoDataUrl: String
    ): GasResult = withContext(Dispatchers.IO) {
        val url = rawUrl.trim()
        if (!url.startsWith("https://")) {
            return@withContext GasResult.Error("URL Google Apps Script belum valid / belum diisi.")
        }
        try {
            val formBody = FormBody.Builder()
                .add("action", "lapor")
                .add("nama", nama.trim())
                .add("hp", hp.trim())
                .add("alamat", alamat.trim())
                .add("laporan", laporan.trim())
                .add("lat", lat.trim())
                .add("lng", lng.trim())
                .add("foto", fotoDataUrl)
                .build()

            val request = Request.Builder()
                .url(url)
                .post(formBody)
                .build()

            client.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext GasResult.Error("HTTP ${response.code}: gagal mengirim laporan.")
                }
                val parsedOk = runCatching {
                    val json = JSONObject(rawBody)
                    val status = json.optString("status")
                    val error = json.optString("error")
                    when {
                        status.equals("success", ignoreCase = true) -> GasResult.Success("Laporan berhasil masuk ke Data_Laporan.")
                        error.isNotBlank() -> GasResult.Error(error)
                        else -> GasResult.Success("Respons diterima dari server SAPU.")
                    }
                }.getOrElse {
                    // Apps Script sometimes returns HTML on misconfigured permission ("Anyone" not set)
                    if (rawBody.contains("success", ignoreCase = true)) {
                        GasResult.Success("Laporan berhasil masuk ke server SAPU.")
                    } else if (rawBody.contains("accounts.google.com", ignoreCase = true)) {
                        GasResult.Error("Akses GAS ditolak. Pastikan deploy Web App diatur ke 'Anyone' / 'Siapa saja'.")
                    } else {
                        GasResult.Error("Respons server bukan JSON yang diharapkan.")
                    }
                }
                parsedOk
            }
        } catch (e: Exception) {
            GasResult.Error(e.localizedMessage ?: "Koneksi gagal saat mengirim laporan.")
        }
    }
}
