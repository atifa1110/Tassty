package com.example.core.repository

import app.cash.turbine.test
import com.example.core.data.mapper.toDomain
import com.example.core.data.model.VoucherDto
import com.example.core.data.repository.VoucherRepositoryImpl
import com.example.core.data.source.local.cache.VoucherCache
import com.example.core.data.source.remote.datasource.VoucherNetworkDataSource
import com.example.core.data.source.remote.network.Meta
import com.example.core.data.source.remote.network.TasstyResponse
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class VoucherRepositoryTest {

    private val remoteDataSource: VoucherNetworkDataSource = mockk()
    private val cache: VoucherCache = mockk(relaxed = true)
    private lateinit var repository: VoucherRepositoryImpl

    private val mockMeta = Meta(200, "success", "Success", null)
    val errorMeta = Meta(500, "error", "Internal Server Error", null)

    private val mockListDto = listOf(
        VoucherDto(
            id= "VCHR-001", code =  "PAYDAY25", title =  "Payday Sale 25%",
            description = "Diskon 25% setiap tanggal gajian (25-30 tiap bulan).",
            type = "DISCOUNT", discountType = "PERCENTAGE",
            scope = "GLOBAL", discountValue = 25,
            maxDiscount = 50000, minOrderValue = 30000,
            minOrderLabel = "Min. pembelian Rp30.000",
            startDate = "2026-02-25", expiryDate = "2026-04-30",
            status = "AVAILABLE",
        ),
    )
    private val mockListData2 = listOf(
        VoucherDto(
            id= "VCHR-001", code =  "PAYDAY25", title =  "Payday Sale 25%",
            description = "Diskon 25% setiap tanggal gajian (25-30 tiap bulan).",
            type = "DISCOUNT", discountType = "PERCENTAGE", scope = "GLOBAL",
            discountValue = 25, maxDiscount = 50000, minOrderValue = 30000,
            minOrderLabel = "Min. pembelian Rp30.000",
            startDate = "2026-02-25", expiryDate = "2026-04-30",
            status = "AVAILABLE",
        ),
        VoucherDto(
            id= "VCHR-002",
            code =  "PAYDAY25",
            title =  "Payday Sale 25%",
            description = "Diskon 25% setiap tanggal gajian (25-30 tiap bulan).",
            type = "DISCOUNT",
            discountType = "PERCENTAGE",
            scope = "GLOBAL",
            discountValue = 25,
            maxDiscount = 50000,
            minOrderValue = 30000,
            minOrderLabel = "Min. pembelian Rp30.000",
            startDate = "2026-02-25",
            expiryDate = "2026-04-30",
            status = "AVAILABLE",
        ),
    )

    @Before
    fun setup() {
        repository = VoucherRepositoryImpl(remoteDataSource, cache)
    }

    @Test
    fun `getTodayVoucher - when cache empty - should fetch from remote `() = runTest {
        val expectedDomain = mockListDto.map { it.toDomain() }

        coEvery { cache.getWithMeta( "today_vouchers") } returns Pair(emptyList(), null)
        coEvery { remoteDataSource.getTodayVouchers() } returns TasstyResponse.Success(mockListDto, mockMeta)

        repository.getTodayVouchers(fetchFromRemote = false).test {
            assertEquals(TasstyResponse.Loading(), awaitItem())

            val remoteResult = awaitItem()
            assert(remoteResult is TasstyResponse.Success)

            val successResult = (remoteResult as TasstyResponse.Success).data
            assertEquals(expectedDomain, successResult)
            assertEquals(mockMeta, remoteResult.meta)

            coVerify(exactly = 1) { remoteDataSource.getTodayVouchers() }
            coVerify(exactly = 1){ cache.saveVouchers( "today_vouchers",any()) }
            coVerify(exactly = 1){ cache.saveMeta( "today_vouchers",any()) }
            awaitComplete()
        }
    }

    @Test
    fun `getTodayVouchers - when emit cached exist and fetch true - should emit cache then fetch remote`() = runTest {
        val expectedDomainCache = mockListDto.map { it.toDomain() }
        val expectedDomainResult = mockListData2.map { it.toDomain() }
        coEvery { cache.getWithMeta( "today_vouchers") } returns Pair(mockListDto, mockMeta)
        coEvery { remoteDataSource.getTodayVouchers() } returns TasstyResponse.Success(data = mockListData2, meta = mockMeta)

        repository.getTodayVouchers(fetchFromRemote = true).test {
            // 1. Cek emisi pertama (dari Cache)
            val firstEmission = awaitItem()
            assert(firstEmission is TasstyResponse.Success)
            val successCache = (firstEmission as TasstyResponse.Success).data
            assertEquals(1, successCache?.size)
            assertEquals(expectedDomainCache, successCache)

            // 2. Cek emisi kedua (Loading karena fetchFromRemote = true)
            val secondEmission = awaitItem()
            assert(secondEmission is TasstyResponse.Loading)

            // 3. Cek emisi ketiga (Hasil dari Remote)
            val thirdEmission = awaitItem()
            assert(thirdEmission is TasstyResponse.Success)

            val successResult = (thirdEmission as TasstyResponse.Success).data
            assertEquals(2, successResult?.size)
            assertEquals(expectedDomainResult, successResult)

            // Pastikan data disimpan ke cache
            coVerify(exactly = 1) { remoteDataSource.getTodayVouchers()}
            coVerify(exactly = 1){ cache.saveVouchers( "today_vouchers",any()) }
            coVerify(exactly = 1){ cache.saveMeta( "today_vouchers",any()) }

            awaitComplete()
        }
    }

    @Test
    fun `getTodayVouchers - when cache empty and remote error - should emit error`() = runTest {
        coEvery { cache.getWithMeta( "today_vouchers") } returns Pair(emptyList(), null)
        coEvery { remoteDataSource.getTodayVouchers() } returns TasstyResponse.Error(errorMeta)

        repository.getTodayVouchers(fetchFromRemote = false).test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem()
            assert(result is TasstyResponse.Error)
            assertEquals("Internal Server Error", (result as TasstyResponse.Error).meta.message)

            awaitComplete()
        }
    }

    @Test
    fun `getUserVouchers - when success - should emit loading then success data`() = runTest {
        val expectedDomain = mockListDto.map { it.toDomain() }
        coEvery { remoteDataSource.getUserVouchers() } returns TasstyResponse.Success(mockListDto, mockMeta)

        repository.getUserVouchers().test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem()
            assert(result is TasstyResponse.Success)
            assertEquals(expectedDomain, (result as TasstyResponse.Success).data)

            awaitComplete()
        }
    }

    @Test
    fun `getUserVouchers - when failed - should emit loading then failed message`() = runTest {
        coEvery { remoteDataSource.getUserVouchers() } returns TasstyResponse.Error(errorMeta)

        repository.getUserVouchers().test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem()
            assert(result is TasstyResponse.Error)
            assertEquals("Internal Server Error", (result as TasstyResponse.Error).meta.message)

            awaitComplete()
        }
    }

    @Test
    fun `getRestaurantVouchers - when success - should emit loading then success data`() = runTest {
        val expectedDomain = mockListDto.map { it.toDomain() }
        coEvery { remoteDataSource.getRestaurantVouchers("RES-001") } returns
                TasstyResponse.Success(mockListDto, mockMeta)

        repository.getRestaurantVouchers("RES-001").test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem()
            assert(result is TasstyResponse.Success)
            assertEquals(expectedDomain, (result as TasstyResponse.Success).data)

            awaitComplete()
        }
    }

    @Test
    fun `getRestaurantVouchers - when failed - should emit loading then failed message`() = runTest {
        coEvery { remoteDataSource.getRestaurantVouchers("RES-001") } returns TasstyResponse.Error(errorMeta)

        repository.getRestaurantVouchers("RES-001").test{
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem()
            assert(result is TasstyResponse.Error)
            assertEquals("Internal Server Error", (result as TasstyResponse.Error).meta.message)

            awaitComplete()
        }
    }
}