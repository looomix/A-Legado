package com.alegado.reader

import com.alegado.reader.utils.FileUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

/**
 * 文件工具回归：目录/扩展名过滤必须精确匹配，删除语义必须清晰可靠。
 */
class FileUtilsTest {

    private fun withTempDir(block: (File) -> Unit) {
        val root = Files.createTempDirectory("alegado-fileutils-test").toFile()
        try {
            block(root)
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun listDirsExcludesByExactDirectoryName() = withTempDir { root ->
        File(root, "foo").mkdirs()
        File(root, "foobar").mkdirs()
        File(root, "other").mkdirs()

        val dirs = FileUtils.listDirs(root.absolutePath, arrayOf("foobar"))
        assertEquals(listOf("foo", "other"), dirs.map { it.name }.sorted())
    }

    @Test
    fun listFilesMatchesAllowedExtensionsExactly() = withTempDir { root ->
        File(root, "a.epub").writeText("a")
        File(root, "b.pu").writeText("b")
        File(root, "c.txt").writeText("c")

        val files = FileUtils.listFiles(root.absolutePath, arrayOf("epub"))
        assertNotNull(files)
        assertEquals(listOf("a.epub"), files!!.map { it.name }.sorted())
    }

    @Test
    fun listFilesWithNullExtensionUsesAllFilesInsteadOfRecursing() = withTempDir { root ->
        File(root, "a.epub").writeText("a")
        File(root, "nested").mkdirs()

        val files = FileUtils.listFiles(root.absolutePath, null as String?)
        assertNotNull(files)
        assertEquals(listOf("a.epub"), files!!.map { it.name }.sorted())
    }

    @Test
    fun deleteDirectoryKeepsRootOnlyWhenRequested() = withTempDir { root ->
        val dir = File(root, "target")
        val nested = File(dir, "nested")
        nested.mkdirs()
        val leaf = File(nested, "leaf.txt").apply { writeText("x") }

        assertTrue(FileUtils.delete(dir, deleteRootDir = false))
        assertTrue(dir.exists())
        assertFalse(nested.exists())
        assertFalse(leaf.exists())

        File(dir, "again.txt").writeText("y")
        assertTrue(FileUtils.delete(dir, deleteRootDir = true))
        assertFalse(dir.exists())
    }

    @Test
    fun deleteFileAndMissingPathReturnExpectedResult() = withTempDir { root ->
        val file = File(root, "single.txt").apply { writeText("x") }
        assertTrue(FileUtils.delete(file))
        assertFalse(file.exists())
        assertFalse(FileUtils.delete(file))
    }
}
