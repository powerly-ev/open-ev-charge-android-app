package com.powerly.core.network.api

import androidx.paging.PagingSource.LoadParams
import androidx.paging.PagingSource.LoadResult
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class BasePagingSourceTest {

    private fun page(current: Int, last: Int, data: String) =
        Json.decodeFromString<BaseResponsePaginated<String>>(
            """{"success":1,"data":$data,"meta":{"current_page":$current,"last_page":$last,"per_page":2,"total":3}}"""
        )

    private suspend fun BasePagingSource<String>.load(page: Int?) =
        load(LoadParams.Refresh(key = page, loadSize = 2, placeholdersEnabled = false))

    @Test
    fun walksThePages() = runTest {
        val source = BasePagingSource(
            apiCall = { if (it == 1) page(1, 2, """["a","b"]""") else page(2, 2, """["c"]""") }
        )
        val first = assertIs<LoadResult.Page<Int, String>>(source.load(null))
        assertEquals(listOf("a", "b"), first.data)
        assertNull(first.prevKey)
        assertEquals(2, first.nextKey)

        val last = assertIs<LoadResult.Page<Int, String>>(source.load(2))
        assertEquals(1, last.prevKey)
        assertNull(last.nextKey)
    }

    @Test
    fun returnsAnErrorWhenTheCallFails() = runTest {
        val source = BasePagingSource<String>(apiCall = { throw Exception("down") })
        assertIs<LoadResult.Error<Int, String>>(source.load(null))
    }
}
