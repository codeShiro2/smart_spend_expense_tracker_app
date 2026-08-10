package com.github.codeShiro2.guvismartspend.util;

import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ExcelGeneratorTest {
    @Test
    void generateExpenseReport_shouldGenerateValidExcelFile() throws IOException {
        List<String> expenses = List.of(
                "Food - 250.00",
                "Transport - 100.00",
                "Entertainment - 500.00"
        );

        byte[] result =
                ExcelGenerator.generateExpenseReport(expenses);

        assertNotNull(result);
        assertTrue(result.length > 0);

        try (XSSFWorkbook workbook =
                     new XSSFWorkbook(new ByteArrayInputStream(result))) {

            assertEquals(1, workbook.getNumberOfSheets());

            XSSFSheet sheet = workbook.getSheet("Expenses");

            assertNotNull(sheet);

            assertEquals(
                    "Expense Details",
                    sheet.getRow(0).getCell(0).getStringCellValue()
            );

            assertEquals(
                    "Food - 250.00",
                    sheet.getRow(1).getCell(0).getStringCellValue()
            );

            assertEquals(
                    "Transport - 100.00",
                    sheet.getRow(2).getCell(0).getStringCellValue()
            );

            assertEquals(
                    "Entertainment - 500.00",
                    sheet.getRow(3).getCell(0).getStringCellValue()
            );
        }
    }

    @Test
    void generateExpenseReport_shouldCreateCorrectNumberOfRows() throws IOException {
        List<String> expenses = List.of(
                "Expense 1",
                "Expense 2",
                "Expense 3",
                "Expense 4"
        );

        byte[] result =
                ExcelGenerator.generateExpenseReport(expenses);

        try (XSSFWorkbook workbook =
                     new XSSFWorkbook(new ByteArrayInputStream(result))) {

            XSSFSheet sheet = workbook.getSheet("Expenses");

            assertEquals(5, sheet.getPhysicalNumberOfRows());
        }
    }

    @Test
    void generateExpenseReport_shouldHandleEmptyExpenseList() throws IOException {
        byte[] result =
                ExcelGenerator.generateExpenseReport(List.of());

        assertNotNull(result);
        assertTrue(result.length > 0);

        try (XSSFWorkbook workbook =
                     new XSSFWorkbook(new ByteArrayInputStream(result))) {

            XSSFSheet sheet = workbook.getSheet("Expenses");

            assertNotNull(sheet);

            assertEquals(
                    "Expense Details",
                    sheet.getRow(0).getCell(0).getStringCellValue()
            );

            assertEquals(1, sheet.getPhysicalNumberOfRows());
        }
    }

    @Test
    void generateExpenseReport_shouldPreserveExpenseDetails() throws IOException {
        List<String> expenses = List.of(
                "Groceries: 1250",
                "Electricity: 800"
        );

        byte[] result =
                ExcelGenerator.generateExpenseReport(expenses);

        try (XSSFWorkbook workbook =
                     new XSSFWorkbook(new ByteArrayInputStream(result))) {

            XSSFSheet sheet = workbook.getSheet("Expenses");

            for (int i = 0; i < expenses.size(); i++) {
                assertEquals(
                        expenses.get(i),
                        sheet.getRow(i + 1)
                                .getCell(0)
                                .getStringCellValue()
                );
            }
        }
    }
}
