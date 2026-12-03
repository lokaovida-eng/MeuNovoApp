package com.meunovoapp.app.model

data class VpnServer(
    val id: String,
    val name: String,
    val country: String,
    val flagEmoji: String,
    val pingMs: Int,
    val ipAddress: String,
    val location: String,
    val isFastest: Boolean = false
) {
    companion object {
        val DEFAULT_LIST = listOf(
            VpnServer(
                id = "br_sp_01",
                name = "Brasil - São Paulo (Mais Próximo)",
                country = "Brasil",
                flagEmoji = "🇧🇷",
                pingMs = 12,
                ipAddress = "185.220.101.42",
                location = "São Paulo, SP",
                isFastest = true
            ),
            VpnServer(
                id = "us_mia_01",
                name = "Estados Unidos - Miami",
                country = "Estados Unidos",
                flagEmoji = "🇺🇸",
                pingMs = 115,
                ipAddress = "142.250.217.206",
                location = "Miami, FL"
            ),
            VpnServer(
                id = "de_fra_01",
                name = "Alemanha - Frankfurt",
                country = "Alemanha",
                flagEmoji = "🇩🇪",
                pingMs = 185,
                ipAddress = "198.51.100.89",
                location = "Frankfurt"
            ),
            VpnServer(
                id = "jp_tyo_01",
                name = "Japão - Tóquio",
                country = "Japão",
                flagEmoji = "🇯🇵",
                pingMs = 240,
                ipAddress = "203.0.113.15",
                location = "Tóquio"
            ),
            VpnServer(
                id = "uk_lon_01",
                name = "Reino Unido - Londres",
                country = "Reino Unido",
                flagEmoji = "🇬🇧",
                pingMs = 160,
                ipAddress = "195.154.122.10",
                location = "Londres"
            )
        )

        fun getFastestServer(): VpnServer = DEFAULT_LIST.first()
    }
}
