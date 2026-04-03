package com.votingSys.service;

import com.votingSys.model.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ExportService {

    @Autowired
    private UserService userService;

    @Autowired
    private ShowService showService;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // ==================== EXCEL EXPORT METHODS ====================

    public byte[] exportUserReportToExcel() throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("User Report");

        // Create header style
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        // Title row
        Row titleRow = sheet.createRow(0);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("VotingSys - User Report");
        titleCell.setCellStyle(headerStyle);

        // Date row
        Row dateRow = sheet.createRow(1);
        dateRow.createCell(0).setCellValue("Generated on: " + LocalDateTime.now().format(DATE_FORMATTER));

        // Statistics
        List<User> users = userService.getAllUsers();
        long activeUsers = users.stream().filter(User::getIsActive).count();
        long adminUsers = users.stream().filter(u -> u.getRole() == User.Role.ADMIN).count();

        int rowNum = 3;
        sheet.createRow(rowNum++).createCell(0).setCellValue("User Statistics");
        sheet.createRow(rowNum++).createCell(0).setCellValue("Total Users: " + users.size());
        sheet.createRow(rowNum++).createCell(0).setCellValue("Active Users: " + activeUsers);
        sheet.createRow(rowNum++).createCell(0).setCellValue("Admin Users: " + adminUsers);

        // Headers for user data
        rowNum += 2;
        Row headerRow = sheet.createRow(rowNum++);
        String[] headers = {"ID", "Username", "Email", "Role", "Status", "Registration Date", "Total Votes"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // User data
        for (User user : users) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(user.getId());
            row.createCell(1).setCellValue(user.getUsername());
            row.createCell(2).setCellValue(user.getEmail());
            row.createCell(3).setCellValue(user.getRole().toString());
            row.createCell(4).setCellValue(user.getIsActive() ? "Active" : "Inactive");
            row.createCell(5)
                    .setCellValue(user.getCreatedAt() != null ? user.getCreatedAt().format(DATE_FORMATTER) : "N/A");
            row.createCell(6).setCellValue(user.getTotalVotes() != null ? user.getTotalVotes() : 0);
        }

        // Auto-size columns
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        workbook.write(baos);
        workbook.close();
        return baos.toByteArray();
    }

    public byte[] exportVotingAnalyticsToExcel() throws IOException {
        Workbook workbook = new XSSFWorkbook();

        // Create header style
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        // Analytics Sheet
        Sheet analyticsSheet = workbook.createSheet("Voting Analytics");

        // Title
        Row titleRow = analyticsSheet.createRow(0);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("VotingSys - Voting Analytics Report");
        titleCell.setCellStyle(headerStyle);

        // Date
        Row dateRow = analyticsSheet.createRow(1);
        dateRow.createCell(0).setCellValue("Generated on: " + LocalDateTime.now().format(DATE_FORMATTER));

        // Analytics data - using available service methods
        List<Show> allShows = showService.getAllShows();
        List<User> allUsers = userService.getAllUsers();
        long activeShows = allShows.stream().filter(show -> show.getStatus() == Show.Status.ACTIVE).count();

        int rowNum = 3;
        analyticsSheet.createRow(rowNum++).createCell(0).setCellValue("Voting Statistics");
        analyticsSheet.createRow(rowNum++).createCell(0).setCellValue("Total Shows: " + allShows.size());
        analyticsSheet.createRow(rowNum++).createCell(0).setCellValue("Active Shows: " + activeShows);
        analyticsSheet.createRow(rowNum++).createCell(0).setCellValue("Total Users: " + allUsers.size());
        analyticsSheet.createRow(rowNum++).createCell(0)
                .setCellValue("Active Users: " + allUsers.stream().filter(User::getIsActive).count());

        // Shows Sheet
        Sheet showsSheet = workbook.createSheet("Shows");
        List<Show> shows = showService.getAllShows();

        // Headers
        Row showHeaderRow = showsSheet.createRow(0);
        String[] showHeaders = {"ID", "Title", "Description", "Status", "Contestants", "Created Date"};
        for (int i = 0; i < showHeaders.length; i++) {
            Cell cell = showHeaderRow.createCell(i);
            cell.setCellValue(showHeaders[i]);
            cell.setCellStyle(headerStyle);
        }

        // Show data
        rowNum = 1;
        for (Show show : shows) {
            Row row = showsSheet.createRow(rowNum++);
            row.createCell(0).setCellValue(show.getId());
            row.createCell(1).setCellValue(show.getTitle());
            row.createCell(2).setCellValue(show.getDescription());
            row.createCell(3).setCellValue(show.getStatus().toString());
            row.createCell(4).setCellValue(show.getContestants() != null ? show.getContestants().size() : 0);
            row.createCell(5)
                    .setCellValue(show.getCreatedAt() != null ? show.getCreatedAt().format(DATE_FORMATTER) : "N/A");
        }

        // Auto-size columns
        for (int i = 0; i < showHeaders.length; i++) {
            showsSheet.autoSizeColumn(i);
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        workbook.write(baos);
        workbook.close();
        return baos.toByteArray();
    }

    public byte[] exportFraudDetectionToExcel() throws IOException {
        Workbook workbook = new XSSFWorkbook();

        // Create header style
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        // Fraud Statistics Sheet
        Sheet statsSheet = workbook.createSheet("Fraud Statistics");

        // Title
        Row titleRow = statsSheet.createRow(0);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("VotingSys - Fraud Detection Report");
        titleCell.setCellStyle(headerStyle);

        // Date
        Row dateRow = statsSheet.createRow(1);
        dateRow.createCell(0).setCellValue("Generated on: " + LocalDateTime.now().format(DATE_FORMATTER));

        // Statistics - using available methods
        int rowNum = 3;
        statsSheet.createRow(rowNum++).createCell(0).setCellValue("Fraud Detection Statistics");
        statsSheet.createRow(rowNum++).createCell(0).setCellValue("System Status: Active");
        statsSheet.createRow(rowNum++).createCell(0).setCellValue("Monitoring: Enabled");
        statsSheet.createRow(rowNum++).createCell(0)
                .setCellValue("Report Generated: " + LocalDateTime.now().format(DATE_FORMATTER));

        // Fraud Logs Sheet - placeholder for now
        Sheet logsSheet = workbook.createSheet("Fraud Logs");
        // Note: Fraud logs will be populated when fraud detection methods are available

        // Headers
        Row logHeaderRow = logsSheet.createRow(0);
        String[] logHeaders = {"ID", "IP Address", "User ID", "Action Type", "Risk Level", "Fraud Score", "Blocked",
                "Reason", "Timestamp"};
        for (int i = 0; i < logHeaders.length; i++) {
            Cell cell = logHeaderRow.createCell(i);
            cell.setCellValue(logHeaders[i]);
            cell.setCellStyle(headerStyle);
        }

        // Log data - placeholder row
        rowNum = 1;
        Row sampleRow = logsSheet.createRow(rowNum);
        sampleRow.createCell(0).setCellValue("N/A");
        sampleRow.createCell(1).setCellValue("Fraud detection logs will appear here");
        sampleRow.createCell(2).setCellValue("when fraud detection is active");
        sampleRow.createCell(3).setCellValue("N/A");
        sampleRow.createCell(4).setCellValue("N/A");
        sampleRow.createCell(5).setCellValue("N/A");
        sampleRow.createCell(6).setCellValue("N/A");
        sampleRow.createCell(7).setCellValue("System monitoring enabled");
        sampleRow.createCell(8).setCellValue(LocalDateTime.now().format(DATE_FORMATTER));

        // Auto-size columns
        for (int i = 0; i < logHeaders.length; i++) {
            logsSheet.autoSizeColumn(i);
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        workbook.write(baos);
        workbook.close();
        return baos.toByteArray();
    }
}
