package com.powerly.core.data.repository

import app.cash.turbine.test
import com.powerly.core.data.TestBackend
import com.powerly.core.data.datasource.remote.UserRemoteDataSource
import com.powerly.core.domain.model.ApiStatus
import com.powerly.core.domain.model.AuthStatus
import com.powerly.core.domain.model.user.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class UserRepositoryImplTest {
    private val backend = TestBackend()
    private val storage = backend.storage
    private val repository = UserRepositoryImpl(
        remoteDataSource = UserRemoteDataSource(backend.ktorClient),
        storageManager = storage,
        ioDispatcher = Dispatchers.Unconfined,
    )

    private val userReply = """{"success":1,"data":{"id":1,"first_name":"Jane","currency":"USD"}}"""
    private val login = User(id = 1, accessToken = "secret")

    @Test
    fun updateLocalBalanceSavesTheStoredUser() = runTest {
        repository.updateLocallBalance(50.0)
        assertNull(storage.getUser())

        storage.saveUser(User(id = 1))
        repository.updateLocallBalance(50.0)
        assertEquals(50.0, storage.getUser()?.balance)
    }

    @Test
    fun updateUserDetailsPinsTheCurrencyOnlyWhenItIsSupplied() = runTest {
        backend.replies["PUT users/me"] = userReply

        repository.updateUserDetails(firstName = "Jane")
        assertEquals("Jane", storage.getUser()?.firstName)
        assertFalse(storage.isPinUserCurrency())

        repository.updateUserDetails(currency = "USD")
        assertTrue(storage.isPinUserCurrency())
    }

    @Test
    fun updateUserDetailsDoesNotSaveWhenTheCallFails() = runTest {
        assertIs<ApiStatus.Error>(repository.updateUserDetails(firstName = "Jane"))
        assertNull(storage.getUser())
    }

    @Test
    fun getUserDetailsCachesTheUser() = runTest {
        backend.replies["GET users/me"] = userReply
        assertIs<ApiStatus.Success<User>>(repository.getUserDetails())
        assertEquals("Jane", storage.getUser()?.firstName)
    }

    @Test
    fun checkAuthenticationReturnsTheUser() = runTest {
        assertIs<AuthStatus.Error>(repository.checkAuthentication())
        backend.replies["GET users/me"] = userReply
        assertEquals("Jane", assertIs<AuthStatus.Success>(repository.checkAuthentication()).user.firstName)
    }

    @Test
    fun logoutEmitsTheEventAndClearsTheLogin() = runTest {
        storage.saveLogin(login)
        backend.replies["POST auth/logout"] = """{"success":1}"""

        repository.logoutEvent.test {
            assertIs<ApiStatus.Success<Boolean>>(repository.logout())
            assertTrue(awaitItem())
        }
        assertFalse(storage.isLoggedIn())
        assertTrue(storage.shouldShowRegisterNotification())
    }

    @Test
    fun logoutKeepsTheLoginWhenTheCallFails() = runTest {
        storage.saveLogin(login)
        assertIs<ApiStatus.Error>(repository.logout())
        assertTrue(storage.isLoggedIn())
    }

    @Test
    fun deleteUserClearsTheLogin() = runTest {
        storage.saveLogin(login)
        backend.replies["DELETE users/me"] = """{"success":1}"""
        assertIs<ApiStatus.Success<Boolean>>(repository.deleteUser())
        assertFalse(storage.isLoggedIn())
    }
}
