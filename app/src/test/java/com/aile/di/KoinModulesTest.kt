package com.aile.di

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.test.verify.verify
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class KoinModulesTest {

    @After
    fun tearDown() {
        stopKoin()
    }

    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun appModule_verifiesDependencyGraph() {
        appModule.verify()
    }

    @Test
    fun startKoin_loadsAppModuleAndStopsCleanly() {
        assertNull(GlobalContext.getOrNull())

        val koinApplication = startKoin {
            modules(appModule)
        }

        assertNotNull(koinApplication.koin)
        assertNotNull(GlobalContext.getOrNull())

        stopKoin()

        assertNull(GlobalContext.getOrNull())
    }

    @Test
    fun androidManifest_registersAileApplication() {
        val manifestFile = resolveManifestFile()
        assertTrue("AndroidManifest.xml should exist at ${manifestFile.path}", manifestFile.exists())

        val document = DocumentBuilderFactory.newInstance()
            .newDocumentBuilder()
            .parse(manifestFile)
        val applicationNode = document.getElementsByTagName("application").item(0)
        val applicationName = applicationNode?.attributes?.getNamedItem("android:name")?.nodeValue

        assertEquals(".AileApplication", applicationName)
    }

    private fun resolveManifestFile(): File {
        val moduleRelative = File("src/main/AndroidManifest.xml")
        return if (moduleRelative.exists()) {
            moduleRelative
        } else {
            File("app/src/main/AndroidManifest.xml")
        }
    }
}
