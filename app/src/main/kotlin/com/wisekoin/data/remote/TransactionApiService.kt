package com.wisekoin.data.remote

import com.wisekoin.data.model.MonthlyStatsDto
import com.wisekoin.data.model.PagedTransactionResponse
import com.wisekoin.data.model.TransactionPatchRequest
import com.wisekoin.data.model.TransactionRequest
import com.wisekoin.data.model.TransactionResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface TransactionApiService {
    @GET("api/transactions")
    suspend fun getRecentTransactions(
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 10,
        @Query("startDate") startDate: String? = null,
        @Query("endDate") endDate: String? = null
    ): PagedTransactionResponse

    @GET("api/transactions/stats")
    suspend fun getMonthlyStats(@Query("year") year: Int): List<MonthlyStatsDto>

    @POST("api/transactions")
    suspend fun createTransaction(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: TransactionRequest
    ): TransactionResponseDto

    @PATCH("api/transactions/{id}")
    suspend fun updateTransaction(
        @Path("id") id: Long,
        @Body request: TransactionPatchRequest
    ): TransactionResponseDto

    @DELETE("api/transactions/{id}")
    suspend fun deleteTransaction(@Path("id") id: Long): Response<Unit>
}
