package br.com.atlas.app.data.parser

import br.com.atlas.app.data.model.PontoGeografico
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.fail
import org.junit.Test
import java.io.ByteArrayInputStream

class KmlParserTest {

    private val parser = KmlParser()

    @Test
    fun parsesPointWithNameDescriptionAndCoordinates() {
        val points = parser.lerStream(kml("""
            <Placemark>
                <name>1234</name>
                <description>Marco principal</description>
                <Point><coordinates>-46.6333,-23.5505,0</coordinates></Point>
            </Placemark>
        """))

        assertEquals(
            listOf(PontoGeografico("1234", "1234", "Marco principal", -23.5505, -46.6333)),
            points
        )
    }

    @Test
    fun recognizesCurrentIdentifierFormatsAndPreservesNonMatchingEquipmentData() {
        val validNames = listOf(
            "1234", "12345", "123456", "12345678912", "BO123456789", "D0123456789",
            "001234", "PB123456789", "E0123456789", "W0123456789"
        )
        val invalidNames = listOf("123", "1234567", "12345678", "123456789123", "21L3", "02T1", "21H1", "ABC123", "12A456", "123 456", "")
        val names = validNames + invalidNames
        val points = parser.lerStream(kml(names.joinToString("") { name ->
            """
            <Placemark><name>$name</name><description>Descrição</description>
              <Point><coordinates>-46.6333,-23.5505,0</coordinates></Point>
            </Placemark>
            """.trimIndent()
        }))

        assertEquals(names.size, points.size)
        assertEquals(validNames, points.take(validNames.size).map { it.identificador })
        points.drop(validNames.size).forEachIndexed { index, point ->
            assertNull(point.identificador)
            assertEquals(invalidNames[index], point.nome)
            assertEquals("Descrição", point.descricao)
            assertEquals(-23.5505, point.latitude, 0.0)
            assertEquals(-46.6333, point.longitude, 0.0)
        }
    }

    @Test
    fun skipsMalformedAndOutOfRangeCoordinates() {
        val points = parser.lerStream(kml("""
            <Placemark><name>bad</name><Point><coordinates>n/a,10</coordinates></Point></Placemark>
            <Placemark><name>outside</name><Point><coordinates>181,10</coordinates></Point></Placemark>
            <Placemark><name>valid</name><Point><coordinates>180,90</coordinates></Point></Placemark>
        """))

        assertEquals(1, points.size)
        assertEquals("valid", points.single().nome)
        assertEquals(90.0, points.single().latitude, 0.0)
        assertEquals(180.0, points.single().longitude, 0.0)
        assertNull(points.single().identificador)
    }

    @Test
    fun readsNestedNameAndDescriptionTextIncludingCdata() {
        val points = parser.lerStream(kml("""
            <Placemark>
              <name>Marco <b>do</b><![CDATA[ central]]></name>
              <description>Linha <i>em destaque</i><![CDATA[ & final]]></description>
              <Point><coordinates>10,20,0</coordinates></Point>
            </Placemark>
        """))

        assertEquals("Marco do central", points.single().nome)
        assertEquals("Linha em destaque & final", points.single().descricao)
    }

    @Test
    fun usesCoordinatesFromOnlyTheFirstPoint() {
        val points = parser.lerStream(kml("""
            <Placemark><MultiGeometry>
              <Point><coordinates>10,20,0</coordinates></Point>
              <Point><coordinates>30,40,0</coordinates></Point>
            </MultiGeometry></Placemark>
        """))

        assertEquals(1, points.size)
        assertEquals(20.0, points.single().latitude, 0.0)
        assertEquals(10.0, points.single().longitude, 0.0)
    }

    @Test
    fun skipsPlacemarkWhenFirstPointHasNoCoordinates() {
        val points = parser.lerStream(kml("""
            <Placemark><MultiGeometry>
              <Point/>
              <Point><coordinates>30,40,0</coordinates></Point>
            </MultiGeometry></Placemark>
            <Placemark><MultiGeometry>
              <Point><coordinates>181,91,0</coordinates></Point>
              <Point><coordinates>30,40,0</coordinates></Point>
            </MultiGeometry></Placemark>
        """))

        assertEquals(emptyList<PontoGeografico>(), points)
    }

    @Test
    fun rejectsDoctypeDeclarations() {
        val xml = """
            <!DOCTYPE kml [<!ENTITY pointName "1234">]>
            <kml xmlns="http://www.opengis.net/kml/2.2">
              <Placemark><name>&pointName;</name><Point><coordinates>1,2</coordinates></Point></Placemark>
            </kml>
        """.trimIndent()

        try {
            parser.lerStream(ByteArrayInputStream(xml.toByteArray()))
            fail("DOCTYPE should be rejected")
        } catch (_: Exception) {
            // Rejection is expected: KML imports do not need DTD or entity declarations.
        }
    }

    private fun kml(placemarks: String) = ByteArrayInputStream(
        """
            <kml xmlns="http://www.opengis.net/kml/2.2">
              <Document>$placemarks</Document>
            </kml>
        """.trimIndent().toByteArray()
    )
}
