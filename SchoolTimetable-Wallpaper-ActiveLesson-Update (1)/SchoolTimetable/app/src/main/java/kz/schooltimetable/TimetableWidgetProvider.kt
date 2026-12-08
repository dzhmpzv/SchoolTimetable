package kz.schooltimetable

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

class TimetableWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { updateOne(context, manager, it) }
        scheduleNextRefresh(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH ||
            intent.action == Intent.ACTION_DATE_CHANGED ||
            intent.action == Intent.ACTION_TIME_CHANGED ||
            intent.action == Intent.ACTION_TIMEZONE_CHANGED) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, TimetableWidgetProvider::class.java)
            manager.getAppWidgetIds(component).forEach { updateOne(context, manager, it) }
            scheduleNextRefresh(context)
        }
    }

    companion object {
        private const val ACTION_REFRESH = "kz.schooltimetable.ACTION_REFRESH"
        private val rowIds = intArrayOf(
            R.id.lesson1, R.id.lesson2, R.id.lesson3, R.id.lesson4,
            R.id.lesson5, R.id.lesson6, R.id.lesson7
        )

        fun updateOne(context: Context, manager: AppWidgetManager, id: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_timetable)
            val date = LocalDate.now()
            val lines = Schedule.lines(date)
            val activeIndex = Schedule.currentLessonIndex(date)
            views.setTextViewText(R.id.day, Schedule.dateLabel(date))
            if (lines.isEmpty()) {
                views.setTextViewText(R.id.subtitle, "ВЫХОДНОЙ · ВРЕМЯ ОТДЫХАТЬ")
                views.setTextViewText(R.id.footer, "На сегодня уроков нет. Хорошего отдыха!")
            } else {
                views.setTextViewText(R.id.subtitle, "ПОЛНОЕ РАСПИСАНИЕ · ${lines.size} УРОКОВ")
                val footer = if (activeIndex != null) {
                    "СЕЙЧАС ИДЁТ УРОК ${activeIndex + 1} · ${Schedule.week[date.dayOfWeek.value]!![activeIndex].name}"
                } else {
                    "Расписание автоматически меняется каждый день"
                }
                views.setTextViewText(R.id.footer, footer)
            }
            rowIds.forEachIndexed { index, viewId ->
                val text = lines.getOrNull(index) ?: ""
                views.setTextViewText(viewId, text)
                views.setViewVisibility(viewId, if (text.isEmpty()) android.view.View.GONE else android.view.View.VISIBLE)
                if (index == activeIndex) {
                    views.setInt(viewId, "setBackgroundResource", R.drawable.lesson_active)
                    views.setTextColor(viewId, Color.rgb(117, 255, 177))
                } else {
                    views.setInt(viewId, "setBackgroundColor", Color.TRANSPARENT)
                    views.setTextColor(viewId, Color.rgb(241, 245, 252))
                }
            }
            manager.updateAppWidget(id, views)
        }

        private fun scheduleNextRefresh(context: Context) {
            val now = LocalDateTime.now()
            val candidates = mutableListOf<LocalDateTime>()
            for (offset in 0..7) {
                val date = now.toLocalDate().plusDays(offset.toLong())
                val lessons = Schedule.week[date.dayOfWeek.value] ?: continue
                lessons.forEach { lesson ->
                    val start = LocalDateTime.of(date, LocalTime.parse(lesson.start))
                    val end = LocalDateTime.of(date, LocalTime.parse(lesson.end))
                    if (start.isAfter(now)) candidates.add(start)
                    if (end.isAfter(now)) candidates.add(end)
                }
            }
            val next = candidates.minOrNull() ?: return
            val intent = Intent(context, TimetableWidgetProvider::class.java).apply {
                action = ACTION_REFRESH
            }
            val pending = PendingIntent.getBroadcast(
                context, 702, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            alarm.set(AlarmManager.RTC_WAKEUP, next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(), pending)
        }
    }
}
