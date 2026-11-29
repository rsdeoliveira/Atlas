package br.com.atlas.app.data.parser

import android.content.Context
import android.net.Uri
import br.com.atlas.app.data.model.IdentificadorEquipamento
import br.com.atlas.app.data.model.PontoGeografico
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.InputStream

class KmlParser {

    fun lerArquivo(context: Context, uri: Uri): List<PontoGeografico> {

        val inputStream = context.contentResolver.openInputStream(uri)
            ?: throw IllegalArgumentException("Não foi possível abrir o arquivo.")

        return inputStream.use { stream ->
            lerStream(stream)
        }
    }

    fun lerStream(inputStream: InputStream): List<PontoGeografico> {

        val pontos = mutableListOf<PontoGeografico>()
        val factory = XmlPullParserFactory.newInstance()
        factory.isNamespaceAware = true
        val parser = factory.newPullParser()
        // Android's XmlPullParser defaults to not processing document declarations.
        // Read token events so a declaration is rejected instead of silently ignored.
        parser.setInput(inputStream, null)

        var placemarkAberto = false
        var primeiroPointEncontrado = false
        var profundidadePrimeiroPoint: Int? = null
        var nome: String? = null
        var descricao: String? = null
        var textoCoordenadas: String? = null

        while (parser.nextToken() != XmlPullParser.END_DOCUMENT) {
            when (parser.eventType) {
                XmlPullParser.DOCDECL -> throw org.xmlpull.v1.XmlPullParserException(
                    "DOCTYPE declarations are not supported in KML files."
                )
                XmlPullParser.START_TAG -> when (parser.name) {
                    "Placemark" -> {
                        placemarkAberto = true
                        primeiroPointEncontrado = false
                        profundidadePrimeiroPoint = null
                        nome = null
                        descricao = null
                        textoCoordenadas = null
                    }
                    "Point" -> if (placemarkAberto && !primeiroPointEncontrado) {
                        primeiroPointEncontrado = true
                        profundidadePrimeiroPoint = parser.depth
                    }
                    "name" -> if (placemarkAberto && nome == null) nome = lerTextoConteudo(parser)
                    "description" -> if (placemarkAberto && descricao == null) descricao = lerTextoConteudo(parser)
                    "coordinates" -> if (
                        placemarkAberto && profundidadePrimeiroPoint?.let { parser.depth > it } == true &&
                        textoCoordenadas == null
                    ) {
                        textoCoordenadas = lerTextoConteudo(parser)
                    }
                }
                XmlPullParser.END_TAG -> when (parser.name) {
                    "Point" -> if (parser.depth == profundidadePrimeiroPoint) {
                        profundidadePrimeiroPoint = null
                    }
                    "Placemark" -> if (placemarkAberto) {
                        val valores = textoCoordenadas?.split(",")
                        if (valores != null && valores.size >= 2) {
                            val longitude = valores[0].trim().toDoubleOrNull()
                            val latitude = valores[1].trim().toDoubleOrNull()
                            if (longitude != null && latitude != null &&
                                longitude in -180.0..180.0 && latitude in -90.0..90.0
                            ) {
                                pontos.add(
                                    PontoGeografico(
                                        identificador = IdentificadorEquipamento.reconhecer(nome),
                                        nome = nome,
                                        descricao = descricao,
                                        latitude = latitude,
                                        longitude = longitude
                                    )
                                )
                            }
                        }
                        placemarkAberto = false
                        primeiroPointEncontrado = false
                        profundidadePrimeiroPoint = null
                    }
                }
            }
        }

        return pontos
    }

    private fun lerTextoConteudo(parser: XmlPullParser): String {
        val profundidadeElemento = parser.depth
        val texto = StringBuilder()

        while (true) {
            when (parser.nextToken()) {
                XmlPullParser.TEXT, XmlPullParser.CDSECT, XmlPullParser.ENTITY_REF -> {
                    parser.text?.let(texto::append)
                }
                XmlPullParser.END_TAG -> if (parser.depth == profundidadeElemento) {
                    return texto.toString().trim()
                }
            }
        }
    }
}
