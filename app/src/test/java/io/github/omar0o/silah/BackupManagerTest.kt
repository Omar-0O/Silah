package io.github.omar0o.silah

import io.github.omar0o.silah.data.BackupManager
import io.github.omar0o.silah.data.CommunicationLog
import io.github.omar0o.silah.data.QuickTemplate
import io.github.omar0o.silah.data.Relative
import org.junit.Assert.*
import org.junit.Test

class BackupManagerTest {

    @Test
    fun testSuggestedFileName() {
        val fileName = BackupManager.suggestedFileName()
        assertTrue("Filename should start with silah_backup_", fileName.startsWith("silah_backup_"))
        assertTrue("Filename should end with .json", fileName.endsWith(".json"))
    }
}
