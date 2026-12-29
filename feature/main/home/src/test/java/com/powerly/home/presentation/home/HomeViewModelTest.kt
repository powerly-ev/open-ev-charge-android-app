package com.powerly.home.presentation.home

import com.powerly.core.domain.model.AppInfo
import com.powerly.core.domain.model.SourceStatus
import com.powerly.core.domain.model.asErrorMessage
import com.powerly.core.domain.model.powerly.PowerSource
import com.powerly.core.domain.repository.PowerSourceRepository
import com.powerly.core.domain.repository.UserRepository
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeViewModelTest {

    private val userRepository = mockk<UserRepository>(relaxed = true)
    private val powerSourceRepository = mockk<PowerSourceRepository>(relaxed = true)
    private val appInfo = mockk<AppInfo>()
    private val viewModel = HomeViewModel(userRepository, powerSourceRepository, appInfo)

    @Test
    fun `isLoggedIn delegates to the user repository`() = runTest {
        coEvery { userRepository.isLoggedIn() } returns true

        assertTrue(viewModel.isLoggedIn())
    }

    @Test
    fun `supportNumber comes from appInfo`() {
        every { appInfo.supportNumber } returns "+100"

        assertEquals("+100", viewModel.supportNumber)
    }

    @Test
    fun `getPowerSourceFromDeepLink returns the station with the identifier`() = runTest {
        val source = PowerSource(id = "p1")
        coEvery { powerSourceRepository.getPowerSourceByIdentifier("ID-1") } returns
            SourceStatus.Success(source)
        assertEquals(source, viewModel.getPowerSourceFromDeepLink("ID-1"))
    }

    @Test
    fun `getPowerSourceFromDeepLink returns null when the lookup fails`() = runTest {
        coEvery { powerSourceRepository.getPowerSourceByIdentifier("ID-1") } returns
            SourceStatus.Error("not found".asErrorMessage)
        assertNull(viewModel.getPowerSourceFromDeepLink("ID-1"))
    }
}
