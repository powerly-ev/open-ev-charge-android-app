package com.powerly.core.database

import app.cash.turbine.test
import com.powerly.core.domain.model.location.Country
import com.powerly.core.domain.model.user.User
import com.russhwolf.settings.MapSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class StorageManagerTest {
    private val settings = MapSettings()
    private val secureStorage = FakeSecureStorage()
    private val localDataSource = LocalDataSource(settings)
    private val storage = newStorage()

    private val user = User(id = 7, firstName = "Jane", appCurrency = "SAR", countryId = 3, accessToken = "secret")

    private fun newStorage() =
        StorageManager(settings, secureStorage, localDataSource, Dispatchers.Unconfined)

    @Test
    fun loginIsKeptAfterARestart() = runTest {
        assertFalse(storage.isLoggedIn())
        storage.saveLogin(user)

        val restarted = newStorage()
        assertTrue(restarted.isLoggedIn())
        assertEquals("secret", restarted.getUserToken())
        assertEquals("SAR", restarted.getCurrency())
        assertEquals(3, restarted.getCountryId())
    }

    @Test
    fun tokenIsOnlyInTheSecureStorage() = runTest {
        storage.saveLogin(user)
        assertEquals(listOf("secret"), secureStorage.values.values.toList())
        assertFalse(settings.keys.any { "secret" in settings.getString(it, "") })
    }

    @Test
    fun aTokenThatCannotBeSavedIsNotKept() = runTest {
        secureStorage.failOnSet = true
        storage.setUserToken("secret")
        assertEquals("", newStorage().getUserToken())
    }

    @Test
    fun flowsFollowTheLogin() = runTest {
        storage.loggedInFlow.test {
            assertFalse(awaitItem())
            storage.saveLogin(user)
            assertTrue(awaitItem())
            storage.clearLoginData()
            assertFalse(awaitItem())
        }
        storage.userFlow.test {
            assertNull(awaitItem())
            storage.saveUser(user)
            assertEquals("Jane", awaitItem()?.firstName)
        }
    }

    @Test
    fun clearLoginDataKeepsTheAppSettings() = runTest {
        val id = storage.getUniqueId()
        storage.setCurrentLanguage("ar")
        storage.setMessagingToken("fcm")
        storage.setShowOnBoarding(false)
        storage.setPinUserCurrency(true)
        storage.saveLogin(user)
        localDataSource.insertCountries(listOf(Country(1, "Egypt", "EG")))

        storage.clearLoginData()

        assertNull(storage.getUser())
        assertEquals("", storage.getUserToken())
        assertEquals("", storage.getMessagingToken())
        assertTrue(storage.shouldShowOnBoarding())
        assertFalse(storage.isPinUserCurrency())
        assertNull(localDataSource.getCountries())
        assertEquals("ar", storage.getCurrentLanguage())
        assertEquals(id, storage.getUniqueId())
    }

    @Test
    fun languageIsEnglishUntilItIsSet() = runTest {
        storage.languageFlow.test {
            assertEquals("en", awaitItem())
            storage.setCurrentLanguage("ar")
            assertEquals("ar", awaitItem())
        }
    }

    @Test
    fun registerNotificationIsOnlyForGuests() = runTest {
        assertTrue(storage.shouldShowRegisterNotification())
        storage.setShowRegisterNotification(false)
        assertFalse(storage.shouldShowRegisterNotification())
        storage.setShowRegisterNotification(true)
        storage.saveLogin(user)
        assertFalse(storage.shouldShowRegisterNotification())
    }

    @Test
    fun eachInstallHasItsOwnId() = runTest {
        val other = StorageManager(MapSettings(), FakeSecureStorage(), localDataSource, Dispatchers.Unconfined)
        assertNotEquals(storage.getUniqueId(), other.getUniqueId())
    }
}
