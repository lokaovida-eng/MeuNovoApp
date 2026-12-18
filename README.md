# 📻 Rádio PTT Nextel Pro AMOLED Redside - Walkie-Talkie (v2.4.3)

Aplicativo profissional de comunicação **Rádio PTT Walkie-Talkie Nextel**, com suporte a transmissão **Wi-Fi Subnet Local** e **Rede Global Internet 24/7 WebSocket Nuvem (3G/4G/5G/Wi-Fi)** integrada ao Render Cloud.

---

## 📲 Download Direto do APK (Versão v2.4.3 Oficial)

| Aplicativo | Descrição | Link de Download Direto |
| :--- | :--- | :--- |
| 📻 **Rádio PTT Nextel Pro v2.4.3** | Servidor WebSocket Render + host padrão corrigido + interface AMOLED e PayPal | [👉 Baixar APK Rádio PTT v2.4.3 (OFICIAL)](https://github.com/lokaovida-eng/RadioPTTZFlip/releases/download/v2.4.3/RadioPTTNextelPro-v2.4.3-release.apk) |

---

## 🚀 Novidades da Versão v2.4.3 Pro

- Host padrão do Android agora aponta para o mesmo relay global usado pelo cliente Steam Deck.
- Compatibilidade corrigida com a API atual da biblioteca WebSockets no servidor.

### 1. 🌐 Servidor WebSocket Nuvem Render 24/7
- **WebSocket em Nuvem 24/7 (`radio-ptt-relay-server.onrender.com`)**: Transmissão de voz PTT em tempo real em todas as redes externas (3G/4G/5G/Wi-Fi).
- **Zero Configuração**: Ao abrir o aplicativo, a conexão é efetuada automaticamente sem intervenção do usuário.

### 2. 🔊 Beep Autêntico Nextel Direct Connect ("PI-PÍP!" & "PÍP-PI-PÓP!")
- **Beep de Início Nextel ("PI-PÍP!")**: Tom sintetizado duplo agudo (1800Hz + 2400Hz).
- **Roger Beep de Fim Nextel ("PÍP-PI-PÓP!")**: Tom decrescente tático (2400Hz -> 1800Hz -> 1200Hz).

### 3. 💳 Botão de Doação PayPal & Visual AMOLED Black 100%
- **Botão PayPal**: Doações diretas integradas no rodapé da interface.
- **Fundo AMOLED Black**: Fundo preto puro `#000000` com detalhes em Vermelho Crimson Neon (`#FF0033`).

---

## 🛠️ Como Compilar o Projeto

```bash
# Compilar o APK de release da Rádio PTT Nextel Pro (v2.4.3)
./gradlew app:assembleRadioRelease

# O arquivo APK gerado estará em:
# app/build/outputs/apk/radio/release/RadioRadioPTT-v2.4.3-release.apk
```
