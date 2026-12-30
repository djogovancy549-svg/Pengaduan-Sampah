package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.ComplainantTier
import com.example.model.ReportSyncStatus

@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey(autoGenerate = true) val localId: Long = 0,
    val clientCode: String,
    val createdAtMillis: Long,
    val nama: String,
    val hp: String,
    val kelurahan: String,
    val alamat: String,
    val laporan: String,
    val jenisSampah: String,
    val lat: String,
    val lng: String,
    val photoLocalPath: String?,
    val kategoriCode: String,
    val pickupStatus: String = "Belum Diangkut",
    val syncStatus: String = ReportSyncStatus.MENUNGGU_KIRIM.name,
    val syncMessage: String = ""
) {
    val tier: ComplainantTier
        get() = ComplainantTier.fromGasCode(kategoriCode)

    val syncState: ReportSyncStatus
        get() = runCatching { ReportSyncStatus.valueOf(syncStatus) }
            .getOrDefault(ReportSyncStatus.MENUNGGU_KIRIM)
}
