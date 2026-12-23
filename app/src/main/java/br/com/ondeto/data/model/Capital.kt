package br.com.ondeto.data.model

data class Capital(
    val name: String,
    val state: String,
    val uf: String,
    val region: String,
    val latitude: Double,
    val longitude: Double,
    val zoom: Byte = 13
) {
    companion object {
        val CAPITALS = listOf(
            Capital("Brasília", "Distrito Federal", "DF", "Centro-Oeste", -15.7975, -47.8919),
            Capital("Goiânia", "Goiás", "GO", "Centro-Oeste", -16.6869, -49.2648),
            Capital("Cuiabá", "Mato Grosso", "MT", "Centro-Oeste", -15.6010, -56.0974),
            Capital("Campo Grande", "Mato Grosso do Sul", "MS", "Centro-Oeste", -20.4697, -54.6201),
            Capital("São Paulo", "São Paulo", "SP", "Sudeste", -23.5505, -46.6333),
            Capital("Rio de Janeiro", "Rio de Janeiro", "RJ", "Sudeste", -22.9068, -43.1729),
            Capital("Belo Horizonte", "Minas Gerais", "MG", "Sudeste", -19.9167, -43.9345),
            Capital("Vitória", "Espírito Santo", "ES", "Sudeste", -20.3155, -40.3128),
            Capital("Curitiba", "Paraná", "PR", "Sul", -25.4284, -49.2733),
            Capital("Florianópolis", "Santa Catarina", "SC", "Sul", -27.5954, -48.5480),
            Capital("Porto Alegre", "Rio Grande do Sul", "RS", "Sul", -30.0346, -51.2177),
            Capital("Salvador", "Bahia", "BA", "Nordeste", -12.9714, -38.5014),
            Capital("Recife", "Pernambuco", "PE", "Nordeste", -8.0476, -34.8770),
            Capital("Fortaleza", "Ceará", "CE", "Nordeste", -3.7172, -38.5433),
            Capital("São Luís", "Maranhão", "MA", "Nordeste", -2.5307, -44.3068),
            Capital("Natal", "Rio Grande do Norte", "RN", "Nordeste", -5.7945, -35.2110),
            Capital("João Pessoa", "Paraíba", "PB", "Nordeste", -7.1150, -34.8631),
            Capital("Maceió", "Alagoas", "AL", "Nordeste", -9.6658, -35.7351),
            Capital("Teresina", "Piauí", "PI", "Nordeste", -5.0920, -42.8038),
            Capital("Aracaju", "Sergipe", "SE", "Nordeste", -10.9472, -37.0731),
            Capital("Manaus", "Amazonas", "AM", "Norte", -3.1190, -60.0217),
            Capital("Belém", "Pará", "PA", "Norte", -1.4558, -48.4902),
            Capital("Porto Velho", "Rondônia", "RO", "Norte", -8.7619, -63.9039),
            Capital("Rio Branco", "Acre", "AC", "Norte", -9.9753, -67.8249),
            Capital("Macapá", "Amapá", "AP", "Norte", 0.0356, -51.0705),
            Capital("Boa Vista", "Roraima", "RR", "Norte", 2.8235, -60.6758),
            Capital("Palmas", "Tocantins", "TO", "Norte", -10.2128, -48.3603)
        )
    }
}

