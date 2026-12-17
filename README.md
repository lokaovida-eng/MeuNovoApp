# 📻 Rádio PTT Z Flip 5 - Rádio Wi-Fi Local Subnet & Internet Global (Versão v2.1.0 Oficial)

Aplicativo oficial da **Rádio PTT Z Flip 5**, combinando rádio comunicador **Wi-Fi Subnet Local** (comunicação direta sem precisar de internet) e **Rádio Internet Global** (streaming e canais públicos online) em um único aplicativo otimizado para celulares Android e dispositivos dobráveis (Samsung Galaxy Z Flip 5).

---

## 📲 Download Direto do APK Oficial (Versão v2.1.0 - Lançada Agora)

| Aplicativo | Descrição | Download Direto (APK) |
| :--- | :--- | :--- |
| 📻 **Rádio PTT Z Flip v2.1.0** | Versão Oficial Darkside RGB sem tom azul + 5 Canais + Senha xxt no CH-05 | [👉 Baixar APK Rádio PTT v2.1.0](https://github.com/lokaovida-eng/RadioPTTZFlip/releases/download/v2.1.0/RadioPTTZFlip-v2.1.0-DarksideRGB-xxt.apk) |

---

## 🚀 Principais Recursos da Rádio

### 1. 📻 Rádio PTT Unificada (Wi-Fi Local + Internet Global)
- **Seletor no Topo**: Alternância instantânea entre `RÁDIO WI-FI LOCAL` (`239.255.255.250:9999`) e `INTERNET GLOBAL`.
- **Motor de Áudio Low-Latency**: Fila de *Jitter Buffer* PCM 16-bit 16kHz que elimina engasgos, travamentos e som picotado.
- **Volume Booster (Ganho Digital 2.8x)**: Amplificador de volume digital para som alto e limpo.
- **Filtro de Ruído & Eco**: Ativação dos módulos nativos `NoiseSuppressor` e `AutomaticGainControl` (AGC) do hardware Android.
- **Visualizador de Ondas RMS**: Indicador gráfico dinâmico de amplitude de voz em tempo real.
- **5 Canais & Senha no CH-05**: 5 canais disponíveis (`CH-01`, `CH-02`, `CH-03`, `CH-04`, `CH-05 VIP 🔒`), sendo o CH-05 desbloqueado apenas com a senha `xxt`.

### 2. 📱 Suporte ao Samsung Galaxy Z Flip 5 e Botões Físicos
- **Tela de Capa (Cover Display)**: Identificação automática de telas compactas (< 520dp) adaptando a interface para o visor externo do Galaxy Z Flip 5.
- **Acionamento Físico do PTT**: Suporte a segurar os botões físicos de `Volume +` ou `Volume -` para transmitir áudio na rádio sem precisar tocar na tela.

---

## 🛠️ Como Compilar o Projeto

```bash
# Compilar APK da Rádio PTT Z Flip
./gradlew app:assembleRadioDebug

# O arquivo APK estará disponível em:
# app/build/outputs/apk/radio/debug/RadioPTTZFlip-v2.1.0-DarksideRGB-xxt.apk
```

---

## 📜 Licença e Organização

Catalogado e mantido no repositório oficial no GitHub:
👉 `https://github.com/lokaovida-eng/RadioPTTZFlip`
