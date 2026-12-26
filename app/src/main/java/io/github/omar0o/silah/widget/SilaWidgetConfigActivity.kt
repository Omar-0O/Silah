package io.github.omar0o.silah.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.Switch
import io.github.omar0o.silah.R
import io.github.omar0o.silah.core.datastore.UserPreferencesRepository
import io.github.omar0o.silah.core.datastore.WidgetConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Shown when the user adds the Silah widget to their home screen (DataStore-backed).
 */
class SilaWidgetConfigActivity : Activity() {

    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.sila_widget_config)
        setResult(RESULT_CANCELED)

        appWidgetId = intent.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val prefsRepo = UserPreferencesRepository.from(this)
        val spinner = findViewById<Spinner>(R.id.spinner_count)
        val countOptions = listOf("3", "5", "7", "10")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, countOptions)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        val rgSort = findViewById<RadioGroup>(R.id.rg_sort)
        val switchStatus = findViewById<Switch>(R.id.switch_show_status)

        CoroutineScope(Dispatchers.IO).launch {
            val savedConfig = prefsRepo.getWidgetConfig(appWidgetId)
            withContext(Dispatchers.Main) {
                spinner.setSelection(countOptions.indexOf(savedConfig.count.toString()).coerceAtLeast(0))
                when (savedConfig.sort) {
                    "due" -> rgSort.check(R.id.rb_sort_due)
                    "degree" -> rgSort.check(R.id.rb_sort_degree)
                    "name" -> rgSort.check(R.id.rb_sort_name)
                }
                switchStatus.isChecked = savedConfig.showStatus
            }
        }

        findViewById<Button>(R.id.btn_save_widget).setOnClickListener {
            val selectedCount = countOptions[spinner.selectedItemPosition].toInt()
            val selectedSort = when (rgSort.checkedRadioButtonId) {
                R.id.rb_sort_degree -> "degree"
                R.id.rb_sort_name -> "name"
                else -> "due"
            }
            val showStatus = switchStatus.isChecked

            CoroutineScope(Dispatchers.IO).launch {
                prefsRepo.saveWidgetConfig(
                    appWidgetId,
                    WidgetConfig(count = selectedCount, sort = selectedSort, showStatus = showStatus)
                )
                withContext(Dispatchers.Main) {
                    val appWidgetManager = AppWidgetManager.getInstance(this@SilaWidgetConfigActivity)
                    SilaAppWidgetProvider.updateAppWidget(this@SilaWidgetConfigActivity, appWidgetManager, appWidgetId)

                    val resultValue = Intent().apply {
                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                    }
                    setResult(RESULT_OK, resultValue)
                    finish()
                }
            }
        }
    }
}
