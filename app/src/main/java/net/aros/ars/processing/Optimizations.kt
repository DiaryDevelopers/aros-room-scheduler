package net.aros.ars.processing

fun compactSchedule(input: List<SRow>): List<SRow> {
    val teacherLessons = mutableMapOf<String, MutableList<SRow>>()
    val gradeLessons = mutableMapOf<String, MutableList<SRow>>()

    for (row in input) {
        teacherLessons.getOrPut(row.teacher) { mutableListOf() }.add(row)
        gradeLessons.getOrPut(row.grade) { mutableListOf() }.add(row)
    }

    val teacherCompact = mutableMapOf<String, MutableMap<Int, Int>>()
    val gradeCompact = mutableMapOf<String, MutableMap<Int, Int>>()

    for ((teacher, lessons) in teacherLessons) {
        val map = teacherCompact.getOrPut(teacher) { mutableMapOf() }
        lessons.groupBy { it.day }.forEach { (day, dayLessons) ->
            val sorted = dayLessons.sortedBy { it.lesson }
            sorted.forEachIndexed { index, row ->
                map[day * 1000 + row.lesson] = index + 1
            }
        }
    }

    for ((grade, lessons) in gradeLessons) {
        val map = gradeCompact.getOrPut(grade) { mutableMapOf() }
        lessons.groupBy { it.day }.forEach { (day, dayLessons) ->
            val sorted = dayLessons.sortedBy { it.lesson }
            sorted.forEachIndexed { index, row ->
                map[day * 1000 + row.lesson] = index + 1
            }
        }
    }

    val result = mutableListOf<SRow>()

    for (row in input) {
        val key = row.day * 1000 + row.lesson

        val newLessonByTeacher = teacherCompact[row.teacher]?.get(key) ?: row.lesson
        val newLessonByGrade = gradeCompact[row.grade]?.get(key) ?: row.lesson

        val newLesson = minOf(newLessonByTeacher, newLessonByGrade)

        result.add(
            SRow(
                room = row.room,
                day = row.day,
                lesson = newLesson,
                grade = row.grade,
                teacher = row.teacher,
                subject = row.subject
            )
        )
    }

    return result.sortedWith(compareBy({ it.day }, { it.room }, { it.lesson }))
}

fun detectAndMarkTeacherConflicts(rows: List<SRow>): List<SRow> {
    val grouped = rows.groupBy { Triple(it.day, it.lesson, it.teacher) }

    val result = mutableListOf<SRow>()

    for ((_, conflictGroup) in grouped) {
        if (conflictGroup.size == 1) {
            result.add(conflictGroup[0])
        } else {
            result.add(conflictGroup[0])
            for (i in 1 until conflictGroup.size) {
                val original = conflictGroup[i]
                result.add(original.copy(teacher = "Требуется замена", invalidTeacher = true))
            }
        }
    }

    return result.sortedWith(compareBy({ it.day }, { it.room }, { it.lesson }))
}