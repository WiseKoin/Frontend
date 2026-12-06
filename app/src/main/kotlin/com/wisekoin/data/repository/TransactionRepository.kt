package com.wisekoin.data.repository

import com.wisekoin.data.model.MonthlyStatsDto
import com.wisekoin.data.model.PagedTransactionResponse
import com.wisekoin.data.model.TransactionPatchRequest
import com.wisekoin.data.model.TransactionRequest
import com.wisekoin.data.model.TransactionResponseDto
import com.wisekoin.data.remote.TransactionApiService
import java.util.UUID

interface TransactionRepository {
    suspend fun getTransactions(
        page: Int = 0,
        size: Int = 10,
        startDate: String? = null,
        endDate: String? = null
    ): PagedTransactionResponse

    suspend fun getMonthlyStats(year: Int): List<MonthlyStatsDto>
    suspend fun createTransaction(
        request: TransactionRequest,
        idempotencyKey: String? = null
    ): TransactionResponseDto

    suspend fun updateTransaction(id: Long, request: TransactionPatchRequest): TransactionResponseDto
    suspend fun deleteTransaction(id: Long)
}

class NetworkTransactionRepository(
    private val api: TransactionApiService
) : TransactionRepository {
    override suspend fun getTransactions(
        page: Int,
        size: Int,
        startDate: String?,
        endDate: String?
    ): PagedTransactionResponse = api.getRecentTransactions(page, size, startDate, endDate)

    override suspend fun getMonthlyStats(year: Int): List<MonthlyStatsDto> =
        api.getMonthlyStats(year)

    override suspend fun createTransaction(
        request: TransactionRequest,
        idempotencyKey: String?
    ): TransactionResponseDto {
        val key = idempotencyKey
            ?: request.aiExtractionId?.let { "ai-extraction:$it" }
            ?: UUID.randomUUID().toString()
        return api.createTransaction(key, request)
    }

    override suspend fun updateTransaction(
        id: Long,
        request: TransactionPatchRequest
    ): TransactionResponseDto = api.updateTransaction(id, request)

    override suspend fun deleteTransaction(id: Long) {
        val response = api.deleteTransaction(id)
        if (!response.isSuccessful) throw retrofit2.HttpException(response)
    }
}
