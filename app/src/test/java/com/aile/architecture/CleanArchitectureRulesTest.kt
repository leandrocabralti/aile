package com.aile.architecture

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class CleanArchitectureRulesTest {

    @Test
    fun domainLayer_hasNoAndroidDataOrUiImports() {
        val domainFiles = kotlinFilesIn("domain")
        assertTrue("domain layer should contain Kotlin source files", domainFiles.isNotEmpty())

        val forbiddenPrefixes = listOf(
            "android.",
            "androidx.",
            "com.aile.data.",
            "com.aile.ui."
        )

        assertNoForbiddenImports(
            layerName = "domain",
            files = domainFiles,
            forbiddenPrefixes = forbiddenPrefixes
        )
    }

    @Test
    fun dataLayer_doesNotDependOnUiLayer() {
        val dataFiles = kotlinFilesIn("data")
        assertTrue("data layer should contain Kotlin source files", dataFiles.isNotEmpty())

        assertNoForbiddenImports(
            layerName = "data",
            files = dataFiles,
            forbiddenPrefixes = listOf("com.aile.ui.")
        )
    }

    @Test
    fun uiLayer_doesNotDependOnDataLayer() {
        val uiFiles = kotlinFilesIn("ui")
        assertTrue("ui layer should contain Kotlin source files", uiFiles.isNotEmpty())

        assertNoForbiddenImports(
            layerName = "ui",
            files = uiFiles,
            forbiddenPrefixes = listOf("com.aile.data.")
        )
    }

    private fun assertNoForbiddenImports(
        layerName: String,
        files: List<File>,
        forbiddenPrefixes: List<String>
    ) {
        val violations = mutableListOf<String>()

        files.forEach { file ->
            file.readLines()
                .map(String::trim)
                .filter { it.startsWith("import ") }
                .map { it.removePrefix("import ").trim() }
                .forEach { importedSymbol ->
                    if (forbiddenPrefixes.any { prefix -> importedSymbol.startsWith(prefix) }) {
                        violations.add("${file.name} imports $importedSymbol")
                    }
                }
        }

        assertTrue(
            "Clean Architecture violation in '$layerName' layer: $violations",
            violations.isEmpty()
        )
    }

    private fun kotlinFilesIn(layer: String): List<File> {
        val baseDir = resolveMainSourceRoot()
        val layerDir = File(baseDir, layer)
        if (!layerDir.exists()) return emptyList()

        return layerDir.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .toList()
    }

    private fun resolveMainSourceRoot(): File {
        val moduleRelative = File("src/main/java/com/aile")
        return if (moduleRelative.exists()) {
            moduleRelative
        } else {
            File("app/src/main/java/com/aile")
        }
    }
}
