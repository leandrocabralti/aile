package com.aile

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class StringsResourceTest {

    @Test
    fun estadoStringResourceId_isGenerated() {
        assertNotEquals(0, R.string.estado)
    }

    @Test
    fun cidadeStringResourceId_isGenerated() {
        assertNotEquals(0, R.string.cidade)
    }

    @Test
    fun stringsXml_containsEstadoWithExpectedValue() {
        val stringsFile = resolveStringsXmlFile()
        assertTrue("strings.xml should exist at ${stringsFile.path}", stringsFile.exists())

        val strings = parseStringResources(stringsFile)

        assertEquals("Estado", strings["estado"])
    }

    @Test
    fun paisStringResourceId_isGenerated() {
        assertNotEquals(0, R.string.pais)
    }

    @Test
    fun stringsXml_containsPaisWithExpectedValue() {
        val stringsFile = resolveStringsXmlFile()
        assertTrue("strings.xml should exist at ${stringsFile.path}", stringsFile.exists())

        val strings = parseStringResources(stringsFile)

        assertEquals("País", strings["pais"])
    }

    @Test
    fun stringsXml_containsCidadeWithExpectedValue() {
        val stringsFile = resolveStringsXmlFile()
        assertTrue("strings.xml should exist at ${stringsFile.path}", stringsFile.exists())

        val strings = parseStringResources(stringsFile)

        assertEquals("cidade", strings["cidade"])
    }

    private fun resolveStringsXmlFile(): File {
        val moduleRelative = File("src/main/res/values/strings.xml")
        return if (moduleRelative.exists()) {
            moduleRelative
        } else {
            File("app/src/main/res/values/strings.xml")
        }
    }

    private fun parseStringResources(file: File): Map<String, String> {
        val document = DocumentBuilderFactory.newInstance()
            .newDocumentBuilder()
            .parse(file)
        val nodes = document.getElementsByTagName("string")

        return buildMap {
            for (index in 0 until nodes.length) {
                val node = nodes.item(index)
                val name = node.attributes?.getNamedItem("name")?.nodeValue ?: continue
                put(name, node.textContent)
            }
        }
    }
}
