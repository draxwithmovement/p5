package com.example.mahasiswaapp.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mahasiswaapp.data.Repository
import com.example.mahasiswaapp.data.Result
import com.example.mahasiswaapp.model.CreateMahasiswaRequest
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MahasiswaEditUiState(
    val formState: MahasiswaFormUiState = MahasiswaFormUiState(),
    val isLoading: Boolean = true,
    val loadError: String? = null
)

class MahasiswaEditViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val repository = Repository()

    // same options as form VM — Anda bisa samakan atau ambil dari satu sumber
    val programStudiOptions = listOf(
        "Teknik Informatika",
        "Sistem Informasi",
        "Teknik Elektro",
        "Manajemen",
        "Akuntansi"
    )

    private val nim: String? = savedStateHandle["nim"]
    private val _uiState = MutableStateFlow(
        MahasiswaEditUiState(
            isLoading = true,
            loadError = null
        )
    )
    val uiState: StateFlow<MahasiswaEditUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        if (nim.isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    loadError = "NIM mahasiswa tidak ditemukan"
                )
            }
        } else {
            loadMahasiswa()
        }
    }

    fun refresh() {
        if (!nim.isNullOrBlank()) loadMahasiswa()
    }

    // update yang menjalankan validasi on-change (meng-set <field>Error)
    fun updateNama(value: String) = updateFormState { copy(nama = value, namaError = validateNama(value), errorMessage = null) }
    fun updateNim(value: String) = updateFormState { copy(nim = value, nimError = validateNim(value), errorMessage = null) }
    fun updateJurusan(value: String) = updateFormState { copy(jurusan = value, jurusanError = validateJurusan(value), errorMessage = null) }
    fun updateTahunAngkatan(value: String) = updateFormState { copy(tahunAngkatan = value, tahunAngkatanError = validateTahunAngkatan(value), errorMessage = null) }
    fun updateIpk(value: String) = updateFormState { copy(ipk = value, ipkError = validateIpk(value), errorMessage = null) }

    private fun loadMahasiswa() {
        val nimLocal = nim ?: return
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            repository.getMahasiswaDetail(nimLocal).collect { result ->
                when (result) {
                    Result.Loading -> _uiState.update { it.copy(isLoading = true, loadError = null) }
                    is Result.Error -> _uiState.update {
                        it.copy(isLoading = false, loadError = result.exception.message ?: "Gagal memuat data")
                    }
                    is Result.Success -> {
                        // isi formState dengan data yang dimuat; set semua error ke null
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                loadError = null,
                                formState = it.formState.copy(
                                    nama = result.data.nama_lengkap.orEmpty(),
                                    namaError = null,
                                    nim = result.data.nim.orEmpty(),
                                    nimError = null,
                                    jurusan = result.data.jurusan.orEmpty(),
                                    jurusanError = null,
                                    tahunAngkatan = result.data.tahun_angkatan?.toString().orEmpty(),
                                    tahunAngkatanError = null,
                                    ipk = result.data.ipk?.toString().orEmpty(),
                                    ipkError = null,
                                    errorMessage = null,
                                    isSubmitting = false,
                                    isSuccess = false
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    fun submit() {
        val nimLocal = nim ?: return
        val form = _uiState.value.formState

        // jalankan validasi penuh di sini
        val namaErr = validateNama(form.nama)
        val nimErr = validateNim(form.nim)
        val jurusanErr = validateJurusan(form.jurusan)
        val tahunErr = validateTahunAngkatan(form.tahunAngkatan)
        val ipkErr = validateIpk(form.ipk)

        // set semua error
        updateFormState {
            copy(
                namaError = namaErr,
                nimError = nimErr,
                jurusanError = jurusanErr,
                tahunAngkatanError = tahunErr,
                ipkError = ipkErr,
                errorMessage = null
            )
        }

        val hasError = listOf(namaErr, nimErr, jurusanErr, tahunErr, ipkErr).any { it != null }
        if (hasError) return
        if (form.isSubmitting) return

        val request = CreateMahasiswaRequest(
            namaLengkap = form.nama,
            nim = form.nim,
            jurusan = form.jurusan.ifBlank { null },
            tahunAngkatan = form.tahunAngkatan.toIntOrNull(),
            ipk = form.ipk.replace(',', '.').toDoubleOrNull()
        )

        viewModelScope.launch {
            updateFormState { copy(isSubmitting = true, errorMessage = null, isSuccess = false) }
            when (val result = repository.updateMahasiswa(nimLocal, request)) {
                is Result.Success -> {
                    updateFormState { copy(isSubmitting = false, isSuccess = true) }
                }
                is Result.Error -> {
                    updateFormState {
                        copy(
                            isSubmitting = false,
                            errorMessage = result.exception.message ?: "Gagal memperbarui data"
                        )
                    }
                }
                Result.Loading -> Unit
            }
        }
    }

    fun onSuccessHandled() {
        updateFormState { copy(isSuccess = false) }
    }

    private fun updateFormState(transform: MahasiswaFormUiState.() -> MahasiswaFormUiState) {
        _uiState.update { current ->
            current.copy(
                formState = current.formState.transform()
            )
        }
    }

    // ---- validation rules (sama dengan yang dipakai di Form ViewModel) ----
    private fun validateNama(value: String): String? {
        if (value.isBlank()) return "Nama mahasiswa harus diisi!"
        if (value.trim().length < 3) return "Nama minimal 3 karakter!"
        return null
    }

    private fun validateNim(value: String): String? {
        if (value.isBlank()) return "NIM harus diisi!"
        if (!value.all { it.isDigit() }) return "NIM hanya boleh berisi angka!"
        if (value.length < 7) return "NIM minimal 7 digit!"
        return null
    }

    private fun validateJurusan(value: String): String? {
        if (value.isBlank()) return "Program studi harus dipilih!"
        return null
    }

    private fun validateTahunAngkatan(value: String): String? {
        if (value.isBlank()) return "Tahun angkatan harus diisi!"
        if (!value.all { it.isDigit() }) return "Tahun angkatan hanya boleh angka!"
        return null
    }

    private fun validateIpk(value: String): String? {
        if (value.isBlank()) return "IPK harus diisi!"
        val normalized = value.replace(',', '.')
        val d = normalized.toDoubleOrNull() ?: return "IPK harus berupa angka (mis. 3.80)!"
        if (d < 0.0 || d > 4.0) return "IPK harus antara 0.0 - 4.0!"
        return null
    }
}
