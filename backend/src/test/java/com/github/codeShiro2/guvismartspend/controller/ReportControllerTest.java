package com.github.codeShiro2.guvismartspend.controller;

import com.github.codeShiro2.guvismartspend.controller.ReportController;
import com.github.codeShiro2.guvismartspend.services.ReportService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ReportController.class)
class ReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReportService reportService;


    // =========================
    // PDF
    // =========================

    @Test
    void pdf_shouldReturnPdfFile() throws Exception {

        byte[] pdfData = "fake-pdf-content".getBytes();

        when(reportService.generatePdf(1L, "2026-08"))
                .thenReturn(pdfData);

        mockMvc.perform(get("/api/reports/pdf")
                        .param("userId", "1")
                        .param("month", "2026-08"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string(
                        "Content-Disposition",
                        "attachment; filename=\"expense-report-2026-08.pdf\""
                ))
                .andExpect(content().bytes(pdfData));

        verify(reportService)
                .generatePdf(1L, "2026-08");
    }


    @Test
    void pdf_shouldRejectMissingUserId() throws Exception {

        mockMvc.perform(get("/api/reports/pdf")
                        .param("month", "2026-08"))
                .andExpect(status().isBadRequest());

        verify(reportService, never())
                .generatePdf(anyLong(), anyString());
    }


    @Test
    void pdf_shouldRejectMissingMonth() throws Exception {

        mockMvc.perform(get("/api/reports/pdf")
                        .param("userId", "1"))
                .andExpect(status().isBadRequest());

        verify(reportService, never())
                .generatePdf(anyLong(), anyString());
    }


    @Test
    void pdf_shouldRejectInvalidUserId() throws Exception {

        mockMvc.perform(get("/api/reports/pdf")
                        .param("userId", "abc")
                        .param("month", "2026-08"))
                .andExpect(status().isBadRequest());

        verify(reportService, never())
                .generatePdf(anyLong(), anyString());
    }


    // =========================
    // EXCEL
    // =========================

    @Test
    void excel_shouldReturnExcelFile() throws Exception {

        byte[] excelData = "fake-excel-content".getBytes();

        when(reportService.generateExcel(1L, "2026-08"))
                .thenReturn(excelData);

        mockMvc.perform(get("/api/reports/excel")
                        .param("userId", "1")
                        .param("month", "2026-08"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                ))
                .andExpect(header().string(
                        "Content-Disposition",
                        "attachment; filename=\"expense-report-2026-08.xlsx\""
                ))
                .andExpect(content().bytes(excelData));

        verify(reportService)
                .generateExcel(1L, "2026-08");
    }


    @Test
    void excel_shouldRejectMissingUserId() throws Exception {

        mockMvc.perform(get("/api/reports/excel")
                        .param("month", "2026-08"))
                .andExpect(status().isBadRequest());

        verify(reportService, never())
                .generateExcel(anyLong(), anyString());
    }


    @Test
    void excel_shouldRejectMissingMonth() throws Exception {

        mockMvc.perform(get("/api/reports/excel")
                        .param("userId", "1"))
                .andExpect(status().isBadRequest());

        verify(reportService, never())
                .generateExcel(anyLong(), anyString());
    }


    @Test
    void excel_shouldRejectInvalidUserId() throws Exception {

        mockMvc.perform(get("/api/reports/excel")
                        .param("userId", "abc")
                        .param("month", "2026-08"))
                .andExpect(status().isBadRequest());

        verify(reportService, never())
                .generateExcel(anyLong(), anyString());
    }


    // =========================
    // DIFFERENT MONTH VALUES
    // =========================

    @Test
    void pdf_shouldUseMonthInFilename() throws Exception {

        byte[] pdfData = new byte[]{1, 2, 3};

        when(reportService.generatePdf(5L, "2025-12"))
                .thenReturn(pdfData);

        mockMvc.perform(get("/api/reports/pdf")
                        .param("userId", "5")
                        .param("month", "2025-12"))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        "Content-Disposition",
                        "attachment; filename=\"expense-report-2025-12.pdf\""
                ))
                .andExpect(content().bytes(pdfData));

        verify(reportService)
                .generatePdf(5L, "2025-12");
    }


    @Test
    void excel_shouldUseMonthInFilename() throws Exception {

        byte[] excelData = new byte[]{4, 5, 6};

        when(reportService.generateExcel(5L, "2025-12"))
                .thenReturn(excelData);

        mockMvc.perform(get("/api/reports/excel")
                        .param("userId", "5")
                        .param("month", "2025-12"))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        "Content-Disposition",
                        "attachment; filename=\"expense-report-2025-12.xlsx\""
                ))
                .andExpect(content().bytes(excelData));

        verify(reportService)
                .generateExcel(5L, "2025-12");
    }
}