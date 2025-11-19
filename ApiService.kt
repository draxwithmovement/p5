package com.example.mahasiswaapp.network

import com.example.mahasiswaapp.model.ApiResponse
import com.example.mahasiswaapp.model.CreateMahasiswaRequest
import com.example.mahasiswaapp.model.Dosen
import com.example.mahasiswaapp.model.Mahasiswa
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {
    @GET("mahasiswa")
    suspend fun getMahasiswa(): Response<ApiResponse<List<Mahasiswa>>>

    @GET("mahasiswa/{nim}")
    suspend fun getMahasiswaByNim(
        @Path("nim") nim: String
    ): Response<ApiResponse<Mahasiswa>>

    @POST("mahasiswa")
    suspend fun createMahasiswa(
        @Body request: CreateMahasiswaRequest
    ): Response<ApiResponse<Mahasiswa>>

    @PUT("mahasiswa/{nim}")
    suspend fun updateMahasiswa(
        @Path("nim") nim: String,
        @Body request: CreateMahasiswaRequest
    ): Response<ApiResponse<Mahasiswa>>

    @DELETE("mahasiswa/{nim}")
    suspend fun deleteMahasiswa(
        @Path("nim") nim: String
    ): Response<ApiResponse<Unit>>

    @GET("dosen")
    suspend fun getDosen(): Response<ApiResponse<List<Dosen>>>
    
}
