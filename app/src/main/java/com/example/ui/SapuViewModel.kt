package com.example.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.ReportEntity
import com.example.data.local.UserPreferencesDataStore
import com.example.data.remote.GasResult
import com.example.data.repository.ReportRepository
import com.example.data.repository.SubmitOutcome
import com.example.model.ComplainantTier
import com.example.model.UserProfile
import com.example.util.SapuConstants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainTab {
    HOME,
    REPORT,
    HISTORY,
    SETTINGS
}

data class ComplaintFormState(
    val jenisSampah: String = SapuConstants.WASTE_TYPES.first(),
    val kelurahan: String = "",
    val alamatDetail: String = "",
    val deskripsi: String = "",
    val lat: String = "",
    val lng: String = "",
    val photoPath: String? = null,
    val isSubmitting: Boolean = false,
    val isFetchingLocation: Boolean = false,
    val errorMessage: String? = null
)

data class SapuUiState(
    val currentTab: MainTab = MainTab.HOME,
    val selectedReportDetail: ReportEntity? = null,
    val historyFilterTier: ComplainantTier? = null,
    val formState: ComplaintFormState = ComplaintFormState(),
    val toastMessage: String? = null,
    val isTestingConnection: Boolean = false,
    val connectionStatusMessage: String? = null,
    val connectionOk: Boolean? = null,
    val showSlideGalleryFromHome: Boolean = false,
    val showEditProfileDialog: Boolean = false
)

