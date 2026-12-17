# 📻 Rádio PTT Nextel Pro AMOLED Redside - Walkie-Talkie (v2.3.1)

Aplicativo profissional de comunicação **Rádio PTT Walkie-Talkie Nextel**, com suporte a transmissão **Wi-Fi Subnet Local** e **Rede Global Internet (3G/4G/5G/Wi-Fi)** com Servidor de Relay UDP ativo.

---

## 📲 Download Direto do APK (Versão v2.3.1 AMOLED Redside Oficial)

| Aplicativo | Descrição | Link de Download Direto |
| :--- | :--- | :--- |
| 📻 **Rádio PTT Nextel Pro v2.3.1** | Servidor de Relay Global Ativo + Beep Autêntico Nextel + Fundo AMOLED Black 100% | [👉 Baixar APK Rádio PTT v2.3.1 (OFICIAL)](https://github.com/lokaovida-eng/RadioPTTZFlip/releases/download/v2.3.1/RadioPTTNextelPro-v2.3.1.apk) |

---

## 🚀 Novidades da Versão v2.3.1 Pro

### 1. 🌐 Servidor de Relay Global Integrado & Ativo
- **Servidor de Relay em Python (`server/relay_server.py`)**: Ativado para rotear e retransmitir voz PTT em tempo real em todas as redes externas (3G/4G/5G/Wi-Fi).

### 2. 🔊 Beep Autêntico Nextel Direct Connect ("PI-PÍP!" & "PÍP-PI-PÓP!")
- **Beep de Início Nextel ("PI-PÍP!")**: Tom sintetizado duplo agudo (1800Hz + 2400Hz).
- **Roger Beep de Fim Nextel ("PÍP-PI-PÓP!")**: Tom decrescente tático (2400Hz -> 1800Hz -> 1200Hz).

### 3. 🖤 Fundo AMOLED Black 100% & Vermelho Neon Crimson
- **Economia de Bateria & Contraste AMOLED**: Fundo preto puro `#000000` (AMOLED 100%) com iluminação Neon Crimson Red (`#FF0033`).

---

## 🛠️ Como Compilar o Projeto

```bash
# Compilar o APK da Rádio PTT Nextel Pro (v2.3.1)
./gradlew app:assembleRadioDebug

# O arquivo APK gerado estará em:
# app/build/outputs/apk/radio/debug/RadioRadioPTT-v2.3.1-debug.apk
```
