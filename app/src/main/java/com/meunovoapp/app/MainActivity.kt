package com.meunovoapp.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.meunovoapp.app.ui.components.*
import com.meunovoapp.app.ui.theme.MeuNovoAppTheme
import com.meunovoapp.app.ui.theme.NeonBackground
import com.meunovoapp.app.viewmodel.VpnViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: VpnViewModel by viewModels()

    private val vpnPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            viewModel.connectVpn(this)
        } else {
            Toast.makeText(this, "Permissão da VPN necessária para conectar.", Toast.LENGTH_SHORT).show()
        }
    }

    private val audioPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.initAudioEngine(this)
        } else {
            Toast.makeText(this, "Permissão de microfone necessária para a Rádio PTT.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        checkAndRequestAudioPermission()
        viewModel.initAudioEngine(this)

        setContent {
            MeuNovoAppTheme {
                val uiState by viewModel.uiState.collectAsState()
                val showServerSheet by viewModel.showServerSheet.collectAsState()

                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(NeonBackground)
                ) { innerPadding ->
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(NeonBackground)
                            .padding(innerPadding)
                    ) {
                        val isCoverScreen = maxHeight < 520.dp

                        if (isCoverScreen) {
                            // Layout Compacto Adaptativo para Tela de Capa (Galaxy Z Flip)
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Top
                            ) {
                                NeonHeader(status = uiState.status)

                                NeonRadioModeSelector(
                                    currentMode = uiState.radioMode,
                                    onModeSelected = { mode -> viewModel.setRadioMode(mode) }
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                NeonPttRadioButton(
                                    state = uiState,
                                    onPttPressChange = { isPressed ->
                                        if (checkAndRequestAudioPermission()) {
                                            viewModel.setPttPressed(isPressed, this@MainActivity)
                                        }
                                    },
                                    onNextChannelClick = {
                                        viewModel.nextRadioChannel(this@MainActivity)
                                    }
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                NeonNotepadCard(
                                    state = uiState,
                                    onNoteTextChange = { text -> viewModel.updateActiveNoteText(text) },
                                    onAddNoteClick = { viewModel.addNote(this@MainActivity) },
                                    onDeleteNoteClick = { index -> viewModel.deleteNote(index, this@MainActivity) }
                                )
                            }
                        } else {
                            // Layout Principal Responsivo (Tela Completa / Desdobrada)
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState()),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    NeonHeader(status = uiState.status)

                                    NeonRadioModeSelector(
                                        currentMode = uiState.radioMode,
                                        onModeSelected = { mode -> viewModel.setRadioMode(mode) }
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    NeonPowerButton(
                                        status = uiState.status,
                                        onPowerClick = {
                                            val prepareIntent = viewModel.prepareVpnIntent(this@MainActivity)
                                            if (prepareIntent != null) {
                                                vpnPermissionLauncher.launch(prepareIntent)
                                            } else {
                                                viewModel.toggleVpn(this@MainActivity)
                                            }
                                        }
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))

                                    NeonPttRadioButton(
                                        state = uiState,
                                        onPttPressChange = { isPressed ->
                                            if (checkAndRequestAudioPermission()) {
                                                viewModel.setPttPressed(isPressed, this@MainActivity)
                                            }
                                        },
                                        onNextChannelClick = {
                                            viewModel.nextRadioChannel(this@MainActivity)
                                        }
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    NeonServerSelectorCard(
                                        selectedServer = uiState.selectedServer,
                                        onSelectServerClick = { viewModel.openServerSheet() }
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    NeonInfoGrid(
                                        state = uiState,
                                        onFormatDuration = { viewModel.formatDuration(it) }
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    NeonNotepadCard(
                                        state = uiState,
                                        onNoteTextChange = { text -> viewModel.updateActiveNoteText(text) },
                                        onAddNoteClick = { viewModel.addNote(this@MainActivity) },
                                        onDeleteNoteClick = { index -> viewModel.deleteNote(index, this@MainActivity) }
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    NeonPaypalButton()
                                }

                                NeonGithubFooter()
                            }
                        }

                        if (showServerSheet) {
                            NeonServerListBottomSheet(
                                servers = viewModel.availableServers,
                                selectedServer = uiState.selectedServer,
                                onServerSelected = { server ->
                                    val prepareIntent = viewModel.prepareVpnIntent(this@MainActivity)
                                    if (prepareIntent != null) {
                                        vpnPermissionLauncher.launch(prepareIntent)
                                    } else {
                                        viewModel.selectServer(server, this@MainActivity)
                                    }
                                },
                                onDismiss = { viewModel.closeServerSheet() }
                            )
                        }
                    }
                }
            }
        }
    }

    private fun checkAndRequestAudioPermission(): Boolean {
        return if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            true
        } else {
            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            false
        }
    }

    override fun onKeyDown(keyCode: Int, event: android.view.KeyEvent?): Boolean {
        if (keyCode == android.view.KeyEvent.KEYCODE_VOLUME_UP ||
            keyCode == android.view.KeyEvent.KEYCODE_VOLUME_DOWN ||
            keyCode == android.view.KeyEvent.KEYCODE_HEADSETHOOK ||
            keyCode == 228 // KEYCODE_PTT
        ) {
            if (checkAndRequestAudioPermission()) {
                viewModel.setPttPressed(true, this)
            }
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: android.view.KeyEvent?): Boolean {
        if (keyCode == android.view.KeyEvent.KEYCODE_VOLUME_UP ||
            keyCode == android.view.KeyEvent.KEYCODE_VOLUME_DOWN ||
            keyCode == android.view.KeyEvent.KEYCODE_HEADSETHOOK ||
            keyCode == 228 // KEYCODE_PTT
        ) {
            if (checkAndRequestAudioPermission()) {
                viewModel.setPttPressed(false, this)
            }
            return true
        }
        return super.onKeyUp(keyCode, event)
    }
}
