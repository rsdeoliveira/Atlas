package br.com.atlas.app.data.model

data class ResultadoPesquisa(
    val id: Int,
    val identificador: String?,
    val nome: String?,
    val descricao: String?,
    val latitude: Double,
    val longitude: Double,
    val arquivoOrigemId: Int,
    val nomeArquivo: String
)
