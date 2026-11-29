package br.com.atlas.app.data.model

/** Centraliza os formatos de identificador aceitos para facilitar futuras extensões. */
object IdentificadorEquipamento {
    private val padroesAceitos = listOf(
        Regex("^[0-9]{4,6}$"),
        Regex("^[0-9]{11}$"),
        Regex("^[A-Z]{2}[0-9]{9}$"),
        Regex("^[A-Z][0-9]{10}$")
    )

    fun reconhecer(valor: String?): String? = valor?.takeIf { texto ->
        padroesAceitos.any { padrao -> padrao.matches(texto) }
    }
}