class SapuViewModel(
    private val preferences: UserPreferencesDataStore,
    private val repository: ReportRepository
) : ViewModel() {

    val userProfile: StateFlow<UserProfile> = preferences.userProfileFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProfile()
        )

    val reports: StateFlow<List<ReportEntity>> = repository.allReports
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _uiState = MutableStateFlow(SapuUiState())
    val uiState: StateFlow<SapuUiState> = _uiState.asStateFlow()

    fun selectTab(tab: MainTab) {
        _uiState.update { state ->
            val profile = userProfile.value
            val updatedForm = if (tab == MainTab.REPORT && state.formState.kelurahan.isBlank()) {
                state.formState.copy(
                    kelurahan = profile.kelurahan,
                    alamatDetail = profile.addressDetail
                )
            } else state.formState
            state.copy(
                currentTab = tab,
                selectedReportDetail = null,
                formState = updatedForm
            )
        }
    }

    fun openReportDetail(report: ReportEntity) {
        _uiState.update { it.copy(selectedReportDetail = report) }
    }

    fun closeReportDetail() {
        _uiState.update { it.copy(selectedReportDetail = null) }
    }

    fun setHistoryFilter(tier: ComplainantTier?) {
        _uiState.update { it.copy(historyFilterTier = tier) }
    }

    fun openSlidePreview(open: Boolean) {
        _uiState.update { it.copy(showSlideGalleryFromHome = open) }
    }

    fun openEditProfile(open: Boolean) {
        _uiState.update { it.copy(showEditProfileDialog = open) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun showNotice(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    fun loginAsCitizen(
        fullName: String,
        phone: String,
        kelurahan: String,
        addressDetail: String,
        nikOptional: String,
        tier: ComplainantTier
    ) {
        viewModelScope.launch {
            preferences.saveLoginProfile(
                fullName = fullName,
                phone = phone,
                kelurahan = kelurahan,
                addressDetail = addressDetail,
                nikOptional = nikOptional,
                tier = tier
            )
            _uiState.update {
                it.copy(
                    currentTab = MainTab.HOME,
                    showSlideGalleryFromHome = false,
                    formState = it.formState.copy(
                        kelurahan = kelurahan.trim(),
                        alamatDetail = addressDetail.trim()
                    ),
                    toastMessage = "Selamat datang, ${fullName.trim()} (${tier.shortLabel})"
                )
            }
        }
    }

    fun switchTier(tier: ComplainantTier) {
        viewModelScope.launch {
            preferences.updateTier(tier)
            _uiState.update {
                it.copy(toastMessage = "Tipe pengadu diubah ke ${tier.shortLabel}")
            }
        }
    }

    fun updateSlidePreference(autoMode: Boolean, slideIndex: Int) {
        viewModelScope.launch {
            preferences.updateSlideMode(autoMode, slideIndex)
        }
    }

    fun saveProfileDetails(
        fullName: String,
        phone: String,
        kelurahan: String,
        addressDetail: String,
        nikOptional: String,
        tier: ComplainantTier
    ) {
        viewModelScope.launch {
            preferences.saveLoginProfile(
                fullName = fullName,
                phone = phone,
                kelurahan = kelurahan,
                addressDetail = addressDetail,
                nikOptional = nikOptional,
                tier = tier
            )
            _uiState.update {
                it.copy(
                    showEditProfileDialog = false,
                    formState = it.formState.copy(
                        kelurahan = kelurahan.trim(),
                        alamatDetail = addressDetail.trim()
                    ),
                    toastMessage = "Profil pengadu diperbarui"
                )
            }
        }
    }

    fun saveGasUrl(url: String) {
        viewModelScope.launch {
            preferences.updateGasUrl(url)
            _uiState.update {
                it.copy(
                    connectionStatusMessage = null,
                    connectionOk = null,
                    toastMessage = "URL Google Apps Script disimpan"
                )
            }
        }
    }

    fun testGasConnection(url: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isTestingConnection = true,
                    connectionStatusMessage = "Menghubungi server LaporBersih...",
                    connectionOk = null
                )
            }
            when (val res = repository.pingServer(url)) {
                is GasResult.Success -> _uiState.update {
                    it.copy(
                        isTestingConnection = false,
                        connectionStatusMessage = res.message,
                        connectionOk = true
                    )
                }
                is GasResult.Error -> _uiState.update {
                    it.copy(
                        isTestingConnection = false,
                        connectionStatusMessage = res.message,
                        connectionOk = false
                    )
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            preferences.logout()
            _uiState.update {
                it.copy(
                    currentTab = MainTab.HOME,
                    selectedReportDetail = null,
                    formState = ComplaintFormState(),
                    showSlideGalleryFromHome = false
                )
            }
        }
    }

    // Form mutations
    fun updateJenisSampah(value: String) {
        _uiState.update { it.copy(formState = it.formState.copy(jenisSampah = value, errorMessage = null)) }
    }

    fun updateKelurahan(value: String) {
        _uiState.update { it.copy(formState = it.formState.copy(kelurahan = value, errorMessage = null)) }
    }

    fun updateAlamatDetail(value: String) {
        _uiState.update { it.copy(formState = it.formState.copy(alamatDetail = value, errorMessage = null)) }
    }

    fun updateDeskripsi(value: String) {
        _uiState.update { it.copy(formState = it.formState.copy(deskripsi = value, errorMessage = null)) }
    }

    fun updateCoordinates(lat: String, lng: String, addressHint: String? = null) {
        _uiState.update { state ->
            val currentAlamat = state.formState.alamatDetail
            state.copy(
                formState = state.formState.copy(
                    lat = lat,
                    lng = lng,
                    alamatDetail = if (currentAlamat.isBlank() && !addressHint.isNullOrBlank()) addressHint else currentAlamat,
                    isFetchingLocation = false,
                    errorMessage = null
                )
            )
        }
    }

    fun setFetchingLocation(fetching: Boolean) {
        _uiState.update { it.copy(formState = it.formState.copy(isFetchingLocation = fetching)) }
    }

    fun attachPhotoFromUri(uri: Uri) {
        viewModelScope.launch {
            val cached = repository.cachePhotoUri(uri)
            if (cached != null) {
                _uiState.update {
                    it.copy(
                        formState = it.formState.copy(photoPath = cached, errorMessage = null),
                        toastMessage = "Foto siap dilampirkan"
                    )
                }
            } else {
                _uiState.update {
                    it.copy(toastMessage = "Gagal membaca foto yang dipilih")
                }
            }
        }
    }

    fun removePhoto() {
        _uiState.update { it.copy(formState = it.formState.copy(photoPath = null)) }
    }

    fun submitComplaint() {
        val profile = userProfile.value
        val form = _uiState.value.formState
        when {
            profile.fullName.isBlank() -> {
                _uiState.update { it.copy(formState = form.copy(errorMessage = "Lengkapi nama di menu Akun terlebih dahulu.")) }
                return
            }
            form.kelurahan.isBlank() -> {
                _uiState.update { it.copy(formState = form.copy(errorMessage = "Pilih atau isi Kelurahan/Desa lokasi sampah.")) }
                return
            }
            form.deskripsi.trim().length < 10 -> {
                _uiState.update { it.copy(formState = form.copy(errorMessage = "Uraian pengaduan minimal 10 karakter.")) }
                return
            }
        }

        viewModelScope.launch {
            _uiState.update { it.copy(formState = it.formState.copy(isSubmitting = true, errorMessage = null)) }
            val outcome = repository.submitReport(
                gasUrl = profile.gasUrl,
                nama = profile.fullName,
                hp = profile.phone,
                kelurahan = form.kelurahan,
                alamatDetail = form.alamatDetail,
                laporan = form.deskripsi,
                jenisSampah = form.jenisSampah,
                lat = form.lat,
                lng = form.lng,
                photoLocalPath = form.photoPath,
                tier = profile.tier
            )
            val toast = when (outcome) {
                is SubmitOutcome.SentToServer -> "Laporan berhasil terkirim ke server LaporBersih!"
                is SubmitOutcome.SavedLocallyQueue -> "Tersimpan di antrean: ${outcome.message}"
            }
            _uiState.update {
                it.copy(
                    currentTab = MainTab.HISTORY,
                    formState = ComplaintFormState(
                        kelurahan = profile.kelurahan,
                        alamatDetail = profile.addressDetail
                    ),
                    toastMessage = toast
                )
            }
        }
    }

    fun retryReport(report: ReportEntity) {
        viewModelScope.launch {
            val url = userProfile.value.gasUrl
            val res = repository.retrySend(report, url)
            val msg = when (res) {
                is GasResult.Success -> "Laporan ${report.clientCode} berhasil dikirim!"
                is GasResult.Error -> "Gagal kirim ulang: ${res.message}"
            }
            _uiState.update { state ->
                val updatedDetail = if (state.selectedReportDetail?.localId == report.localId) {
                    reports.value.firstOrNull { it.localId == report.localId } ?: state.selectedReportDetail
                } else state.selectedReportDetail
                state.copy(toastMessage = msg, selectedReportDetail = updatedDetail)
            }
        }
    }

    fun deleteReport(id: Long) {
        viewModelScope.launch {
            repository.deleteReport(id)
            _uiState.update {
                it.copy(
                    selectedReportDetail = null,
                    toastMessage = "Laporan dihapus dari riwayat perangkat"
                )
            }
        }
    }

    class Factory(
        private val preferences: UserPreferencesDataStore,
        private val repository: ReportRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SapuViewModel(preferences, repository) as T
        }
    }
}
