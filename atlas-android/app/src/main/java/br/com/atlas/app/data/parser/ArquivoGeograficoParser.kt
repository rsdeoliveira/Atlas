package br.com.atlas.app.data.parser

import android.content.Context
import android.net.Uri
import br.com.atlas.app.data.model.PontoGeografico
import java.io.ByteArrayInputStream

class ArquivoGeograficoParser {

    private val kmlParser = KmlParser()
    private val kmzParser = KmzParser()

    fun lerArquivo(
        context: Context,
        uri: Uri,
        nomeArquivo: String
    ): List<PontoGeografico> {

        return when {
            nomeArquivo.endsWith(".kml", ignoreCase = true) -> {
                kmlParser.lerArquivo(context, uri)
            }

            nomeArquivo.endsWith(".kmz", ignoreCase = true) -> {
                val conteudoKml = kmzParser.extrairKml(context, uri)

                val inputStream = ByteArrayInputStream(conteudoKml)

                inputStream.use { stream ->
                    kmlParser.lerStream(stream)
                }
            }

            else -> {
                throw IllegalArgumentException(
                    "Formato de arquivo não suportado."
                )
            }
        }
    }
}