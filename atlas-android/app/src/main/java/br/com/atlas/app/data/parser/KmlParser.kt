package br.com.atlas.app.data.parser

import android.content.Context
import android.net.Uri
import br.com.atlas.app.data.model.PontoGeografico
import org.w3c.dom.Element
import org.xml.sax.InputSource
import java.io.InputStream
import javax.xml.parsers.DocumentBuilderFactory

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

        val factory = DocumentBuilderFactory.newInstance()
        factory.isNamespaceAware = true
        val builder = factory.newDocumentBuilder()

        val document = builder.parse(InputSource(inputStream))

        val placemarks = document.getElementsByTagNameNS("*", "Placemark")

        for (i in 0 until placemarks.length) {

            val placemark = placemarks.item(i) as Element

            val geometria = placemark.getElementsByTagNameNS("*", "Point")

            if (geometria.length == 0) continue

            val coordenadas = geometria.item(0) as Element
            val elementosCoordenadas =
                coordenadas.getElementsByTagNameNS("*", "coordinates")

            if (elementosCoordenadas.length == 0) continue

            val valores = elementosCoordenadas.item(0)
                .textContent.trim()
                .split(",")

            if (valores.size < 2) continue

            val longitude = valores[0].trim().toDoubleOrNull() ?: continue
            val latitude = valores[1].trim().toDoubleOrNull() ?: continue

// Valida os limites geográficos das coordenadas.
            if (longitude !in -180.0..180.0) continue
            if (latitude !in -90.0..90.0) continue

            val nome = placemark
                .getElementsByTagNameNS("*", "name")
                .item(0)?.textContent?.trim()

            val identificador = nome?.takeIf {
                it.matches(Regex("\\d{4,11}"))
            }

            val descricao = placemark
                .getElementsByTagNameNS("*", "description")
                .item(0)?.textContent?.trim()

            pontos.add(
                PontoGeografico(
                    identificador = identificador,
                    nome = nome,
                    descricao = descricao,
                    latitude = latitude,
                    longitude = longitude
                )
            )
        }

        return pontos
    }
}