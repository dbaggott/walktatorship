package app.dnbg.walktatorship

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

/** Keeps the promise of the privacy paper in the settings. */
class PrivacyTest {
    @Test
    fun noBuiltAppAsksForTheInternet() {
        for (manifest in manifests()) {
            val asked = permissions(manifest)
            // Or the manifest isn't being read.
            assertTrue("$manifest", "android.permission.ACTIVITY_RECOGNITION" in asked)
            assertFalse("$manifest asks for the internet", "android.permission.INTERNET" in asked)
        }
    }

    @Test
    fun nothingIsCopiedOffThePhone() {
        for (manifest in manifests()) {
            val app = elements(manifest, "application").single()
            assertEquals("$manifest", "false", app.getAttribute("android:allowBackup"))
            assertEquals("$manifest", "@xml/data_extraction_rules", app.getAttribute("android:dataExtractionRules"))
        }
        val rules = File("src/main/res/xml/data_extraction_rules.xml")
        // Each is a part of the app's storage that no other one covers.
        val private = listOf("root", "file", "database", "sharedpref")
        val all = private + private.map { "device_$it" } + "external"
        for (way in listOf("cloud-backup", "device-transfer")) {
            val section = elements(rules, way).single()
            assertEquals(way, 0, section.getElementsByTagName("include").length)
            val excluded = section.getElementsByTagName("exclude")
            val whole = (0 until excluded.length).map { excluded.item(it) as Element }
                .filter { it.getAttribute("path") == "." }
                .map { it.getAttribute("domain") }
            assertEquals(way, all.toSet(), whole.toSet())
        }
    }

    private fun manifests(): List<File> {
        val manifests = System.getProperty("builtManifests").orEmpty().split(File.pathSeparator).map(::File)
        // One of the app as released, and one of the debug build.
        assertEquals(manifests.toString(), 2, manifests.size)
        return manifests
    }

    private fun permissions(manifest: File): List<String> =
        listOf("uses-permission", "uses-permission-sdk-23").flatMap { tag ->
            elements(manifest, tag).map { it.getAttribute("android:name") }
        }

    private fun elements(xml: File, tag: String): List<Element> {
        val found = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml).getElementsByTagName(tag)
        return (0 until found.length).map { found.item(it) as Element }
    }
}
