package io.github.omar0o.silah

import android.content.Context
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import io.github.omar0o.silah.data.AppDatabase
import io.github.omar0o.silah.data.CommunicationLog
import io.github.omar0o.silah.data.FamilyMemory
import io.github.omar0o.silah.data.Relative
import io.github.omar0o.silah.data.model.CommunicationType
import io.github.omar0o.silah.data.model.RelationshipDegree
import io.github.omar0o.silah.data.model.RelativeGender
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RoomDatabaseTest {

    private lateinit var database: AppDatabase

    @get:Rule
    val migrationTestHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java,
        emptyList(),
        FrameworkSQLiteOpenHelperFactory()
    )

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun testInsertAndGetRelative() = runBlocking {
        val relative = Relative(
            id = 1,
            name = "أحمد علي",
            phone = "01012345678",
            relationshipDegree = RelationshipDegree.SIBLINGS,
            lastContactDate = System.currentTimeMillis(),
            contactIntervalDays = 7,
            notes = "أخي الكبير",
            gender = RelativeGender.MALE
        )

        database.relativeDao().insertRelative(relative)

        val retrieved = database.relativeDao().getRelativeById(1)
        assertNotNull(retrieved)
        assertEquals("أحمد علي", retrieved?.name)
        assertEquals("01012345678", retrieved?.phone)
        assertEquals(RelationshipDegree.SIBLINGS, retrieved?.relationshipDegree)
        assertEquals(RelativeGender.MALE, retrieved?.gender)
    }

    @Test
    fun testUpdateRelative() = runBlocking {
        val relative = Relative(
            id = 2,
            name = "محمود علي",
            phone = "01100000000",
            relationshipDegree = RelationshipDegree.PARENTS,
            lastContactDate = 0L,
            contactIntervalDays = 3
        )
        database.relativeDao().insertRelative(relative)

        val updatedRelative = relative.copy(name = "محمود علي (والدي)", lastContactDate = 10000L)
        database.relativeDao().updateRelative(updatedRelative)

        val result = database.relativeDao().getRelativeById(2)
        assertEquals("محمود علي (والدي)", result?.name)
        assertEquals(10000L, result?.lastContactDate)
    }

    @Test
    fun testDeleteRelativeCascadesLogsAndMemories() = runBlocking {
        val relative = Relative(
            id = 3,
            name = "عمر خالد",
            phone = "01200000000",
            relationshipDegree = RelationshipDegree.OTHER
        )
        database.relativeDao().insertRelative(relative)
        database.communicationLogDao().insertLog(
            CommunicationLog(id = 1, relativeId = 3, type = CommunicationType.CALL, timestamp = 1000L, notes = "مكالمة")
        )
        database.familyMemoryDao().insertMemory(
            FamilyMemory(id = 1, relativeId = 3, relativeName = "عمر خالد", title = "عيد", description = "ذكرى جميلة")
        )

        database.relativeDao().deleteRelative(relative)

        assertNull(database.relativeDao().getRelativeById(3))
        assertTrue(database.communicationLogDao().getLogsForRelative(3).first().isEmpty())
        assertTrue(database.familyMemoryDao().getMemoriesForRelative(3).first().isEmpty())
    }

    @Test
    fun testCommunicationLogsOrdering() = runBlocking {
        val relative = Relative(id = 10, name = "سارة", phone = "01500000000", relationshipDegree = RelationshipDegree.SIBLINGS, gender = RelativeGender.FEMALE)
        database.relativeDao().insertRelative(relative)

        val log1 = CommunicationLog(id = 1, relativeId = 10, type = CommunicationType.CALL, timestamp = 1000L, notes = "اطمئنان")
        val log2 = CommunicationLog(id = 2, relativeId = 10, type = CommunicationType.VISIT, timestamp = 2000L, notes = "زيارة منزلية")

        database.communicationLogDao().insertLog(log1)
        database.communicationLogDao().insertLog(log2)

        val logs = database.communicationLogDao().getLogsForRelative(10).first()
        assertEquals(2, logs.size)
        assertEquals(CommunicationType.VISIT, logs[0].type)
        assertEquals(CommunicationType.CALL, logs[1].type)

        database.communicationLogDao().deleteLogsForRelative(10)
        assertTrue(database.communicationLogDao().getLogsForRelative(10).first().isEmpty())
    }

    @Test
    fun testMigration4To5_normalizesEnumsCleansOrphansAndAddsCascadeForeignKeys() {
        val dbName = "migration-test-4-to-5"
        val dbV4 = migrationTestHelper.createDatabase(dbName, 4)

        // Seed v4 rows with legacy Arabic strings and orphaned child rows (relativeId = 999)
        dbV4.execSQL(
            "INSERT INTO relatives (id, name, phone, relationshipDegree, lastContactDate, contactIntervalDays, notes, photoUri) VALUES " +
                "(1, 'أمي', '0101', 'والدان', 1000, 3, '', NULL), " +
                "(2, 'أحمد', '0102', 'أشقاء', 2000, 7, '', NULL)"
        )
        dbV4.execSQL(
            "INSERT INTO communication_logs (id, relativeId, type, timestamp, notes) VALUES " +
                "(10, 1, 'اتصال هاتفي', 5000, 'مكالمة صالحة'), " +
                "(11, 2, 'زيارة', 6000, 'زيارة صالحة'), " +
                "(12, 999, 'رسالة', 7000, 'سجل يتيم')"
        )
        dbV4.execSQL(
            "INSERT INTO family_memories (id, relativeId, relativeName, title, description, imagePath, timestamp) VALUES " +
                "(20, 1, 'أمي', 'رمضان', 'إفطار عائلي', NULL, 8000), " +
                "(21, 999, 'مجهول', 'يتيم', 'يجب حذفه', NULL, 9000)"
        )
        dbV4.execSQL(
            "INSERT INTO quick_templates (id, title, content, category) VALUES " +
                "(30, 'الجمعة', 'جمعة مباركة', 'يوم الجمعة')"
        )
        dbV4.close()

        val dbV5 = migrationTestHelper.runMigrationsAndValidate(dbName, 5, true, AppDatabase.MIGRATION_4_5)

        // Verify relatives normalized + default gender UNSPECIFIED
        dbV5.query("SELECT id, relationshipDegree, gender FROM relatives ORDER BY id ASC").use { c ->
            assertEquals(2, c.count)
            c.moveToFirst()
            assertEquals("PARENTS", c.getString(1))
            assertEquals("UNSPECIFIED", c.getString(2))
            c.moveToNext()
            assertEquals("SIBLINGS", c.getString(1))
            assertEquals("UNSPECIFIED", c.getString(2))
        }

        // Verify communication_logs orphan cleaned + types normalized
        dbV5.query("SELECT id, relativeId, type FROM communication_logs ORDER BY id ASC").use { c ->
            assertEquals(2, c.count)
            c.moveToFirst()
            assertEquals(10, c.getInt(0))
            assertEquals("CALL", c.getString(2))
            c.moveToNext()
            assertEquals(11, c.getInt(0))
            assertEquals("VISIT", c.getString(2))
        }

        // Verify family_memories orphan cleaned
        dbV5.query("SELECT id, relativeId FROM family_memories").use { c ->
            assertEquals(1, c.count)
            c.moveToFirst()
            assertEquals(20, c.getInt(0))
        }

        // Verify quick_templates category normalized
        dbV5.query("SELECT category FROM quick_templates WHERE id = 30").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("FRIDAY", c.getString(0))
        }

        // Verify FK ON DELETE CASCADE at SQLite level
        dbV5.execSQL("PRAGMA foreign_keys = ON")
        dbV5.execSQL("DELETE FROM relatives WHERE id = 1")
        dbV5.query("SELECT COUNT(*) FROM communication_logs WHERE relativeId = 1").use { c ->
            c.moveToFirst()
            assertEquals(0, c.getInt(0))
        }
        dbV5.query("SELECT COUNT(*) FROM family_memories WHERE relativeId = 1").use { c ->
            c.moveToFirst()
            assertEquals(0, c.getInt(0))
        }

        dbV5.close()
    }
}
