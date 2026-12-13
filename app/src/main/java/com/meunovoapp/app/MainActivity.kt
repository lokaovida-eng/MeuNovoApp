package com.meunovoapp.app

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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MeuNovoAppTheme {
                val uiState by viewModel.uiState.collectAsState()
                val showServerSheet by viewModel.showServerSheet.collectAsState()

                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(NeonBackground)
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(NeonBackground)
                            .padding(innerPadding)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                NeonHeader(status = uiState.status)

                                Spacer(modifier = Modifier.height(10.dp))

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

                                Spacer(modifier = Modifier.height(16.dp))

                                NeonServerSelectorCard(
                                    selectedServer = uiState.selectedServer,
                                    onSelectServerClick = { viewModel.openServerSheet() }
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                NeonInfoGrid(
                                    state = uiState,
                                    onFormatDuration = { viewModel.formatDuration(it) }
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                NeonPttRadioButton(
                                    state = uiState,
                                    onPttPressChange = { isPressed ->
                                        viewModel.setPttPressed(isPressed, this@MainActivity)
                                    },
                                    onNextChannelClick = {
                                        viewModel.nextRadioChannel(this@MainActivity)
                                    }
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                NeonNotepadCard(
                                    state = uiState,
                                    onNoteTextChange = { text ->
                                        viewModel.updateActiveNoteText(text)
                                    },
                                    onAddNoteClick = {
                                        viewModel.addNote(this@MainActivity)
                                    },
                                    onDeleteNoteClick = { index ->
                                        viewModel.deleteNote(index, this@MainActivity)
                                    }
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                NeonPaypalButton()
                            }

                            NeonGithubFooter()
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

    override fun onKeyDown(keyCode: Int, event: android.view.KeyEvent?): Boolean {
        if (keyCode == android.view.KeyEvent.KEYCODE_VOLUME_UP ||
            keyCode == android.view.KeyEvent.KEYCODE_VOLUME_DOWN ||
            keyCode == android.view.KeyEvent.KEYCODE_HEADSETHOOK ||
            keyCode == 228 // KEYCODE_PTT
        ) {
            viewModel.setPttPressed(true, this)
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
            viewModel.setPttPressed(false, this)
            return true
        }
        return super.onKeyUp(keyCode, event)
    }
}
