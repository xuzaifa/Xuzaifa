package com.example

import com.example.data.PersistedTasbihData
import com.example.data.TasbihStorage
import com.example.ui.TasbihViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TasbihViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private class FakeTasbihStorage : TasbihStorage {
        private val state = MutableStateFlow(PersistedTasbihData())
        override val data: Flow<PersistedTasbihData> = state

        override suspend fun saveState(update: (PersistedTasbihData) -> PersistedTasbihData) {
            state.value = update(state.value)
        }
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun tapHeart_completesRoundAtTarget_andStartsNewRoundOnNextTap() = runTest(testDispatcher) {
        val viewModel = TasbihViewModel(FakeTasbihStorage())
        advanceUntilIdle()

        viewModel.onSelectTarget(33)
        repeat(32) {
            viewModel.onTapHeart()
        }
        advanceUntilIdle()

        assertEquals(32, viewModel.uiState.value.currentCount)
        assertEquals(0, viewModel.uiState.value.rounds)
        assertFalse(viewModel.uiState.value.isRoundComplete)

        // 33rd tap completes the round
        viewModel.onTapHeart()
        advanceUntilIdle()

        assertEquals(33, viewModel.uiState.value.currentCount)
        assertEquals(1, viewModel.uiState.value.rounds)
        assertEquals(33, viewModel.uiState.value.totalToday)
        assertTrue(viewModel.uiState.value.isRoundComplete)
        assertEquals(1f, viewModel.uiState.value.waterProgress, 0.001f)

        // 34th tap begins next round at 1
        viewModel.onTapHeart()
        advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.currentCount)
        assertEquals(1, viewModel.uiState.value.rounds)
        assertEquals(34, viewModel.uiState.value.totalToday)
    }

    @Test
    fun undoAndReset_updateCountsAccurately() = runTest(testDispatcher) {
        val viewModel = TasbihViewModel(FakeTasbihStorage())
        advanceUntilIdle()

        viewModel.onSelectTarget(33)
        repeat(33) { viewModel.onTapHeart() }
        advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.rounds)
        viewModel.onUndo()
        advanceUntilIdle()

        assertEquals(32, viewModel.uiState.value.currentCount)
        assertEquals(0, viewModel.uiState.value.rounds)
        assertEquals(32, viewModel.uiState.value.totalToday)

        viewModel.onResetCurrentCount()
        advanceUntilIdle()
        assertEquals(0, viewModel.uiState.value.currentCount)
        assertEquals(32, viewModel.uiState.value.totalToday)

        viewModel.onResetToday()
        advanceUntilIdle()
        assertEquals(0, viewModel.uiState.value.totalToday)
        assertEquals(0, viewModel.uiState.value.rounds)
    }

    @Test
    fun customDhikrAndOpenTarget_workAsExpected() = runTest(testDispatcher) {
        val viewModel = TasbihViewModel(FakeTasbihStorage())
        advanceUntilIdle()

        viewModel.onUpdateCustomDhikr(
            arabic = "يَا حَيُّ يَا قَيُّومُ",
            translit = "Ya Hayyu Ya Qayyum",
            meaning = "O Ever-Living, O Sustainer",
        )
        viewModel.onSelectTarget(0)
        repeat(10) { viewModel.onTapHeart() }
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Ya Hayyu Ya Qayyum", state.activeDhikr.transliteration)
        assertEquals(10, state.currentCount)
        assertEquals(0, state.rounds)
        assertFalse(state.isRoundComplete)
    }
}
