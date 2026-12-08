package kz.schooltimetable

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 48, 28, 28)
            setBackgroundColor(Color.rgb(21, 25, 35))
        }
        root.addView(TextView(this).apply {
            text = "School Timetable"
            textSize = 26f
            setTextColor(Color.WHITE)
        })
        root.addView(TextView(this).apply {
            text = "Это приложение устанавливает виджет полного расписания.\n\nДобавление на главный экран:\n1. Удерживай пустое место на главном экране.\n2. Выбери «Виджеты».\n3. Найди School Timetable.\n4. Перетащи большой виджет на экран.\n\nВиджет сам показывает расписание текущего дня недели."
            textSize = 16f
            setTextColor(Color.LTGRAY)
            setPadding(0, 24, 0, 0)
        })
        setContentView(root)
    }
}
