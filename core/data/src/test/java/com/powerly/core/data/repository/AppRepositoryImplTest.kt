package com.powerly.core.data.repository

import com.powerly.core.data.TestBackend
import com.powerly.core.data.datasource.remote.AppRemoteDataSource
import com.powerly.core.data.datasource.remote.UserRemoteDataSource
import com.powerly.core.domain.model.ApiStatus
import com.powerly.core.domain.model.location.Country
import com.powerly.core.domain.model.user.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AppRepositoryImplTest {
    private val backend = TestBackend()
    private val repository = AppRepositoryImpl(
        appRemoteDataSource = AppRemoteDataSource(backend.ktorClient),
        userRemoteDataSource = UserRemoteDataSource(backend.ktorClient),
        localDataSource = backend.localDataSource,
        storageManager = backend.storage,
        deviceHelper = backend.deviceHelper,
        ioDispatcher = Dispatchers.Unconfined,
    )

    private val egypt = Country(id = 1, name = "Egypt", iso = "EG")
    private val egyptReply = """{"success":1,"data":[{"id":1,"name":"Egypt","iso":"EG"}]}"""

    @Test
    fun showOnBoardingOnceIsTrueOnlyOnce() = runTest {
        assertTrue(repository.showOnBoardingOnce())
        assertFalse(repository.showOnBoardingOnce())
    }

    @Test
    fun updateCountriesReturnsCachedDataWithoutCallingTheNetwork() = runTest {
        backend.localDataSource.insertCountries(listOf(egypt))

        val result = assertIs<ApiStatus.Success<List<Country>>>(repository.updateCountries())
        assertEquals(listOf(egypt), result.data)
        assertTrue(backend.requests.isEmpty())
    }

    @Test
    fun updateCountriesFetchesAndCaches() = runTest {
        backend.replies["GET countries"] = egyptReply

        val result = assertIs<ApiStatus.Success<List<Country>>>(repository.updateCountries())
        assertEquals(listOf(egypt), result.data)
        assertEquals(listOf(egypt), backend.localDataSource.getCountries())
    }

    @Test
    fun updateCountriesDoesNotCacheWhenTheNetworkFails() = runTest {
        assertIs<ApiStatus.Error>(repository.updateCountries())
        assertNull(backend.localDataSource.getCountries())
    }

    @Test
    fun getCountriesListFallsBackToTheNetwork() = runTest {
        assertEquals(emptyList(), repository.getCountriesList())
        backend.replies["GET countries"] = egyptReply
        assertEquals(listOf(egypt), repository.getCountriesList())
    }

    @Test
    fun getUserCountryResolvesTheStoredCountryId() = runTest {
        backend.localDataSource.insertCountries(listOf(egypt))
        assertNull(repository.getUserCountry())
        backend.storage.saveUser(User(id = 1, countryId = 1))
        assertEquals(egypt, repository.getUserCountry())
    }

    @Test
    fun updateAppLanguageSavesTheUserAndClearsTheCountries() = runTest {
        backend.localDataSource.insertCountries(listOf(egypt))
        backend.replies["PUT device"] = """{"success":1}"""
        backend.replies["GET users/me"] = """{"success":1,"data":{"id":1,"first_name":"Jane"}}"""

        assertIs<ApiStatus.Success<Boolean>>(repository.updateAppLanguage("ar"))
        assertEquals("ar", backend.storage.getCurrentLanguage())
        assertEquals("Jane", backend.storage.getUser()?.firstName)
        assertNull(backend.localDataSource.getCountries())
    }

    @Test
    fun updateAppLanguageRollsBackWhenTheUserRefreshFails() = runTest {
        backend.replies["PUT device"] = """{"success":1}"""

        assertIs<ApiStatus.Error>(repository.updateAppLanguage("ar"))
        assertEquals("en", backend.storage.getCurrentLanguage())
    }
}
