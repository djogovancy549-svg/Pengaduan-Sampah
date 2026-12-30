package com.example.model

enum class ComplainantTier(
    val gasCode: String,
    val shortLabel: String,
    val fullLabel: String,
    val shortDesc: String,
    val detailHint: String
) {
    LUNAS(
        gasCode = "lunas",
        shortLabel = "Sudah Bayar",
        fullLabel = "Terdaftar & Sudah Bayar Retribusi",
        shortDesc = "Wajib retribusi aktif lunas",
        detailHint = "Laporan Anda masuk jalur layanan reguler prioritas. Pastikan nama & No. HP sesuai data wajib retribusi agar terverifikasi otomatis oleh sistem LaporBersih."
    ),
    BELUM_BAYAR(
        gasCode = "belum",
        shortLabel = "Belum Bayar",
        fullLabel = "Terdaftar & Belum Membayar",
        shortDesc = "Terdaftar, tunggakan bulan ini",
        detailHint = "Laporan tetap diterima dan dicatat. Segera lakukan pembayaran retribusi bulan berjalan di Bidang PLP Nagekeo agar status kembali lunas."
    ),
    BELUM_TERDAFTAR(
        gasCode = "tidak",
        shortLabel = "Belum Terdaftar",
        fullLabel = "Belum Terdaftar Wajib Retribusi",
        shortDesc = "Warga umum / pelapor baru",
        detailHint = "Anda tetap dapat melaporkan tumpukan sampah umum. Untuk layanan pengangkutan rutin di depan rumah, silakan daftar sebagai Wajib Retribusi."
    );

    companion object {
        fun fromGasCode(code: String?): ComplainantTier =
            entries.firstOrNull { it.gasCode.equals(code, ignoreCase = true) } ?: BELUM_TERDAFTAR
    }
}

enum class ReportSyncStatus(val label: String) {
    TERKIRIM("Terkirim"),
    MENUNGGU_KIRIM("Antrean"),
    GAGAL_KIRIM("Gagal")
}

data class UserProfile(
    val isLoggedIn: Boolean = false,
    val fullName: String = "",
    val phone: String = "",
    val kelurahan: String = "",
    val addressDetail: String = "",
    val nikOptional: String = "",
    val tier: ComplainantTier = ComplainantTier.LUNAS,
    val gasUrl: String = com.example.util.SapuConstants.DEFAULT_GAS_URL,
    val slideAutoMode: Boolean = true,
    val lastSlideIndex: Int = 0
)
