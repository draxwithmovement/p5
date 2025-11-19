package com.example.mahasiswaapp.data

import android.util.Log
import com.example.mahasiswaapp.model.CreateMahasiswaRequest
import com.example.mahasiswaapp.model.Dosen
import com.example.mahasiswaapp.model.Mahasiswa
import com.example.mahasiswaapp.network.NetworkModule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class Repository {
    private val apiService = NetworkModule.apiService

    fun getMahasiswa(): Flow<Result<List<Mahasiswa>>> = flow {
        emit(Result.Loading)
        try {
            val response = apiService.getMahasiswa()
            if (response.isSuccessful) {
                response.body()?.let { apiResponse ->
                    // Unwrap the ApiResponse to get the actual data
                    val data = apiResponse.data
                    if (data != null) {
                        emit(Result.Success(data))
                    } else {
                        emit(Result.Error(Exception(apiResponse.message ?: "Data mahasiswa kosong")))
                    }
                } ?: emit(Result.Error(Exception("Response body kosong")))
            } else {
                emit(Result.Error(Exception("Gagal mengambil data mahasiswa: ${response.message()}")))
            }
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }

    fun getDosen(): Flow<Result<List<Dosen>>> = flow {
        emit(Result.Loading)
        try {
            val response = apiService.getDosen()
            if (response.isSuccessful) {
                response.body()?.let { apiResponse ->
                    // Unwrap the ApiResponse to get the actual data
                    val data = apiResponse.data
                    if (data != null) {
                        emit(Result.Success(data))
                    } else {
                        emit(Result.Error(Exception(apiResponse.message ?: "Data dosen kosong")))
                    }
                } ?: emit(Result.Error(Exception("Response body kosong")))
            } else {
                emit(Result.Error(Exception("Gagal mengambil data dosen: ${response.message()}")))
            }
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }

    fun getMahasiswaDetail(nim: String): Flow<Result<Mahasiswa>> = flow {
        emit(Result.Loading)
        try {
            val response = apiService.getMahasiswaByNim(nim)
            if (response.isSuccessful) {
                response.body()?.let { apiResponse ->
                    val data = apiResponse.data
                    if (data != null) {
                        emit(Result.Success(data))
                    } else {
                        emit(Result.Error(Exception("Data mahasiswa tidak ditemukan")))
                    }
                } ?: emit(Result.Error(Exception("Response body kosong")))
            } else {
                emit(Result.Error(Exception("Gagal mengambil detail mahasiswa: ${response.message()}")))
            }
        } catch (e: Exception) {
            emit(Result.Error(e))
        }
    }

    suspend fun createMahasiswa(request: CreateMahasiswaRequest): Result<Mahasiswa> {
        return try {
            val response = apiService.createMahasiswa(request)
            if (response.isSuccessful) {
                response.body()?.data?.let { data ->
                    Result.Success(data)
                } ?: Result.Error(Exception("Response body kosong"))
            } else {
                Result.Error(Exception("Gagal menambahkan mahasiswa: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun updateMahasiswa(nim: String, request: CreateMahasiswaRequest): Result<Mahasiswa> {
        return try {
            val response = apiService.updateMahasiswa(nim, request)
            if (response.isSuccessful) {
                response.body()?.data?.let { data ->
                    Result.Success(data)
                } ?: Result.Error(Exception("Response body kosong"))
            } else {
                Result.Error(Exception("Gagal memperbarui mahasiswa: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun deleteMahasiswa(nim: String): Result<Unit> {
        return try {
            Log.d("Repo", "Mengirim DELETE ke server untuk nim='$nim'")

            val response = apiService.deleteMahasiswa(nim)

            Log.d("Repo", "Response code=${response.code()} isSuccess=${response.isSuccessful}")

            if (response.isSuccessful) {
                // Jangan cek body — DELETE biasanya return kosong (null) = bukan error
                Result.Success(Unit)
            } else {
                val errMsg = response.errorBody()?.string()
                Log.e("Repo", "Gagal delete. Code=${response.code()} body=$errMsg")
                Result.Error(Exception("Delete gagal: ${response.code()} $errMsg"))
            }
        } catch (e: Exception) {
            Log.e("Repo", "Exception delete: ${e.message}")
            Result.Error(e)
        }
    }

}
