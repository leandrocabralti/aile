package com.aile

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class ColorsResourceTest {

    @Test
    fun grayF0F0F0ColorResourceId_isGenerated() {
        assertNotEquals(0, R.color.gray_f0f0f0)
    }

    @Test
    fun colorsXml_containsGrayF0F0F0WithExpectedValue() {
        val colorsFile = resolveColorsXmlFile()
        assertTrue("colors.xml should exist at ${colorsFile.path}", colorsFile.exists())

        val colors = parseColorResources(colorsFile)

        assertEquals("#F0F0F0", colors["gray_f0f0f0"])
    }

    private fun resolveColorsXmlFile(): File {
        val moduleRelative = File("src/main/res/values/colors.xml")
        return if (moduleRelative.exists()) {
            moduleRelative
        } else {
            File("app/src/main/res/values/colors.xml")
        }
    }

    private fun parseColorResources(file: File): Map<String, String> {
        val document = DocumentBuilderFactory.newInstance()
            .newDocumentBuilder()
            .parse(file)
        val nodes = document.getElementsByTagName("color")

        return buildMap {
            for (index in 0 until nodes.length) {
                val node = nodes.item(index)
                val name = node.attributes?.getNamedItem("name")?.nodeValue ?: continue
                put(name, node.textContent)
            }
        }
    }
}
