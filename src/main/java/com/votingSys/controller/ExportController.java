package com.votingSys.controller;

import com.votingSys.service.ExportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Controller
@RequestMapping("/admin/export")
public class ExportController {

    @Autowired
    private ExportService exportService;

    private static final DateTimeFormatter FILE_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    /**
     * Check if user is admin
     */
    private boolean isAdmin(HttpSession session) {
        Object userRoleObj = session.getAttribute("userRole");
        return userRoleObj != null && userRoleObj.toString().equals("ADMIN");
    }

    /**
     * Generate filename with timestamp
     */
    private String generateFilename(String reportType, String extension) {
        String timestamp = LocalDateTime.now().format(FILE_DATE_FORMATTER);
        return String.format("VotingSys_%s_Report_%s.%s", reportType, timestamp, extension);
    }

    // ==================== USER REPORTS ====================

    @GetMapping("/users/excel")
    public ResponseEntity<byte[]> exportUserReportExcel(HttpSession session) {
        if (!isAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        try {
            byte[] excelBytes = exportService.exportUserReportToExcel();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDispositionFormData("attachment", generateFilename("Users", "xlsx"));
            headers.setContentLength(excelBytes.length);

            return new ResponseEntity<>(excelBytes, headers, HttpStatus.OK);
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ==================== VOTING ANALYTICS REPORTS ====================

    @GetMapping("/analytics/excel")
    public ResponseEntity<byte[]> exportVotingAnalyticsExcel(HttpSession session) {
        if (!isAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        try {
            byte[] excelBytes = exportService.exportVotingAnalyticsToExcel();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDispositionFormData("attachment", generateFilename("Analytics", "xlsx"));
            headers.setContentLength(excelBytes.length);

            return new ResponseEntity<>(excelBytes, headers, HttpStatus.OK);
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ==================== FRAUD DETECTION REPORTS ====================

    @GetMapping("/fraud/excel")
    public ResponseEntity<byte[]> exportFraudDetectionExcel(HttpSession session) {
        if (!isAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        try {
            byte[] excelBytes = exportService.exportFraudDetectionToExcel();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDispositionFormData("attachment", generateFilename("FraudDetection", "xlsx"));
            headers.setContentLength(excelBytes.length);

            return new ResponseEntity<>(excelBytes, headers, HttpStatus.OK);
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ==================== COMBINED REPORTS ====================

    @GetMapping("/complete/excel")
    public ResponseEntity<byte[]> exportCompleteReportExcel(HttpSession session) {
        if (!isAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        try {
            // Return analytics report as complete report
            byte[] excelBytes = exportService.exportVotingAnalyticsToExcel();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDispositionFormData("attachment", generateFilename("Complete", "xlsx"));
            headers.setContentLength(excelBytes.length);

            return new ResponseEntity<>(excelBytes, headers, HttpStatus.OK);
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // ==================== CUSTOM DATE RANGE REPORTS ====================

    @GetMapping("/custom/excel")
    public ResponseEntity<byte[]> exportCustomReportExcel(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String reportType,
            HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        try {
            byte[] excelBytes;
            String filename;

            switch (reportType != null ? reportType : "analytics") {
                case "users":
                    excelBytes = exportService.exportUserReportToExcel();
                    filename = generateFilename("Users_Custom", "xlsx");
                    break;
                case "fraud":
                    excelBytes = exportService.exportFraudDetectionToExcel();
                    filename = generateFilename("Fraud_Custom", "xlsx");
                    break;
                default:
                    excelBytes = exportService.exportVotingAnalyticsToExcel();
                    filename = generateFilename("Analytics_Custom", "xlsx");
                    break;
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDispositionFormData("attachment", filename);
            headers.setContentLength(excelBytes.length);

            return new ResponseEntity<>(excelBytes, headers, HttpStatus.OK);
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
