package com.example

import com.example.data.crypto.KeystoreCryptoManager
import com.example.data.storage.ZipArchiver
import com.example.ui.components.FileCategory
import com.example.ui.components.formatFileSize
import com.example.ui.components.inferCategory
import com.example.ui.theme.BeeLockPalette
import com.example.ui.theme.colorSchemeFor
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.util.zip.ZipFile

class BeeLockCoreTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun `five color palettes produce distinct primary colors`() {
        assertEquals(5, BeeLockPalette.entries.size)
        val lightPrimaries = BeeLockPalette.entries.map { colorSchemeFor(it, darkTheme = false).primary }.toSet()
        val darkPrimaries = BeeLockPalette.entries.map { colorSchemeFor(it, darkTheme = true).primary }.toSet()
        assertEquals(5, lightPrimaries.size)
        assertEquals(5, darkPrimaries.size)
    }

    @Test
    fun `pin hashing and recovery key generation work`() {
        val crypto = KeystoreCryptoManager()
        val hash = crypto.hashPin("4829")
        assertTrue(crypto.verifyPin("4829", hash))
        assertFalse(crypto.verifyPin("0000", hash))

        val key1 = crypto.generateRecoveryKey()
        val key2 = crypto.generateRecoveryKey()
        assertEquals(19, key1.length)
        assertNotEquals(key1, key2)
    }

    @Test
    fun `zip archiver creates valid zip in output directory`() = runTest {
        val srcDir = tempFolder.newFolder("zip_test_src")
        val f1 = File(srcDir, "alpha.txt").apply { writeText("Hello BeeLock") }
        val f2 = File(srcDir, "beta.md").apply { writeText("# Archive") }
        val outDir = tempFolder.newFolder("zip_test_out")

        val res = ZipArchiver.compressToZip(listOf(f1, f2), outDir, "test_bundle")
        assertTrue(res.isSuccess)
        val zipFile = res.getOrThrow()
        assertTrue(zipFile.exists())
        ZipFile(zipFile).use { zip ->
            assertEquals(2, zip.size())
            assertTrue(zip.getEntry("alpha.txt") != null)
            assertTrue(zip.getEntry("beta.md") != null)
        }
    }

    @Test
    fun `file category inference and formatting work`() {
        assertEquals(FileCategory.CODE, inferCategory("Main.kt"))
        assertEquals(FileCategory.DOCUMENT, inferCategory("Guide.pdf"))
        assertEquals(FileCategory.APK, inferCategory("beelock.apk"))
        assertEquals(FileCategory.FONT, inferCategory("Inter.ttf"))
        assertEquals("1.0 KB", formatFileSize(1024L))
    }
}
