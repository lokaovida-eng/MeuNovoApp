# 📻 🛡️ Repositório Oficial - Rádio PTT Z Flip & VPN Grátis do Flavinho

[![DOWNLOAD APK](https://img.shields.io/badge/📲_DOWNLOAD_APK-REPOSITORIO_OFICIAL-00E5FF?style=for-the-badge&logo=android)](https://github.com/lokaovida-eng/MeuNovoApp/releases)

---

## 📲 Links Diretos de Download dos Aplicativos (APK)

| Aplicativo / Módulo | Descrição do App | Link de Download Direto (APK) |
| :--- | :--- | :--- |
| 📻 **Rádio PTT Z Flip** | Rádio Wi-Fi Subnet Local + Rádio Internet Global + Suporte ao Z Flip | [👉 **Baixar APK Rádio PTT Z Flip**](https://github.com/lokaovida-eng/MeuNovoApp/releases) |
| 🛡️ **VPN Grátis do Flavinho** | VPN WireGuard com DNS Seguro e Roteamento para Não Derrubar a Internet | [👉 **Baixar APK VPN Grátis do Flavinho**](https://github.com/lokaovida-eng/MeuNovoApp/releases) |

---

## 🚀 Recursos Principais e Melhorias de Qualidade

### 1. 📻 Rádio PTT Unificada (Wi-Fi Local + Internet Global)
- **Seletor no Topo**: Alterna instantaneamente entre **RÁDIO WI-FI LOCAL** (`239.255.255.250:9999`) e **INTERNET GLOBAL**.
- **Motor de Áudio Low-Latency**: Fila de Jitter Buffer PCM 16-bit 16kHz que elimina engasgos, travamentos e áudio picotado.
- **Volume Booster (2.8x Digital Gain)**: Amplificador de volume digital para áudio alto e limpo.
- **Filtro de Ruído & Eco**: Ativação dos módulos `NoiseSuppressor` e `AutomaticGainControl` (AGC) do hardware Android.
- **Visualizador de Ondas**: Indicador gráfico dinâmico de amplitude RMS em tempo real.

### 2. 🛡️ VPN Grátis do Flavinho (Roteamento Corrigido)
- **Roteamento Corrigido**: Adicionados os servidores de DNS `8.8.8.8` e `1.1.1.1` e a diretiva de bypass `addDisallowedApplication(packageName)`. A internet do celular **continua funcionando normalmente sem cair ou travar** quando a VPN é ativada!
- **Servidores Rápidos**: Seleção instantânea de servidores otimizados com indicador de ping.

### 3. 📱 Suporte ao Samsung Galaxy Z Flip & Botões Físicos
- **Tela de Capa (Cover Display)**: Identificação automática de telas compactas (< 520dp) adaptando o layout para o visor externo do Galaxy Z Flip.
- **Acionamento Físico de PTT**: Segure os botões físicos de **Volume +** ou **Volume -** do Z Flip para transmitir áudio na rádio.

---

## 🛠️ Como Compilar o Projeto

```bash
# Compilar APK de Debug
./gradlew app:assembleDebug

# O APK estará disponível em:
app/build/outputs/apk/debug/VpnGratisDoFlavinho-v1.0.0-debug.apk
```

---

## 📜 Licença e Organização

Catalogado e mantido no repositório oficial no GitHub.
