package com.meunovoapp.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.KeyEvent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.meunovoapp.app.ui.components.*
import com.meunovoapp.app.ui.theme.MeuNovoAppTheme
import com.meunovoapp.app.ui.theme.TacticalBackground
import com.meunovoapp.app.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    private val audioPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.initAudioEngine(this)
        } else {
            Toast.makeText(this, "Permissão de microfone necessária para o Rádio PTT.", Toast.LENGTH_SHORT).show()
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

                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(TacticalBackground)
                ) { innerPadding ->
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(TacticalBackground)
                            .padding(innerPadding)
                    ) {
                        val isCoverScreen = maxHeight < 520.dp

                        if (isCoverScreen) {
                            // Layout Compacto Z Flip 5 (Tela de Capa - SEM ROLAGEM, 100% VISÍVEL NA TELA)
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    AppHeader(
                                        state = uiState,
                                        compact = true,
                                        onOpenServerIpSettings = { viewModel.showServerIpDialog() }
                                    )

                                    RadioModeSelector(
                                        currentMode = uiState.radioMode,
                                        onModeSelected = { mode -> viewModel.setRadioMode(mode) },
                                        compact = true
                                    )

                                    RadioPttCard(
                                        state = uiState,
                                        onPttPressChange = { isPressed ->
                                            if (checkAndRequestAudioPermission()) {
                                                viewModel.setPttPressed(isPressed, this@MainActivity)
                                            }
                                        },
                                        onNextChannelClick = {
                                            viewModel.nextRadioChannel(this@MainActivity)
                                        },
                                        compact = true
                                    )

                                    RadioChannelSelectorGrid(
                                        availableChannels = viewModel.availableChannels,
                                        selectedChannel = uiState.radioChannel,
                                        onChannelSelected = { channel ->
                                            viewModel.selectChannel(channel)
                                        },
                                        compact = true
                                    )
                                }

                                PaypalDonateButton(compact = true)
                            }
                        } else {
                            // Layout Principal Adaptativo (Tela Inteira) - SEM ROLAGEM, PADRÃO TÁTICO DARK RED
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 6.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    AppHeader(
                                        state = uiState,
                                        compact = false,
                                        onOpenServerIpSettings = { viewModel.showServerIpDialog() }
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    RadioModeSelector(
                                        currentMode = uiState.radioMode,
                                        onModeSelected = { mode -> viewModel.setRadioMode(mode) },
                                        compact = false
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    RadioPttCard(
                                        state = uiState,
                                        onPttPressChange = { isPressed ->
                                            if (checkAndRequestAudioPermission()) {
                                                viewModel.setPttPressed(isPressed, this@MainActivity)
                                            }
                                        },
                                        onNextChannelClick = {
                                            viewModel.nextRadioChannel(this@MainActivity)
                                        },
                                        compact = false
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    RadioChannelSelectorGrid(
                                        availableChannels = viewModel.availableChannels,
                                        selectedChannel = uiState.radioChannel,
                                        onChannelSelected = { channel ->
                                            viewModel.selectChannel(channel)
                                        },
                                        compact = false
                                    )
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    PaypalDonateButton(compact = false)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    AppDownloadSectionFooter()
                                }
                            }
                        }

                        // Diálogo de Senha para o Canal VIP CH-05 (Senha: xxt)
                        if (uiState.showPasswordDialog) {
                            Ch5PasswordDialog(
                                onConfirm = { password ->
                                    viewModel.verifyCh5Password(password)
                                },
                                onDismiss = {
                                    viewModel.dismissPasswordDialog()
                                }
                            )
                        }

                        // Diálogo de Configuração de IP do Servidor Global
                        if (uiState.showServerIpDialog) {
                            GlobalServerIpDialog(
                                currentIp = uiState.globalServerIp,
                                onConfirm = { ip ->
                                    viewModel.setGlobalServerIp(ip)
                                },
                                onDismiss = {
                                    viewModel.dismissServerIpDialog()
                                }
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

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_UP ||
            keyCode == KeyEvent.KEYCODE_VOLUME_DOWN ||
            keyCode == KeyEvent.KEYCODE_HEADSETHOOK ||
            keyCode == 228 // KEYCODE_PTT
        ) {
            if (checkAndRequestAudioPermission()) {
                viewModel.setPttPressed(true, this)
            }
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_UP ||
            keyCode == KeyEvent.KEYCODE_VOLUME_DOWN ||
            keyCode == KeyEvent.KEYCODE_HEADSETHOOK ||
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
