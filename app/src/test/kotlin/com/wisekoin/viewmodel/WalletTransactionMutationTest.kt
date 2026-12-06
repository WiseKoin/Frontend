package com.wisekoin.viewmodel

import com.wisekoin.data.model.MonthlyStatsDto
import com.wisekoin.data.model.PagedTransactionResponse
import com.wisekoin.data.model.TransactionPatchRequest
import com.wisekoin.data.model.TransactionRequest
import com.wisekoin.data.model.TransactionResponseDto
import com.wisekoin.data.model.WalletInfoDto
import com.wisekoin.data.model.WalletRequest
import com.wisekoin.data.model.WalletResponseDto
import com.wisekoin.data.model.WalletSummaryResponseDto
import com.wisekoin.data.repository.TransactionRepository
import com.wisekoin.data.repository.WalletRepository
import java.math.BigDecimal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WalletTransactionMutationTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `update sends trimmed note and amount then refreshes`() {
        val transactions = FakeTransactionRepository()
        val viewModel = WalletViewModel(FakeWalletRepository(), transactions)
        var closed = false

        viewModel.updateTransaction(7L, BigDecimal("50000"), "  Lunch  ") { closed = true }

        assertEquals(7L, transactions.updatedId)
        assertEquals(TransactionPatchRequest(BigDecimal("50000"), "Lunch"), transactions.patch)
        assertTrue(closed)
        assertTrue("lists are reloaded after a change", transactions.fetches > 0)
        assertNull(viewModel.uiState.value.mutatingTransactionId)
        assertNull(viewModel.uiState.value.transactionMutationError)
    }

    @Test
    fun `failed delete keeps sheet open and reports an error`() {
        val transactions = FakeTransactionRepository(failDelete = true)
        val viewModel = WalletViewModel(FakeWalletRepository(), transactions)
        var closed = false

        viewModel.deleteTransaction(9L) { closed = true }

        assertEquals(false, closed)
        assertTrue(viewModel.uiState.value.transactionMutationError != null)
        assertNull(viewModel.uiState.value.mutatingTransactionId)
    }

    private class FakeWalletRepository : WalletRepository {
        override suspend fun getWallets() = WalletSummaryResponseDto(BigDecimal.ZERO, emptyList())
        override suspend fun createWallet(request: WalletRequest): WalletResponseDto = error("unused")
        override suspend fun deleteWallet(walletId: Long) = Unit
    }

    private class FakeTransactionRepository(
        private val failDelete: Boolean = false
    ) : TransactionRepository {
        var updatedId: Long? = null
        var patch: TransactionPatchRequest? = null
        var fetches = 0

        override suspend fun getTransactions(
            page: Int,
            size: Int,
            startDate: String?,
            endDate: String?
        ): PagedTransactionResponse {
            fetches++
            return PagedTransactionResponse(content = emptyList(), totalElements = 0, number = 0, totalPages = 0)
        }

        override suspend fun getMonthlyStats(year: Int): List<MonthlyStatsDto> = emptyList()

        override suspend fun createTransaction(
            request: TransactionRequest,
            idempotencyKey: String?
        ): TransactionResponseDto = error("unused")

        override suspend fun updateTransaction(
            id: Long,
            request: TransactionPatchRequest
        ): TransactionResponseDto {
            updatedId = id
            patch = request
            return TransactionResponseDto(
                id = id,
                amount = request.amount ?: BigDecimal.ONE,
                type = "EXPENSE",
                note = request.note,
                transactionDate = "2026-12-06T10:00:00",
                wallet = WalletInfoDto(1L, "Cash")
            )
        }

        override suspend fun deleteTransaction(id: Long) {
            if (failDelete) throw IllegalStateException("boom")
        }
    }
}
