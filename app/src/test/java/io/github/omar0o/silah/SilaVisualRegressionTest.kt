package io.github.omar0o.silah

import android.content.Context
import android.content.res.Configuration
import android.net.Uri
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.app.ActivityOptionsCompat
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import io.github.omar0o.silah.core.datastore.UserPreferences
import io.github.omar0o.silah.core.datastore.UserPreferencesRepository
import io.github.omar0o.silah.core.platform.ContextStringProvider
import io.github.omar0o.silah.core.platform.DailyReminderManager
import io.github.omar0o.silah.core.platform.DeviceContactReader
import io.github.omar0o.silah.core.platform.UserPhotoStorage
import io.github.omar0o.silah.core.platform.WidgetUpdater
import io.github.omar0o.silah.data.AppDatabase
import io.github.omar0o.silah.data.CommunicationLog
import io.github.omar0o.silah.data.FamilyMemory
import io.github.omar0o.silah.data.Relative
import io.github.omar0o.silah.data.RelativeRepository
import io.github.omar0o.silah.data.model.CommunicationType
import io.github.omar0o.silah.data.model.DeviceContact
import io.github.omar0o.silah.data.model.RelationshipDegree
import io.github.omar0o.silah.data.model.RelativeGender
import io.github.omar0o.silah.domain.usecase.BackupRestoreUseCase
import io.github.omar0o.silah.domain.usecase.CalculateRelativeStatusUseCase
import io.github.omar0o.silah.domain.usecase.ClassifyRelationshipUseCase
import io.github.omar0o.silah.domain.usecase.GenerateMessageUseCase
import io.github.omar0o.silah.domain.usecase.GetFilteredRelativesUseCase
import io.github.omar0o.silah.ui.dialogs.QuickMessageBottomSheet
import io.github.omar0o.silah.ui.screens.HomeTabScreen
import io.github.omar0o.silah.ui.screens.MemoriesTabScreen
import io.github.omar0o.silah.ui.screens.OnboardingScreen
import io.github.omar0o.silah.ui.screens.RelativeDetailScreen
import io.github.omar0o.silah.ui.screens.RelativesTabScreen
import io.github.omar0o.silah.ui.theme.SilaFontOption
import io.github.omar0o.silah.ui.theme.SilaTheme
import io.github.omar0o.silah.viewmodel.RelativeViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.util.Locale

