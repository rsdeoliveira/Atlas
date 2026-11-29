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
