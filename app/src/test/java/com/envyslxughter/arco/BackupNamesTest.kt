package com.envyslxughter.arco

import com.envyslxughter.arco.data.stats.Backup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** What the backup files are called: under "Arco", with the files of the old name still the app's. */
class BackupNamesTest {

    @Test
    fun aBackupMadeByHandIsNamedForDial() {
        assertEquals("Arco-backup-2026-12-02.json", Backup.manualName("2026-12-02"))
        assertTrue(Backup.suggestedName().startsWith("Arco-backup-"))
        assertTrue(Backup.suggestedName().endsWith(".json"))
    }

    @Test
    fun anAutomaticBackupIsNamedForDial() {
        assertEquals("Arco-auto-backup-", Backup.AUTO_PREFIX)
        assertEquals("2026-12-02-0930", Backup.autoStamp("Arco-auto-backup-2026-12-02-0930.json"))
    }

    @Test
    fun anAutomaticBackupOfTheOldNameIsStillOneOfTheApps() {
        assertEquals("2026-11-30-2215", Backup.autoStamp("arco-auto-backup-2026-11-30-2215.json"))
    }

    @Test
    fun otherFilesInTheFolderAreNotAutomaticBackups() {
        assertNull(Backup.autoStamp("Arco-backup-2026-12-02.json"))
        assertNull(Backup.autoStamp("arco-backup-2026-12-02.json"))
        assertNull(Backup.autoStamp("Arco-auto-backup-2026-12-02-0930.txt"))
        assertNull(Backup.autoStamp("notes.json"))
    }

    @Test
    fun oldAndNewNamesSortTogetherByWhenTheyWereMade() {
        val names = listOf(
            "arco-auto-backup-2026-12-01-0800.json",
            "Arco-auto-backup-2026-12-02-0800.json",
            "arco-auto-backup-2026-11-30-0800.json",
            "Arco-auto-backup-2026-12-03-0800.json",
        )
        val newestFirst = names.sortedByDescending { Backup.autoStamp(it) }
        assertEquals(
            listOf(
                "Arco-auto-backup-2026-12-03-0800.json",
                "Arco-auto-backup-2026-12-02-0800.json",
                "arco-auto-backup-2026-12-01-0800.json",
                "arco-auto-backup-2026-11-30-0800.json",
            ),
            newestFirst,
        )
    }
}
