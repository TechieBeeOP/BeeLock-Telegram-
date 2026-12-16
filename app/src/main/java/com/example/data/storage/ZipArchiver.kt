package com.example.data.storage

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object ZipArchiver {

    suspend fun compressToZip(
        sources: List<File>,
        outputDir: File,
        archiveName: String,
        onProgress: (Float) -> Unit = {}
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            if (sources.isEmpty()) error("Select at least one file or folder to compress")
            outputDir.mkdirs()
            val cleanName = archiveName.trim().ifBlank { "BeeLock_Archive" }
                .let { if (it.endsWith(".zip", ignoreCase = true)) it else "$it.zip" }
            val outFile = File(outputDir, cleanName)

            val allFiles = mutableListOf<Pair<File, String>>()
            for (src in sources) {
                if (!src.exists()) continue
                if (src.isDirectory) {
                    val baseParent = src.parentFile ?: src
                    src.walkTopDown().filter { it.isFile }.forEach { child ->
                        val relPath = child.relativeTo(baseParent).path
                        allFiles.add(child to relPath)
                    }
                } else {
                    allFiles.add(src to src.name)
                }
            }

            if (allFiles.isEmpty()) error("No readable files found in selection")

            ZipOutputStream(BufferedOutputStream(FileOutputStream(outFile))).use { zos ->
                val buffer = ByteArray(8192)
                allFiles.forEachIndexed { index, (file, entryName) ->
                    zos.putNextEntry(ZipEntry(entryName))
                    BufferedInputStream(FileInputStream(file)).use { bis ->
                        while (true) {
                            val count = bis.read(buffer)
                            if (count <= 0) break
                            zos.write(buffer, 0, count)
                        }
                    }
                    zos.closeEntry()
                    onProgress((index + 1).toFloat() / allFiles.size.toFloat())
                }
            }
            outFile
        }
    }
}
