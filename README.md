# ⚡ VPN Grátis do Flavinho - Conexão Ultrarrápida, Segura & Cyberpunk

![Build Status](https://img.shields.io/github/actions/workflow/status/lokaovida-eng/MeuNovoApp/android.yml?branch=main&style=for-the-badge&logo=github&label=APK%20Build)
![Direct Download APK](https://img.shields.io/badge/Download_APK-v1.0.0-00FF66?style=for-the-badge&logo=android&logoColor=black)
![Android Version](https://img.shields.io/badge/Android-8.0%2B%20(API%2026%2B)-00E5FF?style=for-the-badge&logo=android)
![Kotlin](https://img.shields.io/badge/Kotlin-1.9.22-B000FF?style=for-the-badge&logo=kotlin)
![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-FF0055?style=for-the-badge&logo=jetpackcompose)
![License](https://img.shields.io/badge/License-MIT-FFFF00?style=for-the-badge)

---

## 📥 Downloads do Aplicativo (Instalação Direta)

Não é necessário compilar código fonte para instalar! Baixe diretamente o instalador Android (`.apk`):

[![Baixar APK](https://img.shields.io/badge/📥_BAIXAR_APK-Última_Versão-00FF66?style=for-the-badge&logo=android&logoColor=black)](https://github.com/lokaovida-eng/MeuNovoApp/releases/latest)

| Opção de Download | Descrição | Link de Download Direto |
| :--- | :--- | :--- |
| 🚀 **APK Oficial (Última Release)** | Arquivo `.apk` pronto para instalar em qualquer Android | [**👉 Baixar VPN Grátis do Flavinho APK (Releases)**](https://github.com/lokaovida-eng/MeuNovoApp/releases/latest) |
| ⚡ **APK Direto do Build (CI/CD)** | Compilação automática mais recente gerada pelo GitHub Actions | [**📦 Baixar Artefato APK no GitHub Actions**](https://github.com/lokaovida-eng/MeuNovoApp/actions) |

---

## 📲 Como Instalar no Celular Android

1. Abra a página de [**Releases**](https://github.com/lokaovida-eng/MeuNovoApp/releases/latest) no seu navegador pelo celular.
2. Baixe o arquivo **`VpnGratisDoFlavinho-v1.0.0-debug.apk`** ou **`VpnGratisDoFlavinho-v1.0.0-release.apk`**.
3. Ao abrir o arquivo baixado, se o Android solicitar, ative a opção **"Permitir desta fonte"** para concluir a instalação.
4. Abra a **VPN Grátis do Flavinho**, toque no botão central de energia e confirme a permissão de VPN do sistema. Pronto! Sua conexão estará 100% criptografada.

---

## ✨ Recursos Principais & Diferenciais

- 🔘 **Conexão em 1 Toque**: Botão central neon animado com indicador pulso de sinal para conectar ou desconectar em milissegundos.
- ⚡ **Seleção Inteligente de Servidor**: Detecta e conecta automaticamente ao servidor mais rápido e de menor latência.
- 🌐 **Rede de Servidores Globais**: Troca de país em tempo real com um clique:
  - 🇧🇷 Brasil (São Paulo)
  - 🇺🇸 Estados Unidos (Miami)
  - 🇩🇪 Alemanha (Frankfurt)
  - 🇯🇵 Japão (Tóquio)
  - 🇬🇧 Reino Unido (Londres)
- 📊 **Monitoramento Avançado de Rede**:
  - **IP Protegido** em tempo real
  - Cronômetro de tempo de navegação segura
  - Velocidade dinâmica de **Download e Upload** (Mbps)
  - Criptografia de ponta a ponta (**WireGuard / AES-256**)
- 🎨 **Design Neon Cyberpunk**: Cores vibrantes (Ciano, Verde, Roxo, Rosa), tema escuro nativo e animações fluidas a 60 fps.
- 🔒 **Serviço de VPN Android Nativo (`VpnService`)**: Integração oficial e segura diretamente no sistema operacional Android.
- 📱 **Otimizado para Dobráveis**: Compatível com telas externas de smartphones dobráveis (ex: Samsung Galaxy Z Flip Cover Display).

---

## 🛠️ Arquitetura & Tecnologias

```text
com.meunovoapp.app
├── model
│   ├── VpnServer.kt          # Modelo de dados dos servidores (IP, Latência, Emoji)
│   └── VpnState.kt           # Estado reativo da VPN e métricas de tráfego
├── service
│   └── NeonVpnService.kt     # Serviço Android VpnService com notificação contínua
├── ui
│   ├── components
│   │   └── NeonComponents.kt # Componentes visuais Compose (Power Button, Selector, Cards)
│   └── theme                 # Sistema de Cores Neon, Tipografia e Tema Cyberpunk
├── viewmodel
│   └── VpnViewModel.kt       # Gestão de estado reativa via StateFlow e Coroutines
└── MainActivity.kt           # Gerenciador de permissões e ciclo de vida da Activity
```

- **Linguagem**: Kotlin 1.9+
- **UI Toolkit**: Jetpack Compose (Material 3)
- **Gerenciamento de Estado**: MVVM + `StateFlow` + Kotlin Coroutines
- **Motor VPN**: `android.net.VpnService`
- **CI/CD**: GitHub Actions para compilação e publicação automática de APKs em Releases

---

## ⚙️ Como Compilar o Código Fonte Localmente

Se você é desenvolvedor e deseja compilar o projeto pelo Android Studio ou linha de comando:

```bash
# 1. Clonar o repositório
git clone https://github.com/lokaovida-eng/MeuNovoApp.git
cd MeuNovoApp

# 2. Compilar o APK
./gradlew assembleDebug

# O APK será gerado em: app/build/outputs/apk/debug/VpnGratisDoFlavinho-v1.0.0-debug.apk
```

---

## 📄 Licença

Este projeto está sob a licença [MIT](LICENSE). Desenvolvido com padrões profissionais de software.
