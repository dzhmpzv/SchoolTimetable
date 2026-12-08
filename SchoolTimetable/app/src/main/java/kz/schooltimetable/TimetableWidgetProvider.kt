package kz.schooltimetable

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews

class TimetableWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { updateOne(context, manager, it) }
    }

    override fun onReceive(context: Context, intent: android.content.Intent) {
        super.onReceive(context, intent)
        if (intent.action == android.content.Intent.ACTION_DATE_CHANGED ||
            intent.action == android.content.Intent.ACTION_TIME_CHANGED ||
            intent.action == android.content.Intent.ACTION_TIMEZONE_CHANGED) {
            val manager = AppWidgetManager.getInstance(context)
            val component = android.content.ComponentName(context, TimetableWidgetProvider::class.java)
            manager.getAppWidgetIds(component).forEach { updateOne(context, manager, it) }
        }
    }

    companion object {
        private val rowIds = intArrayOf(
            R.id.lesson1, R.id.lesson2, R.id.lesson3, R.id.lesson4,
            R.id.lesson5, R.id.lesson6, R.id.lesson7
        )

        fun updateOne(context: Context, manager: AppWidgetManager, id: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_timetable)
            val date = java.time.LocalDate.now()
            val lines = Schedule.lines(date)
            views.setTextViewText(R.id.day, Schedule.dateLabel(date))
            if (lines.isEmpty()) {
                views.setTextViewText(R.id.subtitle, "ВЫХОДНОЙ")
                views.setTextViewText(R.id.footer, "На сегодня уроков нет. Хорошего отдыха!")
            } else {
                views.setTextViewText(R.id.subtitle, "ПОЛНОЕ РАСПИСАНИЕ · ${lines.size} УРОКОВ")
                views.setTextViewText(R.id.footer, "Расписание автоматически меняется каждый день")
            }
            rowIds.forEachIndexed { index, viewId ->
                val text = lines.getOrNull(index) ?: ""
                views.setTextViewText(viewId, text)
                views.setViewVisibility(viewId, if (text.isEmpty()) android.view.View.GONE else android.view.View.VISIBLE)
            }
            manager.updateAppWidget(id, views)
        }
    }
}
