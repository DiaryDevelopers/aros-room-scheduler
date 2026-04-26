package net.aros.ars.processing

import org.apache.poi.ss.usermodel.Row
import org.apache.poi.xssf.usermodel.XSSFColor

data class SRow(
    val room: String,
    val day: Int,
    val lesson: Int,
    val grade: String,
    val teacher: String,
    val invalidTeacher: Boolean = false,
    val subject: String
)


fun write(myRow: SRow, row: Row) {
    row.createCell(0).setCellValue(myRow.room.toDouble())
    row.createCell(1).setCellValue(myRow.day.toDouble())
    row.createCell(2).setCellValue(myRow.lesson.toDouble())
    row.createCell(3).setCellValue(myRow.grade)
    row.createCell(4).also { cell ->
        cell.setCellValue(myRow.teacher)
        if (myRow.invalidTeacher) cell.cellStyle.setFillForegroundColor(XSSFColor(byteArrayOf(255.toByte(), 0, 0)))
    }
    row.createCell(5).setCellValue(myRow.subject)
}