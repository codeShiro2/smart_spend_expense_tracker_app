package com.github.codeShiro2.guvismartspend.services;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.github.codeShiro2.guvismartspend.entity.Expense;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {
    private final ExpenseService expenseService;

    public byte[] generatePdf(Long userId, String month) {
        List<Expense> expenses = expenseService.getForMonth(userId, month);
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, out);
            document.open();
            document.add(new Paragraph("SmartSpend Expense Report - " + month));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(4);
            table.addCell("Date");
            table.addCell("Category");
            table.addCell("Description");
            table.addCell("Amount");

            BigDecimal total = BigDecimal.ZERO;
            for (Expense e : expenses) {
                table.addCell(e.getExpenseDate().toString());
                table.addCell(e.getCategory().getName());
                table.addCell(e.getDescription() == null ? "" : e.getDescription());
                table.addCell(e.getAmount().toString());
                total = total.add(e.getAmount());
            }
            document.add(table);
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Total: " + total));
            document.close();
            return out.toByteArray();
        } catch (Exception ex) {
            throw new RuntimeException("Failed to generate PDF report", ex);
        }
    }

    public byte[] generateExcel(Long userId, String month) {
        List<Expense> expenses = expenseService.getForMonth(userId, month);
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Expenses " + month);
            Row header = sheet.createRow(0);
            String[] cols = {"Date", "Category", "Description", "Amount"};
            for (int i = 0; i < cols.length; i++) header.createCell(i).setCellValue(cols[i]);

            int rowIdx = 1;
            BigDecimal total = BigDecimal.ZERO;
            for (Expense e : expenses) {
                Row row = sheet.createRow(rowIdx++);
                row.createCell(0).setCellValue(e.getExpenseDate().toString());
                row.createCell(1).setCellValue(e.getCategory().getName());
                row.createCell(2).setCellValue(e.getDescription() == null ? "" : e.getDescription());
                row.createCell(3).setCellValue(e.getAmount().doubleValue());
                total = total.add(e.getAmount());
            }
            Row totalRow = sheet.createRow(rowIdx + 1);
            totalRow.createCell(2).setCellValue("Total");
            totalRow.createCell(3).setCellValue(total.doubleValue());

            for (int i = 0; i < cols.length; i++) sheet.autoSizeColumn(i);
            workbook.write(out);
            return out.toByteArray();
        } catch (Exception ex) {
            throw new RuntimeException("Failed to generate Excel report", ex);
        }
    }
}
