# 📻 🛡️ VPN & Rádio PTT Z Flip - Aplicativo Único Unificado

[![DOWNLOAD APK](https://img.shields.io/badge/📲_DOWNLOAD_APK-VERSAO_UNIFICADA-00E5FF?style=for-the-badge&logo=android)](https://github.com/lokaovida-eng/MeuNovoApp/releases)

Este repositório contém o **aplicativo unificado** que consolida os 3 aplicativos em um único repositório no GitHub e gera um **único APK** totalmente responsivo e adaptativo.

---

## 🚀 Principais Recursos e Melhorias de Qualidade

### 1. 📻 Seletor Superior de Modo de Rádio
- **📻 Rádio Wi-Fi (Rede Local Subnet)**: Transmissão PTT em tempo real via UDP Multicast (`239.255.255.250:9999`) sem necessidade de conexão com a internet pública.
- **🌍 Rádio Internet Global**: Conexão com a rede global pública de streaming de rádio e salas PTT mundiais.

### 2. 🎙️ Motor de Áudio de Alta Fidelidade (Audio Engine Overhaul)
- **Latência Ultra Baixa & Sem Picotados**: Implementado Jitter Buffer dinâmico com processamento PCM 16-bit 16kHz Mono em tempo real.
- **Aumento de Volume (Volume Booster)**: Aplicado ganho digital de 2.8x com proteção de corte para resolver volume baixo.
- **Filtro de Ruído & Eco**: Ativação automática de `NoiseSuppressor` e `AutomaticGainControl` (AGC) do sistema Android.
- **Visualizador de Ondas**: Indicador visual dinâmico que responde em tempo real à amplitude de voz e recebimento de áudio.

### 3. 📱 Design Adaptativo para Samsung Galaxy Z Flip & Qualquer Tela
- **Detecção Dinâmica de Tela**: Ajusta automaticamente a interface para telas pequenas como a **Tela de Capa (Cover Display do Z Flip)** ou telas desdobradas grandes.
- **Suporte a Botões Físicos**: Acione o PTT segurando os botões físicos de **Volume +** ou **Volume -** do Z Flip/smartphone.
- **Cover Screen Widget**: Widget exclusivo de tela de capa para acionar a VPN e visualizar notas rápidas.

### 4. 🎨 Tema Neon Profissional Refinado
- Paleta em tom escuro sério e elegante (`#0A0E17` / `#121A29`) com acentos Neon vibrantes (`#00E5FF`, `#00E676`, `#7C4DFF`).
- Animações táticas com escala de pressão suave e resposta háptica nos botões.

---

## 🛠️ Como Compilar o APK Unificado

```bash
# Compilar APK de depuração (Debug)
./gradlew app:assembleDebug

# O APK gerado estará disponível em:
app/build/outputs/apk/debug/VpnGratisDoFlavinho-v1.0.0-debug.apk
```

---

## 📜 Licença e Repositório

Catalogado e mantido como repositório único oficial no GitHub.
