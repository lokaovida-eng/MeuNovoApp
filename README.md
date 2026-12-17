# 📻 Rádio PTT Nextel Pro - Walkie-Talkie Wi-Fi Local & Internet Global (v2.2.0)

Aplicativo profissional de comunicação **Rádio PTT Walkie-Talkie Nextel**, combinando transmissão **Wi-Fi Subnet Local** (sem necessidade de conexão à internet) e **Rádio Internet Global** em uma interface tática Cyberpunk Darkside otimizada para smartphones Android e dobráveis (Samsung Galaxy Z Flip 5).

---

## 📲 Download Direto do APK (Versão v2.2.0 Pro)

| Aplicativo | Descrição | Link de Download |
| :--- | :--- | :--- |
| 📻 **Rádio PTT Nextel Pro v2.2.0** | Seletor iPhone-Style + 5 Canais + Senha xxt no CH-05 + Beep Roger PTT + Anti-Eco | [👉 Baixar APK Rádio PTT v2.2.0](https://github.com/lokaovida-eng/RadioPTTZFlip/releases/download/v2.2.0/RadioPTTNextelPro-v2.2.0.apk) |

---

## 🚀 Principais Recursos da Versão v2.2.0 Pro

### 1. 🎛️ Toggle de Modo Estilo iPhone (Pill Switch)
- **Seletor Deslizante Animado**: Alternância instantânea entre `WI-FI LOCAL` (comunicação UDP multicast sem consumo de dados) e `INTERNET GLOBAL` (servidor relay e estações online).

### 2. 🎙️ Motor de Áudio Tático & Beep Roger PTT
- **Filtro Anti-Eco (Self-Packet Removal)**: Identificador único `SenderID` de 8-bytes por sessão que elimina microfonia, feedback e estalidos ao falar.
- **Beep Roger & Start Beep**: Tom sonoro característico de Walkie-Talkie ao pressionar e soltar o botão PTT.
- **Supressão de Ruído e AGC Nativo**: Filtro ativo via hardware Android com ganho de volume digital (2.5x).

### 3. 🔐 5 Canais Táticos & Canal VIP CH-05 (Senha `xxt`)
- **5 Canais**: `CH-01 MILITAR`, `CH-02 TÁTICO`, `CH-03 OPERAÇÕES`, `CH-04 COMANDO`, `CH-05 VIP 🔒`.
- **Proteção do CH-05**: Requer a senha tática `xxt` para desbloqueio.

### 4. 📱 Samsung Galaxy Z Flip 5 & Botões Físicos de Volume
- **Tela de Capa (Cover Display)**: Layout adaptativo ultra-compacto (< 520dp) sem necessidade de rolagem.
- **Botões Físicos PTT**: Segure os botões de `Volume +`, `Volume -` ou botão de headset para falar diretamente.

---

## 🛠️ Como Compilar o Projeto

```bash
# Compilar o APK da Rádio PTT Nextel Pro (Debug)
./gradlew app:assembleRadioDebug

# Compilar versão Release:
./gradlew app:assembleRadioRelease

# O arquivo APK gerado estará em:
# app/build/outputs/apk/radio/debug/RadioRadioPTT-v2.2.0-debug.apk
```
