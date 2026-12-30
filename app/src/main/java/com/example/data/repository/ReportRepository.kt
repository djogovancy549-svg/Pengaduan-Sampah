package com.example.data.repository

import android.content.Context
import com.example.data.local.ReportDao
import com.example.data.local.ReportEntity
import com.example.data.remote.GasApiClient
import com.example.data.remote.GasResult
import com.example.model.ComplainantTier
import com.example.model.ReportSyncStatus
import com.example.util.ImageBase64Helper
import kotlinx.coroutines.flow.Flow

sealed class SubmitOutcome {
    data class SentToServer(val report: ReportEntity, val message: String) : SubmitOutcome()
    data class SavedLocallyQueue(val report: ReportEntity, val message: String) : SubmitOutcome()
}

class ReportRepository(
    private val context: Context,
    private val reportDao: ReportDao,
    private val gasApiClient: GasApiClient
) {
    val allReports: Flow<List<ReportEntity>> = reportDao.observeAllReports()

    suspend fun submitReport(
        gasUrl: String,
        nama: String,
        hp: String,
        kelurahan: String,
        alamatDetail: String,
        laporan: String,
        jenisSampah: String,
        lat: String,
        lng: String,
        photoLocalPath: String?,
        tier: ComplainantTier
    ): SubmitOutcome {
        val now = System.currentTimeMillis()
        val combinedAlamat = listOf(alamatDetail.trim(), kelurahan.trim())
            .filter { it.isNotBlank() }
            .joinToString(", ")
        val formattedLaporan = buildString {
            if (jenisSampah.isNotBlank()) append("[$jenisSampah] ")
            append(laporan.trim())
        }
        val entity = ReportEntity(
            clientCode = "LAP-$now",
            createdAtMillis = now,
            nama = nama.trim(),
            hp = hp.trim(),
            kelurahan = kelurahan.trim(),
            alamat = combinedAlamat,
            laporan = formattedLaporan,
            jenisSampah = jenisSampah.trim(),
            lat = lat.trim(),
            lng = lng.trim(),
            photoLocalPath = photoLocalPath,
            kategoriCode = tier.gasCode,
            pickupStatus = "Belum Diangkut",
            syncStatus = ReportSyncStatus.MENUNGGU_KIRIM.name,
            syncMessage = "Menyiapkan pengiriman..."
        )
        val insertedId = reportDao.insert(entity)
        val saved = entity.copy(localId = insertedId)

        if (gasUrl.isBlank()) {
            val queued = saved.copy(
                syncStatus = ReportSyncStatus.MENUNGGU_KIRIM.name,
                syncMessage = "Tersimpan di antrean lokal. Atur URL Web App GAS di tab Akun untuk mengirim otomatis."
            )
            reportDao.update(queued)
            return SubmitOutcome.SavedLocallyQueue(queued, queued.syncMessage)
        }

        val fotoDataUrl = photoLocalPath?.let { ImageBase64Helper.filePathToDataUrl(it) }.orEmpty()
        return when (
            val result = gasApiClient.submitComplaint(
                rawUrl = gasUrl,
                nama = saved.nama,
                hp = saved.hp,
                alamat = saved.alamat,
                laporan = saved.laporan,
                lat = saved.lat,
                lng = saved.lng,
                fotoDataUrl = fotoDataUrl
            )
        ) {
            is GasResult.Success -> {
                val updated = saved.copy(
                    syncStatus = ReportSyncStatus.TERKIRIM.name,
                    syncMessage = result.message
                )
                reportDao.update(updated)
                SubmitOutcome.SentToServer(updated, result.message)
            }
            is GasResult.Error -> {
                val updated = saved.copy(
                    syncStatus = ReportSyncStatus.GAGAL_KIRIM.name,
                    syncMessage = result.message
                )
                reportDao.update(updated)
                SubmitOutcome.SavedLocallyQueue(updated, result.message)
            }
        }
    }

    suspend fun retrySend(report: ReportEntity, gasUrl: String): GasResult {
        if (gasUrl.isBlank()) {
            return GasResult.Error("URL Google Apps Script belum diatur di tab Akun.")
        }
        val fotoDataUrl = report.photoLocalPath?.let { ImageBase64Helper.filePathToDataUrl(it) }.orEmpty()
        val result = gasApiClient.submitComplaint(
            rawUrl = gasUrl,
            nama = report.nama,
            hp = report.hp,
            alamat = report.alamat,
            laporan = report.laporan,
            lat = report.lat,
            lng = report.lng,
            fotoDataUrl = fotoDataUrl
        )
        val updated = when (result) {
            is GasResult.Success -> report.copy(
                syncStatus = ReportSyncStatus.TERKIRIM.name,
                syncMessage = result.message
            )
            is GasResult.Error -> report.copy(
                syncStatus = ReportSyncStatus.GAGAL_KIRIM.name,
                syncMessage = result.message
            )
        }
        reportDao.update(updated)
        return result
    }

    suspend fun deleteReport(id: Long) {
        reportDao.deleteById(id)
    }

    suspend fun pingServer(gasUrl: String): GasResult = gasApiClient.pingEndpoint(gasUrl)

    fun cachePhotoUri(uri: android.net.Uri): String? =
        ImageBase64Helper.copyAndCompressUriToCache(context, uri)
}
