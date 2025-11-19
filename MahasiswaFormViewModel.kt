package com.example.mahasiswaapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mahasiswaapp.data.Repository
import com.example.mahasiswaapp.data.Result
import com.example.mahasiswaapp.model.CreateMahasiswaRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MahasiswaFormUiState(
    val nama: String = "",
    val namaError: String? = null,

    val nim: String = "",
    val nimError: String? = null,

    val jurusan: String = "",
    val jurusanError: String? = null,

    val tahunAngkatan: String = "",
    val tahunAngkatanError: String? = null,

    val ipk: String = "",
    val ipkError: String? = null,

    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
) {
    // Form valid jika semua pesan error null dan semua field required tidak kosong
    val isFormValid: Boolean
        get() = listOf(namaError, nimError, jurusanError, tahunAngkatanError, ipkError).all { it == null } &&
                nama.isNotBlank() &&
                nim.isNotBlank() &&
                jurusan.isNotBlank() &&
                tahunAngkatan.isNotBlank() &&
                ipk.isNotBlank()
}

class MahasiswaFormViewModel(
    private val repository: Repository = Repository()
) : ViewModel() {

    // contoh opsi program studi — Anda bisa ubah/tambah sesuai kebutuhan di UI
    val programStudiOptions = listOf(
        "Teknik Informatika",
        "Sistem Informasi",
        "Komputer Akuntansi"
    )

    private val _uiState = MutableStateFlow(MahasiswaFormUiState())
    val uiState: StateFlow<MahasiswaFormUiState> = _uiState.asStateFlow()

    // ---- update fields (juga melakukan validasi on-change) ----
    fun updateNama(value: String) {
        val err = validateNama(value)
        updateState { copy(nama = value, namaError = err, errorMessage = null) }
    }

    fun updateNim(value: String) {
        val err = validateNim(value)
        updateState { copy(nim = value, nimError = err, errorMessage = null) }
    }

    fun updateJurusan(value: String) {
        val err = validateJurusan(value)
        updateState { copy(jurusan = value, jurusanError = err, errorMessage = null) }
    }

    fun updateTahunAngkatan(value: String) {
        val err = validateTahunAngkatan(value)
        updateState { copy(tahunAngkatan = value, tahunAngkatanError = err, errorMessage = null) }
    }

    fun updateIpk(value: String) {
        val err = validateIpk(value)
        updateState { copy(ipk = value, ipkError = err, errorMessage = null) }
    }

    // ---- submit (cek validasi di ViewModel; jika valid -> kirim ke repository) ----
    fun submit() {
        val current = _uiState.value

        // jalankan full validation sebelum submit (untuk memastikan semua pesan error di-set)
        val namaErr = validateNama(current.nama)
        val nimErr = validateNim(current.nim)
        val jurusanErr = validateJurusan(current.jurusan)
        val tahunErr = validateTahunAngkatan(current.tahunAngkatan)
        val ipkErr = validateIpk(current.ipk)

        // set semua error di state
        updateState {
            copy(
                namaError = namaErr,
                nimError = nimErr,
                jurusanError = jurusanErr,
                tahunAngkatanError = tahunErr,
                ipkError = ipkErr,
                errorMessage = null
            )
        }

        // jika tidak valid, batalkan submit
        val hasError = listOf(namaErr, nimErr, jurusanErr, tahunErr, ipkErr).any { it != null }
        if (hasError) return

        // kalau sudah valid, lanjut ke request
        val request = CreateMahasiswaRequest(
            namaLengkap = current.nama,
            nim = current.nim,
            jurusan = current.jurusan.ifBlank { null },
            tahunAngkatan = current.tahunAngkatan.toIntOrNull(),
            ipk = current.ipk.replace(',', '.').toDoubleOrNull()
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, isSuccess = false) }
            when (val result = repository.createMahasiswa(request)) {
                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            isSuccess = true
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = result.exception.message ?: "Gagal menyimpan data"
                        )
                    }
                }
                Result.Loading -> Unit
            }
        }
    }

    fun onSuccessHandled() {
        _uiState.update { it.copy(isSuccess = false) }
    }

    private fun updateState(reducer: MahasiswaFormUiState.() -> MahasiswaFormUiState) {
        _uiState.update(reducer)
    }

    // ---- validation rules (sesuai permintaan Anda) ----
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