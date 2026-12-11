package com.llmhub.llmhub.utils

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class ZipExtractorSecurityTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun allowsNormalNestedEntries() {
        val targetDir = tempFolder.newFolder("sd_model")
        assertTrue(ZipExtractor.isSafeEntryPath(targetDir, "model.bin"))
        assertTrue(ZipExtractor.isSafeEntryPath(targetDir, "weights/unet.bin"))
    }

    @Test
    fun rejectsParentDirectoryTraversal() {
        val targetDir = tempFolder.newFolder("sd_model")
        assertFalse(ZipExtractor.isSafeEntryPath(targetDir, "../outside.txt"))
        assertFalse(ZipExtractor.isSafeEntryPath(targetDir, "sub/../../outside.txt"))
    }

    @Test
    fun rejectsSiblingPrefixTraversalBypass() {
        val targetDir = tempFolder.newFolder("sd_model")
        // Sibling path shares the same string prefix (".../sd_model") without a separator boundary.
        assertFalse(ZipExtractor.isSafeEntryPath(targetDir, "../sd_model_evil/payload.so"))
        val siblingTarget = File(targetDir.parentFile, "sd_model_evil")
        assertFalse(ZipExtractor.isSafeEntryPath(targetDir, "../${siblingTarget.name}/pwn.txt"))
    }
}