/**
 * Roborazzi visual regression suite covering all 4 theme/locale combinations:
 * - Light RTL (`ar`)
 * - Dark RTL (`ar`)
 * - Light LTR (`en`)
 * - Dark LTR (`en`)
 * across 6 core surfaces: Home, Family, Memories & Templates, RelativeDetail, Onboarding, and ModalBottomSheet.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class SilaVisualRegressionTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val databasesToClose = mutableListOf<AppDatabase>()
    private var previousLocale: Locale? = null

    private val fakeActivityResultRegistryOwner = object : ActivityResultRegistryOwner {
        override val activityResultRegistry: ActivityResultRegistry = object : ActivityResultRegistry() {
            override fun <I, O> onLaunch(
                requestCode: Int,
                contract: ActivityResultContract<I, O>,
                input: I,
                options: ActivityOptionsCompat?
            ) {
                // No-op in visual regression tests
            }
        }
    }

    private data class VisualVariant(
        val tag: String,
        val lang: String,
        val isDark: Boolean
    )

    private val variants = listOf(
        VisualVariant("light_rtl_ar", "ar", false),
        VisualVariant("dark_rtl_ar", "ar", true),
        VisualVariant("light_ltr_en", "en", false),
        VisualVariant("dark_ltr_en", "en", true)
    )

    @After
    fun tearDown() {
        databasesToClose.forEach { runCatching { it.close() } }
        databasesToClose.clear()
        previousLocale?.let { saved ->
            Locale.setDefault(saved)
            val appCtx = ApplicationProvider.getApplicationContext<Context>()
            val config = Configuration(appCtx.resources.configuration).apply {
                setLocale(saved)
                setLayoutDirection(saved)
            }
            @Suppress("DEPRECATION")
            appCtx.resources.updateConfiguration(config, appCtx.resources.displayMetrics)
            previousLocale = null
        }
    }

    private fun applyGlobalLocale(lang: String) {
        if (previousLocale == null) previousLocale = Locale.getDefault()
        val locale = Locale.forLanguageTag(lang)
        Locale.setDefault(locale)
        val appCtx = ApplicationProvider.getApplicationContext<Context>()
        val config = Configuration(appCtx.resources.configuration).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
        @Suppress("DEPRECATION")
        appCtx.resources.updateConfiguration(config, appCtx.resources.displayMetrics)
    }

    private fun localizedContext(base: Context, lang: String): Context {
        val locale = Locale.forLanguageTag(lang)
        val config = Configuration(base.resources.configuration).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
        return base.createConfigurationContext(config)
    }

    private fun createSeededViewModel(lang: String, isDark: Boolean): Pair<RelativeViewModel, Relative> {
        val baseContext = ApplicationProvider.getApplicationContext<Context>()
        val locContext = localizedContext(baseContext, lang)
        val db = Room.inMemoryDatabaseBuilder(baseContext, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        databasesToClose += db

        val now = System.currentTimeMillis()
        val dayMs = 86_400_000L
        val memoryFixedTime = java.util.Calendar.getInstance().apply {
            timeInMillis = now - (2 * dayMs)
            set(java.util.Calendar.HOUR_OF_DAY, 14)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }.timeInMillis

        val mother = Relative(
            id = 1,
            name = if (lang == "en") "Mother" else "أمي",
            phone = "+201001112233",
            relationshipDegree = RelationshipDegree.PARENTS,
            lastContactDate = now - (10 * dayMs),
            contactIntervalDays = 3,
            notes = if (lang == "en") "Ask about her health appointment" else "اطمئن على موعد الفحص الطبي",
            gender = RelativeGender.FEMALE
        )
        val brother = Relative(
            id = 2,
            name = if (lang == "en") "Brother Ahmad" else "أخي أحمد",
            phone = "+201004445566",
            relationshipDegree = RelationshipDegree.SIBLINGS,
            lastContactDate = now - (4 * dayMs),
            contactIntervalDays = 7,
            gender = RelativeGender.MALE
        )
        val aunt = Relative(
            id = 3,
            name = if (lang == "en") "Aunt Mona" else "خالتي منى",
            phone = "+201007778899",
            relationshipDegree = RelationshipDegree.UNCLES_AUNTS,
            lastContactDate = now - dayMs,
            contactIntervalDays = 14,
            gender = RelativeGender.FEMALE
        )

        runBlocking {
            db.relativeDao().insertRelatives(listOf(mother, brother, aunt))
            db.communicationLogDao().insertLog(
                CommunicationLog(
                    relativeId = 3,
                    type = CommunicationType.CALL,
                    timestamp = now - dayMs,
                    notes = if (lang == "en") "Warm catch-up call" else "مكالمة مطمئنة ودافئة"
                )
            )
            db.communicationLogDao().insertLog(
                CommunicationLog(
                    relativeId = 2,
                    type = CommunicationType.WHATSAPP,
                    timestamp = now - (4 * dayMs),
                    notes = if (lang == "en") "Friday greetings" else "تهنئة يوم الجمعة"
                )
            )
            db.familyMemoryDao().insertMemory(
                FamilyMemory(
                    relativeId = 1,
                    relativeName = mother.name,
                    title = if (lang == "en") "Friday Family Lunch" else "غداء الجمعة العائلي",
                    description = if (lang == "en") "A blessed afternoon together" else "جلسة دافئة ومباركة مع العائلة",
                    timestamp = memoryFixedTime
                )
            )
        }

        val fakePrefsRepo = object : UserPreferencesRepository(baseContext) {
            private val state = MutableStateFlow(
                UserPreferences(
                    isDarkMode = isDark,
                    selectedLanguage = lang,
                    selectedFont = SilaFontOption.ALMARAI,
                    userName = if (lang == "en") "Omar" else "عمر",
                    onboardingDone = true
                )
            )
            override val userPreferencesFlow: Flow<UserPreferences> = state.asStateFlow()
            override suspend fun getInitialPreferences(): UserPreferences = state.value
            override suspend fun ensureFirstLaunchTimeRecorded(nowMillis: Long): Long = now - (30 * dayMs)
        }

        val repo = RelativeRepository(database = db)
        val vm = RelativeViewModel(
            repository = repo,
            userPreferencesRepository = fakePrefsRepo,
            getFilteredRelativesUseCase = GetFilteredRelativesUseCase(),
            calculateRelativeStatusUseCase = CalculateRelativeStatusUseCase(),
            backupRestoreUseCase = BackupRestoreUseCase(repo),
            classifyRelationshipUseCase = ClassifyRelationshipUseCase(),
            generateMessageUseCase = GenerateMessageUseCase(ContextStringProvider(locContext)),
            widgetUpdater = object : WidgetUpdater {
                override fun refreshWidgets() = Unit
            },
            reminderManager = object : DailyReminderManager {
                override fun scheduleReminderForRelative(relative: Relative) = Unit
                override fun cancelReminderForRelative(relativeId: Int) = Unit
                override fun setupDueNotificationsWorker() = Unit
                override fun scheduleDailyReminder() = Unit
                override fun cancelDailyReminder() = Unit
            },
            userPhotoStorage = object : UserPhotoStorage {
                override suspend fun saveUserPhoto(uri: Uri): Pair<String, Long>? = null
                override suspend fun deleteUserPhoto(currentPath: String?) = Unit
            },
            deviceContactReader = object : DeviceContactReader {
                override suspend fun readContacts(): List<DeviceContact> = emptyList()
            }
        )
        return vm to mother
    }

    @Composable
    private fun SilaScreenshotHost(
        isDark: Boolean,
        lang: String,
        content: @Composable () -> Unit
    ) {
        val baseContext = LocalContext.current
        val locale = remember(lang) { Locale.forLanguageTag(lang) }
        val configuration = LocalConfiguration.current
        val localizedConfig = remember(configuration, locale) {
            Configuration(configuration).apply {
                setLocale(locale)
                setLayoutDirection(locale)
            }
        }
        val locContext = remember(baseContext, localizedConfig) {
            baseContext.createConfigurationContext(localizedConfig)
        }
        val layoutDirection = if (lang == "en") LayoutDirection.Ltr else LayoutDirection.Rtl

        CompositionLocalProvider(
            LocalConfiguration provides localizedConfig,
            LocalContext provides locContext,
            LocalLayoutDirection provides layoutDirection,
            LocalActivityResultRegistryOwner provides fakeActivityResultRegistryOwner
        ) {
            SilaTheme(darkTheme = isDark, fontOption = SilaFontOption.ALMARAI) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    content()
                }
            }
        }
    }

    private fun captureSurface(
        surfaceName: String,
        variant: VisualVariant,
        captureLastRoot: Boolean = false,
        waitForRelatives: Boolean = true,
        content: @Composable (RelativeViewModel, Relative) -> Unit
    ) {
        applyGlobalLocale(variant.lang)
        val (vm, sampleRelative) = createSeededViewModel(variant.lang, variant.isDark)
        composeTestRule.setContent {
            SilaScreenshotHost(isDark = variant.isDark, lang = variant.lang) {
                content(vm, sampleRelative)
            }
        }
        // Wait for Room Flows (SharingStarted.WhileSubscribed) when the screen collects vm.relatives
        if (waitForRelatives) {
            composeTestRule.waitUntil(timeoutMillis = 5_000) {
                vm.relatives.value.size >= 3
            }
        }
        composeTestRule.waitForIdle()
        val targetNode = if (captureLastRoot) {
            composeTestRule.onAllNodes(isRoot()).onLast()
        } else {
            composeTestRule.onRoot()
        }
        targetNode.captureRoboImage(
            filePath = "src/test/screenshots/v3/${surfaceName}_${variant.tag}.png"
        )
    }

    @Test
    fun home_light_rtl_ar() = captureSurface("home", variants[0]) { vm, _ -> HomeTabScreen(vm) }
    @Test
    fun home_dark_rtl_ar() = captureSurface("home", variants[1]) { vm, _ -> HomeTabScreen(vm) }
    @Test
    fun home_light_ltr_en() = captureSurface("home", variants[2]) { vm, _ -> HomeTabScreen(vm) }
    @Test
    fun home_dark_ltr_en() = captureSurface("home", variants[3]) { vm, _ -> HomeTabScreen(vm) }

    @Test
    fun family_light_rtl_ar() = captureSurface("family", variants[0]) { vm, _ -> RelativesTabScreen(vm) }
    @Test
    fun family_dark_rtl_ar() = captureSurface("family", variants[1]) { vm, _ -> RelativesTabScreen(vm) }
    @Test
    fun family_light_ltr_en() = captureSurface("family", variants[2]) { vm, _ -> RelativesTabScreen(vm) }
    @Test
    fun family_dark_ltr_en() = captureSurface("family", variants[3]) { vm, _ -> RelativesTabScreen(vm) }

    @Test
    fun memories_light_rtl_ar() = captureSurface("memories", variants[0]) { vm, _ -> MemoriesTabScreen(vm) }
    @Test
    fun memories_dark_rtl_ar() = captureSurface("memories", variants[1]) { vm, _ -> MemoriesTabScreen(vm) }
    @Test
    fun memories_light_ltr_en() = captureSurface("memories", variants[2]) { vm, _ -> MemoriesTabScreen(vm) }
    @Test
    fun memories_dark_ltr_en() = captureSurface("memories", variants[3]) { vm, _ -> MemoriesTabScreen(vm) }

    @Test
    fun detail_light_rtl_ar() = captureSurface("detail", variants[0]) { vm, rel -> RelativeDetailScreen(rel, vm, onBack = {}) }
    @Test
    fun detail_dark_rtl_ar() = captureSurface("detail", variants[1]) { vm, rel -> RelativeDetailScreen(rel, vm, onBack = {}) }
    @Test
    fun detail_light_ltr_en() = captureSurface("detail", variants[2]) { vm, rel -> RelativeDetailScreen(rel, vm, onBack = {}) }
    @Test
    fun detail_dark_ltr_en() = captureSurface("detail", variants[3]) { vm, rel -> RelativeDetailScreen(rel, vm, onBack = {}) }

    @Test
    fun onboarding_light_rtl_ar() = captureSurface("onboarding", variants[0]) { vm, _ -> OnboardingScreen(vm, onFinished = {}) }
    @Test
    fun onboarding_dark_rtl_ar() = captureSurface("onboarding", variants[1]) { vm, _ -> OnboardingScreen(vm, onFinished = {}) }
    @Test
    fun onboarding_light_ltr_en() = captureSurface("onboarding", variants[2]) { vm, _ -> OnboardingScreen(vm, onFinished = {}) }
    @Test
    fun onboarding_dark_ltr_en() = captureSurface("onboarding", variants[3]) { vm, _ -> OnboardingScreen(vm, onFinished = {}) }

    @Test
    fun sheet_light_rtl_ar() = captureSurface("sheet", variants[0], captureLastRoot = true, waitForRelatives = false) { vm, rel ->
        QuickMessageBottomSheet(relative = rel, viewModel = vm, onDismiss = {})
    }
    @Test
    fun sheet_dark_rtl_ar() = captureSurface("sheet", variants[1], captureLastRoot = true, waitForRelatives = false) { vm, rel ->
        QuickMessageBottomSheet(relative = rel, viewModel = vm, onDismiss = {})
    }
    @Test
    fun sheet_light_ltr_en() = captureSurface("sheet", variants[2], captureLastRoot = true, waitForRelatives = false) { vm, rel ->
        QuickMessageBottomSheet(relative = rel, viewModel = vm, onDismiss = {})
    }
    @Test
    fun sheet_dark_ltr_en() = captureSurface("sheet", variants[3], captureLastRoot = true, waitForRelatives = false) { vm, rel ->
        QuickMessageBottomSheet(relative = rel, viewModel = vm, onDismiss = {})
    }
}
