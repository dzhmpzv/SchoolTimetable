package kz.schooltimetable

import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class Lesson(val name: String, val start: String, val end: String)

object Schedule {
    val week = mapOf(
        1 to listOf(
            Lesson("Классный час", "08:00", "08:45"),
            Lesson("Алгебра", "08:50", "09:35"),
            Lesson("Казахский язык", "09:50", "10:35"),
            Lesson("Физическая культура", "10:50", "11:35"),
            Lesson("Основы бизнеса", "11:40", "12:25"),
            Lesson("Физика", "12:30", "13:15"),
            Lesson("Информатика", "13:20", "14:00")
        ),
        2 to listOf(
            Lesson("Химия", "08:00", "08:45"),
            Lesson("Иностранный язык", "08:50", "09:35"),
            Lesson("Информатика", "09:50", "10:35"),
            Lesson("Геометрия", "10:50", "11:35"),
            Lesson("Русская литература", "11:40", "12:25"),
            Lesson("Биология", "12:30", "13:15"),
            Lesson("Алгебра", "13:20", "14:00")
        ),
        3 to listOf(
            Lesson("Графика и проектирование", "08:00", "08:45"),
            Lesson("Казахский язык", "08:50", "09:35"),
            Lesson("География", "09:50", "10:35"),
            Lesson("Физика", "10:50", "11:35"),
            Lesson("Русский язык", "11:40", "12:25"),
            Lesson("Иностранный язык", "12:30", "13:15"),
            Lesson("Геометрия", "13:20", "14:00")
        ),
        4 to listOf(
            Lesson("Решение уравнений", "07:20", "07:55"),
            Lesson("Алгебра", "08:00", "08:45"),
            Lesson("История Казахстана", "08:50", "09:35"),
            Lesson("Физика", "09:50", "10:35"),
            Lesson("Иностранный язык", "10:50", "11:35"),
            Lesson("География", "11:40", "12:25"),
            Lesson("Биология", "12:30", "13:15")
        ),
        5 to listOf(
            Lesson("Алгебра", "08:00", "08:40"),
            Lesson("Русская литература", "08:45", "09:25"),
            Lesson("География", "09:40", "10:20"),
            Lesson("НВП", "10:30", "11:10"),
            Lesson("Казахский язык", "11:15", "11:55"),
            Lesson("Химия", "12:00", "12:40"),
            Lesson("Физическая культура", "12:45", "13:25")
        )
    )

    fun dateLabel(date: LocalDate = LocalDate.now()): String {
        val days = listOf("", "Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье")
        val month = date.format(DateTimeFormatter.ofPattern("d MMMM"))
        return "${days[date.dayOfWeek.value]} · $month"
    }

    fun lines(date: LocalDate = LocalDate.now()): List<String> {
        val lessons = week[date.dayOfWeek.value] ?: return emptyList()
        return lessons.mapIndexed { index, lesson ->
            "${index + 1}.  ${lesson.start}–${lesson.end}   ${lesson.name}"
        }
    }

    fun currentLessonIndex(date: LocalDate = LocalDate.now()): Int? {
        val now = java.time.LocalTime.now()
        val lessons = week[date.dayOfWeek.value] ?: return null
        return lessons.indexOfFirst { lesson ->
            val start = java.time.LocalTime.parse(lesson.start)
            val end = java.time.LocalTime.parse(lesson.end)
            !now.isBefore(start) && now.isBefore(end)
        }.takeIf { it >= 0 }
    }
}\n