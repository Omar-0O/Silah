package io.github.omar0o.silah.widget

import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import io.github.omar0o.silah.R
import io.github.omar0o.silah.core.datastore.UserPreferencesRepository
import io.github.omar0o.silah.core.util.DateUtils
import io.github.omar0o.silah.core.util.SilaLogger
import io.github.omar0o.silah.data.AppDatabase
import io.github.omar0o.silah.data.Relative
import io.github.omar0o.silah.data.model.RelationshipDegree
import io.github.omar0o.silah.data.model.RelativeStatus
import io.github.omar0o.silah.domain.usecase.CalculateRelativeStatusUseCase
import kotlinx.coroutines.runBlocking

class SilaWidgetService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory {
        return SilaWidgetFactory(applicationContext)
    }
}

class SilaWidgetFactory(private val context: Context) : RemoteViewsService.RemoteViewsFactory {

    private var relativesList: List<Relative> = emptyList()
    private var lang: String = "ar"
    private val calculateStatus = CalculateRelativeStatusUseCase()

    override fun onCreate() {
        loadData()
    }

    override fun onDataSetChanged() {
        loadData()
    }

    private fun loadData() {
        try {
            val prefs = runBlocking { UserPreferencesRepository.from(context).getInitialPreferences() }
            lang = prefs.selectedLanguage
            val db = AppDatabase.getDatabase(context)
            val rawList = runBlocking { db.relativeDao().getAllRelativesOnce() }

            // Prioritize PARENTS + urgency and cap to 3 scannable priority relatives (Design System v2.1)
            relativesList = rawList.sortedWith(
                compareBy<Relative> {
                    when (calculateStatus(it)) {
                        RelativeStatus.OVERDUE -> 0
                        RelativeStatus.DUE_SOON -> 1
                        RelativeStatus.WARM -> 2
                        RelativeStatus.GOOD -> 3
                    }
                }.thenBy {
                    if (it.relationshipDegree == RelationshipDegree.PARENTS) 0 else it.relationshipDegree.priority
                }.thenBy { relative ->
                    if (relative.lastContactDate == 0L) 0L
                    else relative.lastContactDate + (relative.contactIntervalDays * 86_400_000L)
                }.thenBy { it.name }
            ).take(MAX_WIDGET_ITEMS)
        } catch (e: Exception) {
            SilaLogger.e("SilaWidgetService", "Error loading widget data", e)
            relativesList = emptyList()
        }
    }

    override fun onDestroy() {
        relativesList = emptyList()
    }

    override fun getCount(): Int = relativesList.size

    override fun getViewAt(position: Int): RemoteViews {
        if (position < 0 || position >= relativesList.size) {
            return RemoteViews(context.packageName, R.layout.sila_widget_item)
        }

        val relative = relativesList[position]
        val views = RemoteViews(context.packageName, R.layout.sila_widget_item)
        val now = System.currentTimeMillis()
        val status = calculateStatus(relative, now)

        views.setTextViewText(R.id.widget_item_name, relative.name)
        views.setTextViewText(R.id.widget_item_degree, relative.relationshipDegree.displayLabel(lang))

        val dotRes = when (status) {
            RelativeStatus.GOOD -> R.drawable.widget_dot_good
            RelativeStatus.DUE_SOON -> R.drawable.widget_dot_due_soon
            RelativeStatus.OVERDUE -> R.drawable.widget_dot_overdue
            RelativeStatus.WARM -> R.drawable.widget_dot_warm
        }
        views.setImageViewResource(R.id.widget_status_dot, dotRes)

        val statusText = when (status) {
            RelativeStatus.WARM -> context.getString(R.string.widget_status_warm)
            RelativeStatus.OVERDUE -> {
                val dueMs = relative.lastContactDate + (relative.contactIntervalDays * 86_400_000L)
                val overdueDays = ((now - dueMs) / 86_400_000L).toInt()
                if (overdueDays <= 0) context.getString(R.string.widget_status_due_today)
                else context.getString(R.string.widget_status_overdue, overdueDays)
            }
            RelativeStatus.DUE_SOON -> context.getString(R.string.widget_status_due_soon)
            RelativeStatus.GOOD -> context.getString(
                R.string.widget_status_good,
                DateUtils.formatRelativeTimeExact(relative.lastContactDate, lang)
            )
        }
        views.setTextViewText(R.id.widget_item_status, statusText)

        // 1. Fill-in Intent for whole card click
        val viewDetailIntent = Intent().apply {
            action = SilaAppWidgetProvider.ACTION_WIDGET_VIEW_DETAIL
            putExtra(SilaAppWidgetProvider.EXTRA_RELATIVE_ID, relative.id)
        }
        views.setOnClickFillInIntent(R.id.widget_item_container, viewDetailIntent)

        // 2. Fill-in Intent for 1-tap Call button (ACTION_DIAL handled by provider)
        val callIntent = Intent().apply {
            action = SilaAppWidgetProvider.ACTION_WIDGET_CALL
            putExtra(SilaAppWidgetProvider.EXTRA_PHONE, relative.phone)
        }
        views.setOnClickFillInIntent(R.id.widget_item_call, callIntent)

        // 3. Fill-in Intent for WhatsApp button
        val chatIntent = Intent().apply {
            action = SilaAppWidgetProvider.ACTION_WIDGET_CHAT
            putExtra(SilaAppWidgetProvider.EXTRA_PHONE, relative.phone)
        }
        views.setOnClickFillInIntent(R.id.widget_item_chat, chatIntent)

        return views
    }

    override fun getLoadingView(): RemoteViews? = null
    override fun getViewTypeCount(): Int = 1
    override fun getItemId(position: Int): Long = relativesList.getOrNull(position)?.id?.toLong() ?: position.toLong()
    override fun hasStableIds(): Boolean = true

    companion object {
        private const val MAX_WIDGET_ITEMS = 3
    }
}
