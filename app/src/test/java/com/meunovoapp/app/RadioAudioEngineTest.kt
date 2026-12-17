package com.meunovoapp.app

import com.meunovoapp.app.audio.RadioMode
import com.meunovoapp.app.model.MainState
import com.meunovoapp.app.viewmodel.MainViewModel
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class RadioAudioEngineTest {

    private lateinit var viewModel: MainViewModel

    @Before
    fun setUp() {
        viewModel = MainViewModel()
    }

    @Test
    fun testDefaultRadioState() {
        val state = viewModel.uiState.value
        assertEquals(RadioMode.WIFI_LOCAL, state.radioMode)
        assertEquals("CH-01 NEON", state.radioChannel)
        assertFalse(state.isPttPressed)
        assertFalse(state.isReceivingAudio)
        assertFalse(state.isCh5Unlocked)
    }

    @Test
    fun testRadioModeToggle() {
        viewModel.setRadioMode(RadioMode.INTERNET_GLOBAL)
        assertEquals(RadioMode.INTERNET_GLOBAL, viewModel.uiState.value.radioMode)

        viewModel.setRadioMode(RadioMode.WIFI_LOCAL)
        assertEquals(RadioMode.WIFI_LOCAL, viewModel.uiState.value.radioMode)
    }

    @Test
    fun testChannelSelectionStandard() {
        viewModel.selectChannel("CH-02 GLOBAL")
        assertEquals("CH-02 GLOBAL", viewModel.uiState.value.radioChannel)
    }

    @Test
    fun testCh5PasswordProtectionWrongPassword() {
        viewModel.selectChannel("CH-05 VIP 🔒")
        assertTrue(viewModel.uiState.value.showPasswordDialog)

        val isUnlocked = viewModel.verifyCh5Password("wrong_pass")
        assertFalse(isUnlocked)
        assertFalse(viewModel.uiState.value.isCh5Unlocked)
    }

    @Test
    fun testCh5PasswordProtectionCorrectPassword() {
        viewModel.selectChannel("CH-05 VIP 🔒")
        assertTrue(viewModel.uiState.value.showPasswordDialog)

        val isUnlocked = viewModel.verifyCh5Password("xxt")
        assertTrue(isUnlocked)
        assertTrue(viewModel.uiState.value.isCh5Unlocked)
        assertFalse(viewModel.uiState.value.showPasswordDialog)
        assertEquals("CH-05 VIP 🔒", viewModel.uiState.value.radioChannel)
    }

    @Test
    fun testAvailableChannelsCount() {
        assertEquals(5, viewModel.availableChannels.size)
        assertTrue(viewModel.availableChannels.contains("CH-05 VIP 🔒"))
    }
}
