package net.aros.ars.processing

import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.InputStream
import java.io.OutputStream

fun loadFile(input: InputStream): MutableList<SRow> {
    val list = mutableListOf<SRow>()
    XSSFWorkbook(input).use {
        val sheet = it.getSheetAt(0)
        for (i in 1..sheet.lastRowNum) {
            val row = sheet.getRow(i)
            list.add(
                SRow(
                    room = row.getCell(0).numericCellValue.toString(),
                    day = row.getCell(1).numericCellValue.toInt(),
                    lesson = row.getCell(2).numericCellValue.toInt(),
                    grade = row.getCell(3).stringCellValue,
                    teacher = row.getCell(4).stringCellValue,
                    subject = row.getCell(5).stringCellValue
                )
            )
        }
    }

    return list
}

fun saveFile(rows: List<SRow>, output: OutputStream) = XSSFWorkbook().use {
    val sheet = it.createSheet()
    var rowIndex = 0

    val zero = sheet.createRow(rowIndex++)
    zero.createCell(0).setCellValue("Кабинет")
    zero.createCell(1).setCellValue("День")
    zero.createCell(2).setCellValue("Урок")
    zero.createCell(3).setCellValue("Класс")
    zero.createCell(4).setCellValue("Учитель")
    zero.createCell(5).setCellValue("Предмет")

    for (row in rows) {
        write(row, sheet.createRow(rowIndex++))
    }

    it.write(output)
    output.flush()
}