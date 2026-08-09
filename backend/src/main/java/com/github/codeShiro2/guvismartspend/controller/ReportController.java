package com.github.codeShiro2.guvismartspend.controller;

import com.github.codeShiro2.guvismartspend.services.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {
    private final ReportService reportService;

    @GetMapping("/pdf")
    public ResponseEntity<byte[]> pdf(@RequestParam Long userId, @RequestParam String month) {
        byte[] data = reportService.generatePdf(userId, month);
        return file(data, "expense-report-" + month + ".pdf", MediaType.APPLICATION_PDF);
    }

    @GetMapping("/excel")
    public ResponseEntity<byte[]> excel(@RequestParam Long userId, @RequestParam String month) {
        byte[] data = reportService.generateExcel(userId, month);
        return file(data, "expense-report-" + month + ".xlsx",
                MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
    }

    private ResponseEntity<byte[]> file(byte[] data, String filename, MediaType type) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentDisposition(ContentDisposition.attachment().filename(filename).build());
        return ResponseEntity.ok().headers(headers).contentType(type).body(data);
    }
}
