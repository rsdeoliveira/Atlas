package br.com.atlas.app.data.parser

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayInputStream

@RunWith(AndroidJUnit4::class)
class KmlParserAndroidTest {

    private val parser = KmlParser()

    @Test
    fun parsesValidKmlOnAndroidRuntime() {
        val xml = """
            <kml xmlns="http://www.opengis.net/kml/2.2"><Placemark>
              <name>1234</name><description>Marco</description>
              <Point><coordinates>-46.6333,-23.5505,0</coordinates></Point>
            </Placemark></kml>
        """.trimIndent()

        val points = parser.lerStream(ByteArrayInputStream(xml.toByteArray()))

        assertEquals(1, points.size)
        assertEquals("1234", points.single().nome)
        assertEquals("Marco", points.single().descricao)
        assertEquals(-23.5505, points.single().latitude, 0.0)
        assertEquals(-46.6333, points.single().longitude, 0.0)
    }

    @Test
    fun readsNestedNameAndDescriptionTextIncludingCdataOnAndroidRuntime() {
        val xml = kml("""
            <Placemark>
              <name>Marco <b>do</b><![CDATA[ central]]></name>
              <description>Linha <i>em destaque</i><![CDATA[ & final]]></description>
              <Point><coordinates>10,20,0</coordinates></Point>
            </Placemark>
        """)

        val points = parser.lerStream(ByteArrayInputStream(xml.toByteArray()))

        assertEquals("Marco do central", points.single().nome)
        assertEquals("Linha em destaque & final", points.single().descricao)
    }

    @Test
    fun usesCoordinatesFromOnlyTheFirstPointOnAndroidRuntime() {
        val xml = kml("""
            <Placemark><MultiGeometry>
              <Point><coordinates>10,20,0</coordinates></Point>
              <Point><coordinates>30,40,0</coordinates></Point>
            </MultiGeometry></Placemark>
        """)

        val points = parser.lerStream(ByteArrayInputStream(xml.toByteArray()))

        assertEquals(1, points.size)
        assertEquals(20.0, points.single().latitude, 0.0)
        assertEquals(10.0, points.single().longitude, 0.0)
    }

    @Test
    fun skipsPlacemarkWhenFirstPointHasNoCoordinatesOnAndroidRuntime() {
        val xml = kml("""
            <Placemark><MultiGeometry>
              <Point/>
              <Point><coordinates>30,40,0</coordinates></Point>
            </MultiGeometry></Placemark>
            <Placemark><MultiGeometry>
              <Point><coordinates>181,91,0</coordinates></Point>
              <Point><coordinates>30,40,0</coordinates></Point>
            </MultiGeometry></Placemark>
        """)

        val points = parser.lerStream(ByteArrayInputStream(xml.toByteArray()))

        assertEquals(emptyList<Any>(), points)
    }

    @Test
    fun rejectsDoctypeOnAndroidRuntime() {
        val xml = """
            <!DOCTYPE kml [<!ENTITY pointName "1234">]>
            <kml xmlns="http://www.opengis.net/kml/2.2"><Placemark>
              <name>&pointName;</name><Point><coordinates>1,2</coordinates></Point>
            </Placemark></kml>
        """.trimIndent()

        assertThrows(Exception::class.java) {
            parser.lerStream(ByteArrayInputStream(xml.toByteArray()))
        }
    }

    @Test
    fun rejectsExternalEntityDeclarationsOnAndroidRuntime() {
        val xml = """
            <!DOCTYPE kml [<!ENTITY secret SYSTEM "file:///proc/version">]>
            <kml xmlns="http://www.opengis.net/kml/2.2"><Placemark>
              <name>&secret;</name><Point><coordinates>1,2</coordinates></Point>
            </Placemark></kml>
        """.trimIndent()

        assertThrows(Exception::class.java) {
            parser.lerStream(ByteArrayInputStream(xml.toByteArray()))
        }
    }

    private fun kml(placemarks: String) = """
        <kml xmlns="http://www.opengis.net/kml/2.2"><Document>$placemarks</Document></kml>
    """.trimIndent()
}
