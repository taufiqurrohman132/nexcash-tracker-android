package com.monic.app

import com.monic.app.feature.settings.domain.model.AppThemeMode
import com.monic.app.feature.settings.presentation.currency.FakeSettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainActivityViewModelTest {

    private lateinit var testDispatcher: TestDispatcher
    private lateinit var settingsRepository: FakeSettingsRepository
    private lateinit var viewModel: MainActivityViewModel

    @BeforeEach
    fun setUp() {
        testDispatcher = StandardTestDispatcher()
        Dispatchers.setMain(testDispatcher)
        settingsRepository = FakeSettingsRepository(
            initialThemeMode = AppThemeMode.DARK,
            initialColor = "#003DFF",
        )
        viewModel = MainActivityViewModel(settingsRepository)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `uiState awal adalah Loading`() {
        assertEquals(MainActivityUiState.Loading, viewModel.uiState.value)
    }

    @Test
    fun `uiState bertransisi ke Success ketika settings dipancarkan`() = runTest(testDispatcher) {
        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        testScheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is MainActivityUiState.Success)
        val successState = state as MainActivityUiState.Success
        assertEquals(AppThemeMode.DARK, successState.settings.themeMode)
        assertEquals("#003DFF", successState.settings.color)

        collectJob.cancel()
    }
}
