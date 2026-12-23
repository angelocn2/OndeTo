package br.com.ondeto.data.model

data class MapRegion(
    val id: String,
    val name: String,
    val description: String,
    val fileName: String,
    val downloadUrl: String,
    val mirrorUrl: String,
    val sizeBytes: Long,
    val centerLat: Double,
    val centerLon: Double,
    val defaultZoom: Byte
) {
    val sizeFormatted: String
        get() {
            val mb = sizeBytes / (1024 * 1024)
            return if (mb >= 1000) {
                String.format("%.1f GB", sizeBytes / (1024.0 * 1024.0 * 1024.0))
            } else {
                "$mb MB"
            }
        }

    companion object {
        val ALL_REGIONS = listOf(
            MapRegion(
                id = "centro-oeste",
                name = "Centro-Oeste (com Brasília)",
                description = "Distrito Federal (Brasília), Goiás, Mato Grosso, Mato Grosso do Sul e Pantanal",
                fileName = "centro-oeste.map",
                downloadUrl = "https://download.mapsforge.org/maps/v5/south-america/brazil/centro-oeste.map",
                mirrorUrl = "https://ftp-stud.hs-esslingen.de/pub/Mirrors/download.mapsforge.org/maps/v5/south-america/brazil/centro-oeste.map",
                sizeBytes = 245478156L,
                centerLat = -15.7975,
                centerLon = -47.8919,
                defaultZoom = 12
            ),
            MapRegion(
                id = "sudeste",
                name = "Sudeste",
                description = "São Paulo, Rio de Janeiro, Minas Gerais e Espírito Santo",
                fileName = "sudeste.map",
                downloadUrl = "https://download.mapsforge.org/maps/v5/south-america/brazil/sudeste.map",
                mirrorUrl = "https://ftp-stud.hs-esslingen.de/pub/Mirrors/download.mapsforge.org/maps/v5/south-america/brazil/sudeste.map",
                sizeBytes = 805522030L,
                centerLat = -23.5505,
                centerLon = -46.6333,
                defaultZoom = 12
            ),
            MapRegion(
                id = "sul",
                name = "Sul",
                description = "Paraná, Santa Catarina e Rio Grande do Sul",
                fileName = "sul.map",
                downloadUrl = "https://download.mapsforge.org/maps/v5/south-america/brazil/sul.map",
                mirrorUrl = "https://ftp-stud.hs-esslingen.de/pub/Mirrors/download.mapsforge.org/maps/v5/south-america/brazil/sul.map",
                sizeBytes = 405798912L,
                centerLat = -25.4284,
                centerLon = -49.2733,
                defaultZoom = 12
            ),
            MapRegion(
                id = "nordeste",
                name = "Nordeste",
                description = "Bahia, Pernambuco, Ceará, Maranhão, Paraíba, Rio Grande do Norte, Alagoas, Piauí, Sergipe",
                fileName = "nordeste.map",
                downloadUrl = "https://download.mapsforge.org/maps/v5/south-america/brazil/nordeste.map",
                mirrorUrl = "https://ftp-stud.hs-esslingen.de/pub/Mirrors/download.mapsforge.org/maps/v5/south-america/brazil/nordeste.map",
                sizeBytes = 463470592L,
                centerLat = -12.9714,
                centerLon = -38.5014,
                defaultZoom = 12
            ),
            MapRegion(
                id = "norte",
                name = "Norte",
                description = "Amazonas, Pará, Acre, Rondônia, Roraima, Amapá e Tocantins",
                fileName = "norte.map",
                downloadUrl = "https://download.mapsforge.org/maps/v5/south-america/brazil/norte.map",
                mirrorUrl = "https://ftp-stud.hs-esslingen.de/pub/Mirrors/download.mapsforge.org/maps/v5/south-america/brazil/norte.map",
                sizeBytes = 297795584L,
                centerLat = -3.1190,
                centerLon = -60.0217,
                defaultZoom = 12
            ),
            MapRegion(
                id = "brasil",
                name = "Brasil Completo",
                description = "Todo o território nacional com todas as 27 unidades federativas e rodovias",
                fileName = "brazil.map",
                downloadUrl = "https://download.mapsforge.org/maps/v5/south-america/brazil.map",
                mirrorUrl = "https://ftp-stud.hs-esslingen.de/pub/Mirrors/download.mapsforge.org/maps/v5/south-america/brazil.map",
                sizeBytes = 2227075999L,
                centerLat = -14.2350,
                centerLon = -51.9253,
                defaultZoom = 5
            )
        )
    }
}

