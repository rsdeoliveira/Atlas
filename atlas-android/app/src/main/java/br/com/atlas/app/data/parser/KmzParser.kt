package br.com.atlas.app.data.parser

import android.content.Context
import android.net.Uri
import java.util.zip.ZipInputStream

class KmzParser {

    fun extrairKml(context: Context, uri: Uri): ByteArray {

        val inputStream = context.contentResolver.openInputStream(uri)
            ?: throw IllegalArgumentException("Não foi possível abrir o arquivo KMZ.")

        inputStream.use { stream ->

            ZipInputStream(stream).use { zip ->

                var entrada = zip.nextEntry

                while (entrada != null) {

                    if (!entrada.isDirectory &&
                        entrada.name.endsWith(".kml", ignoreCase = true)
                    ) {

                        return zip.readBytes()
                    }

                    zip.closeEntry()
                    entrada = zip.nextEntry
                }
            }
        }

        throw IllegalArgumentException(
            "Nenhum arquivo KML foi encontrado dentro do KMZ."
        )
    }
}