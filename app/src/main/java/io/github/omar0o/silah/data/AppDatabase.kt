package io.github.omar0o.silah.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import io.github.omar0o.silah.core.util.SilaLogger

@Database(
    entities = [Relative::class, CommunicationLog::class, QuickTemplate::class, FamilyMemory::class],
    version = 5,
    exportSchema = true
)
@TypeConverters(SilahTypeConverters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun relativeDao(): RelativeDao
    abstract fun communicationLogDao(): CommunicationLogDao
    abstract fun quickTemplateDao(): QuickTemplateDao
    abstract fun familyMemoryDao(): FamilyMemoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `quick_templates` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `content` TEXT NOT NULL,
                        `category` TEXT NOT NULL
                    )"""
                )
                seedDefaultTemplates(db)
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `family_memories` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `relativeId` INTEGER NOT NULL,
                        `relativeName` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `imagePath` TEXT,
                        `timestamp` INTEGER NOT NULL
                    )"""
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `relatives` ADD COLUMN `photoUri` TEXT DEFAULT NULL")
            }
        }

        /**
         * v4 → v5:
         * - Add `gender` column (`UNSPECIFIED` default) to `relatives`
         * - Normalize legacy Arabic/English strings to typed enum names
         * - Rebuild `communication_logs` and `family_memories` with `FOREIGN KEY (ON DELETE CASCADE)`
         *   and `relativeId` indexes while dropping any legacy orphaned rows
         */
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // 1. Add gender column to relatives
                db.execSQL(
                    "ALTER TABLE `relatives` ADD COLUMN `gender` TEXT NOT NULL DEFAULT 'UNSPECIFIED'"
                )

                // 2. Normalize relationshipDegree values to RelationshipDegree enum names
                db.execSQL(
                    """UPDATE `relatives` SET `relationshipDegree` = CASE
                        WHEN TRIM(`relationshipDegree`) IN ('PARENTS', 'والدان', 'الوالدان', 'أب', 'اب', 'أم', 'ام', 'والد', 'والدة', 'جد', 'جدة', 'Parents', 'Father', 'Mother', 'Parent', 'Grandfather', 'Grandmother', 'بابا', 'ماما') THEN 'PARENTS'
                        WHEN TRIM(`relationshipDegree`) IN ('SIBLINGS', 'أشقاء', 'الأشقاء', 'اشقاء', 'أخ', 'اخ', 'أخت', 'اخت', 'شقيق', 'شقيقة', 'Siblings', 'Sibling', 'Brother', 'Sister') THEN 'SIBLINGS'
                        WHEN TRIM(`relationshipDegree`) IN ('UNCLES_AUNTS', 'أعمام/أخوال', 'الأعمام والأخوال', 'اعمام/اخوال', 'عم', 'عمة', 'خال', 'خالة', 'عمي', 'عمتي', 'خالي', 'خالتي', 'Uncles/Aunts', 'Uncles & Aunts', 'Uncle', 'Aunt') THEN 'UNCLES_AUNTS'
                        WHEN TRIM(`relationshipDegree`) IN ('EXTENDED_FAMILY', 'العائلة الممتدة', 'Extended Family') THEN 'EXTENDED_FAMILY'
                        ELSE 'OTHER'
                    END"""
                )

                // 3. Rebuild communication_logs with FK CASCADE + index + orphan cleanup + enum normalization
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `communication_logs_new` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `relativeId` INTEGER NOT NULL,
                        `type` TEXT NOT NULL,
                        `timestamp` INTEGER NOT NULL,
                        `notes` TEXT NOT NULL,
                        FOREIGN KEY(`relativeId`) REFERENCES `relatives`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )"""
                )
                db.execSQL(
                    """INSERT INTO `communication_logs_new` (`id`, `relativeId`, `type`, `timestamp`, `notes`)
                    SELECT `id`, `relativeId`,
                        CASE
                            WHEN `type` LIKE '%واتساب%' OR LOWER(`type`) LIKE '%whatsapp%' THEN 'WHATSAPP'
                            WHEN `type` LIKE '%اتصال%' OR `type` LIKE '%مكالمة%' OR `type` LIKE '%واردة%' OR `type` LIKE '%صادرة%' OR LOWER(`type`) LIKE '%call%' THEN 'CALL'
                            WHEN `type` LIKE '%رسالة%' OR LOWER(`type`) LIKE '%message%' OR LOWER(`type`) LIKE '%sms%' THEN 'MESSAGE'
                            WHEN `type` LIKE '%زيارة%' OR LOWER(`type`) LIKE '%visit%' THEN 'VISIT'
                            WHEN `type` LIKE '%هدية%' OR LOWER(`type`) LIKE '%gift%' THEN 'GIFT'
                            WHEN TRIM(`type`) IN ('CALL', 'WHATSAPP', 'MESSAGE', 'VISIT', 'GIFT', 'OTHER') THEN TRIM(`type`)
                            ELSE 'OTHER'
                        END,
                        `timestamp`, `notes`
                    FROM `communication_logs`
                    WHERE `relativeId` IN (SELECT `id` FROM `relatives`)"""
                )
                db.execSQL("DROP TABLE `communication_logs`")
                db.execSQL("ALTER TABLE `communication_logs_new` RENAME TO `communication_logs`")
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_communication_logs_relativeId` ON `communication_logs` (`relativeId`)"
                )

                // 4. Rebuild family_memories with FK CASCADE + index + orphan cleanup
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS `family_memories_new` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `relativeId` INTEGER NOT NULL,
                        `relativeName` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `imagePath` TEXT,
                        `timestamp` INTEGER NOT NULL,
                        FOREIGN KEY(`relativeId`) REFERENCES `relatives`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )"""
                )
                db.execSQL(
                    """INSERT INTO `family_memories_new` (`id`, `relativeId`, `relativeName`, `title`, `description`, `imagePath`, `timestamp`)
                    SELECT `id`, `relativeId`, `relativeName`, `title`, `description`, `imagePath`, `timestamp`
                    FROM `family_memories`
                    WHERE `relativeId` IN (SELECT `id` FROM `relatives`)"""
                )
                db.execSQL("DROP TABLE `family_memories`")
                db.execSQL("ALTER TABLE `family_memories_new` RENAME TO `family_memories`")
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_family_memories_relativeId` ON `family_memories` (`relativeId`)"
                )

                // 5. Normalize quick_templates.category values to TemplateCategory enum names
                db.execSQL(
                    """UPDATE `quick_templates` SET `category` = CASE
                        WHEN `category` LIKE '%جمعة%' OR LOWER(`category`) LIKE '%friday%' THEN 'FRIDAY'
                        WHEN `category` LIKE '%سؤال%' OR `category` LIKE '%اطمئنان%' OR LOWER(`category`) LIKE '%check%' THEN 'CHECK_IN'
                        WHEN `category` LIKE '%عيد%' OR `category` LIKE '%مناسب%' OR `category` LIKE '%تهنئ%' OR LOWER(`category`) LIKE '%eid%' THEN 'EID_OCCASIONS'
                        WHEN `category` LIKE '%شفاء%' OR `category` LIKE '%دعاء%' OR `category` LIKE '%عيادة%' OR LOWER(`category`) LIKE '%recovery%' THEN 'DUA_RECOVERY'
                        WHEN `category` LIKE '%شكر%' OR `category` LIKE '%تقدير%' OR LOWER(`category`) LIKE '%gratitude%' THEN 'GRATITUDE'
                        WHEN TRIM(`category`) IN ('FRIDAY', 'CHECK_IN', 'EID_OCCASIONS', 'DUA_RECOVERY', 'GRATITUDE', 'OTHER') THEN TRIM(`category`)
                        ELSE 'OTHER'
                    END"""
                )
            }
        }

        private val MIGRATION_1_3 = object : Migration(1, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                MIGRATION_1_2.migrate(db)
                MIGRATION_2_3.migrate(db)
            }
        }

        private val MIGRATION_1_4 = object : Migration(1, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                MIGRATION_1_2.migrate(db)
                MIGRATION_2_3.migrate(db)
                MIGRATION_3_4.migrate(db)
            }
        }

        private val MIGRATION_2_4 = object : Migration(2, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                MIGRATION_2_3.migrate(db)
                MIGRATION_3_4.migrate(db)
            }
        }

        private val MIGRATION_1_5 = object : Migration(1, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                MIGRATION_1_4.migrate(db)
                MIGRATION_4_5.migrate(db)
            }
        }

        private val MIGRATION_2_5 = object : Migration(2, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                MIGRATION_2_4.migrate(db)
                MIGRATION_4_5.migrate(db)
            }
        }

        private val MIGRATION_3_5 = object : Migration(3, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                MIGRATION_3_4.migrate(db)
                MIGRATION_4_5.migrate(db)
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "silat_rahim_database"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_1_3,
                        MIGRATION_1_4,
                        MIGRATION_2_4,
                        MIGRATION_1_5,
                        MIGRATION_2_5,
                        MIGRATION_3_5
                    )
                    .fallbackToDestructiveMigrationOnDowngrade(dropAllTables = true)
                    .addCallback(AppDatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private fun seedDefaultTemplates(db: SupportSQLiteDatabase) {
            try {
                db.execSQL(
                    "INSERT INTO quick_templates (title, content, category) VALUES " +
                        "('تهنئة يوم الجمعة', 'السلام عليكم ورحمة الله وبركاته. طيب الله جمعتكم بكل خير، وجعلها الله مغفرة لذنوبكم وباباً للرزق والبركة. طاب يومكم.', 'FRIDAY'), " +
                        "('سؤال عن الحال', 'السلام عليكم يا غالي، أردت فقط الاطمئنان على صحتك وأحوالك. أسأل الله أن تكون دائماً في أتم الصحة والعافية. مشتاقون لرؤيتك قريبًا.', 'CHECK_IN'), " +
                        "('تهنئة بالعيد', 'كل عام وأنتم بخير وصحة وعافية! بمناسبة حلول العيد المبارك، أعاده الله علينا وعليكم باليمن والبركات، وتقبل الله منا ومنكم صالح الأعمال.', 'EID_OCCASIONS'), " +
                        "('دعاء بالشفاء', 'أسأل الله العظيم رب العرش العظيم أن يشفيك شفاءً لا يغادر سقماً، ويلبسك ثوب الصحة والعافية ويحفظك لنا من كل سوء.', 'DUA_RECOVERY'), " +
                        "('شكر وتقدير', 'أتقدم إليكم بخالص الشكر والتقدير والمحبة على طيب تواصلكم ولطفكم، دمتم لي سنداً وذخراً في هذه الحياة.', 'GRATITUDE')"
                )
            } catch (e: Exception) {
                SilaLogger.e("AppDatabase", "Failed to seed default templates", e)
            }
        }
    }

    private class AppDatabaseCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            seedDefaultTemplates(db)
        }
    }
}
