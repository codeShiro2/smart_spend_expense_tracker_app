package com.github.codeShiro2.guvismartspend.util;

import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.ByteArrayOutputStream;
import java.util.List;

public class PdfGenerator {

    private PdfGenerator() {
    }

    public static byte[] generateExpenseReport(List<String> expenses) {

        try {

            Document document = new Document();

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

            PdfWriter.getInstance(document, outputStream);

            document.open();

            document.add(new Paragraph("SmartSpend Expense Report"));
            document.add(new Paragraph(" "));

            for (String expense : expenses) {
                document.add(new Paragraph(expense));
            }

            document.close();

            return outputStream.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Unable to generate PDF report.");
        }
    }
}