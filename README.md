# ⚡ Vpn gratis do flavinho - Conexão Ultra Rápida & Segura

![Android Version](https://img.shields.io/badge/Android-8.0%2B-00FF66?style=for-the-badge&logo=android)
![Kotlin](https://img.shields.io/badge/Kotlin-1.9.22-00E5FF?style=for-the-badge&logo=kotlin)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-2024.02-B000FF?style=for-the-badge&logo=jetpackcompose)
![License](https://img.shields.io/badge/License-MIT-FF007F?style=for-the-badge)

Um aplicativo Android de VPN moderno, leve, rápido e com estilo visual **Neon Cyberpunk**. Projetado do zero em **Kotlin** com **Jetpack Compose** e **Material 3**, priorizando alto desempenho, facilidade de uso e suporte a uma vasta gama de versões do Android (Android 8.0 até Android 14+).

---

## ✨ Recursos Principais

- 🔘 **Conexão em 1 Toque**: Botão central neon animado com pulso de sinal para conectar ou desconectar instantaneamente.
- ⚡ **Seleção de VPN Mais Próxima**: Seleção automática inteligente do servidor mais rápido e de menor latência para a localização do usuário.
- 🌐 **Mudar de VPN Facilmente**: Botão dedicado para conectar a outros servidores em tempo real (Brasil, Estados Unidos, Alemanha, Japão, Reino Unido).
- 📊 **Informações Básicas & Avançadas da VPN**:
  - IP Protegido em tempo real
  - Cronômetro de tempo conectado
  - Medidor dinâmico de Download / Upload
  - Protocolo de criptografia ativo (WireGuard AES-256)
- 🎨 **Design Neon Cyberpunk**: Cores vibrantes (Neon Cyan, Green, Purple, Pink) com suporte nativo a modo escuro e animações fluidas.
- 🔒 **Serviço de VPN Android Nativo (`VpnService`)**: Integração segura via API oficial do sistema Android.
- 📱 **Compatibilidade Ampliada**: Leve, rápido e otimizado para celulares e dispositivos dobráveis (ex: Samsung Galaxy Z Flip Cover Screen).

---

## 🛠️ Tecnologias Utilizadas

- **Linguagem**: [Kotlin](https://kotlinlang.org/)
- **UI Toolkit**: [Jetpack Compose (Material 3)](https://developer.android.com/jetpack/compose)
- **Arquitetura**: MVVM (Model-View-ViewModel) + StateFlow
- **VPN Engine**: `android.net.VpnService`
- **Asynchrony**: Kotlin Coroutines & Flows
- **Build System**: Gradle KTS

---

## 🚀 Como Compilar e Gerar o APK

1. **Clonar o Repositório**:
   ```bash
   git clone https://github.com/lokaovida-eng/MeuNovoApp.git
   cd MeuNovoApp
   ```

2. **Gerar o APK de Debug**:
   ```bash
   ./gradlew :app:assembleDebug
   ```
   O APK será gerado em: `app/build/outputs/apk/debug/app-debug.apk`

3. **Instalar no Dispositivo via ADB**:
   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```

---

## 📱 Estrutura do Projeto

```text
com.meunovoapp.app
├── model
│   ├── VpnServer.kt        # Servidores VPN e metadados (IP, Latência, Localização)
│   └── VpnState.kt         # Estado da conexão e estatísticas em tempo real
├── service
│   └── NeonVpnService.kt   # Implementação do VpnService com Notificação Ongoing
├── ui
│   ├── components
│   │   └── NeonComponents.kt # Componentes Compose (Power Button, Selector, Cards)
│   └── theme               # Cores Neon, Tipografia e Tema Cyberpunk
├── viewmodel
│   └── VpnViewModel.kt     # Lógica de negócios e controle de estado
└── MainActivity.kt         # Activity Principal e gerenciamento de permissões da VPN
```

---

## 📄 Licença

Este projeto está sob a licença [MIT](LICENSE). Sinta-se à vontade para utilizar, modificar e contribuir!
