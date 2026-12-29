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
        val manifests = System.getProperty("builtManifests").orEmpty().split(File.pathSeparator).map(::File)
        // One of the app as released, and one of the debug build.
        assertEquals(manifests.toString(), 2, manifests.size)
        for (manifest in manifests) {
            val asked = permissions(manifest)
            // Or the manifest isn't being read.
            assertTrue("$manifest", "android.permission.ACTIVITY_RECOGNITION" in asked)
            assertFalse("$manifest asks for the internet", "android.permission.INTERNET" in asked)
        }
    }

    private fun permissions(manifest: File): List<String> {
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(manifest)
        return listOf("uses-permission", "uses-permission-sdk-23").flatMap { tag ->
            val found = document.getElementsByTagName(tag)
            (0 until found.length).map { (found.item(it) as Element).getAttribute("android:name") }
        }
    }
}
