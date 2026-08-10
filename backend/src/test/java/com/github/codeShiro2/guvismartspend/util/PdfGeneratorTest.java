package com.github.codeShiro2.guvismartspend.util;

import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.parser.PdfTextExtractor;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PdfGeneratorTest {
    @Test
    void generateExpenseReport_shouldGenerateValidPdf() throws IOException {
        List<String> expenses = List.of(
                "Food - 250.00",
                "Transport - 100.00",
                "Entertainment - 500.00"
        );

        byte[] result =
                PdfGenerator.generateExpenseReport(expenses);

        assertNotNull(result);
        assertTrue(result.length > 0);

        PdfReader reader = new PdfReader(result);

        assertTrue(reader.getNumberOfPages() >= 1);

        reader.close();
    }

    @Test
    void generateExpenseReport_shouldContainReportTitle() throws IOException {
        byte[] result =
                PdfGenerator.generateExpenseReport(List.of());

        PdfReader reader = new PdfReader(result);

        String text = PdfTextExtractor.getTextFromPage(
                reader,
                1
        );

        assertTrue(
                text.contains("SmartSpend Expense Report")
        );

        reader.close();
    }

    @Test
    void generateExpenseReport_shouldContainExpenseDetails()
            throws IOException {

        List<String> expenses = List.of(
                "Food - 250.00",
                "Transport - 100.00",
                "Entertainment - 500.00"
        );

        byte[] result =
                PdfGenerator.generateExpenseReport(expenses);

        PdfReader reader = new PdfReader(result);

        String text = PdfTextExtractor.getTextFromPage(
                reader,
                1
        );

        for (String expense : expenses) {
            assertTrue(
                    text.contains(expense),
                    "PDF should contain: " + expense
            );
        }

        reader.close();
    }

    @Test
    void generateExpenseReport_shouldHandleEmptyExpenseList()
            throws IOException {

        byte[] result =
                PdfGenerator.generateExpenseReport(List.of());

        assertNotNull(result);
        assertTrue(result.length > 0);

        PdfReader reader = new PdfReader(result);

        assertEquals(1, reader.getNumberOfPages());

        String text = PdfTextExtractor.getTextFromPage(
                reader,
                1
        );

        assertTrue(
                text.contains("SmartSpend Expense Report")
        );

        reader.close();
    }
}
