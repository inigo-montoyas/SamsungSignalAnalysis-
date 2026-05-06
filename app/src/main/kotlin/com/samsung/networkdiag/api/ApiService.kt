package com.samsung.networkdiag.api

import com.samsung.networkdiag.api.dto.UploadBatchDto
import com.samsung.networkdiag.api.dto.UploadResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("api/v1/upload")
    suspend fun uploadBatch(@Body batch: UploadBatchDto): Response<UploadResponseDto>
}
