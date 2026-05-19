package hus.vuhso.booking_service.service;

import hus.vuhso.booking_service.dto.response.OrganizerAttendeeDTO;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@Service
public class ExcelExportService {

    public byte[] exportAttendees(List<OrganizerAttendeeDTO> attendees, String eventTitle) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Attendees");

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 12);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);

            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setBorderBottom(BorderStyle.THIN);
            dataStyle.setBorderTop(BorderStyle.THIN);
            dataStyle.setBorderLeft(BorderStyle.THIN);
            dataStyle.setBorderRight(BorderStyle.THIN);

            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("Event: " + (eventTitle != null ? eventTitle : "N/A"));
            Font titleFont = workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 14);
            CellStyle titleStyle = workbook.createCellStyle();
            titleStyle.setFont(titleFont);
            titleCell.setCellStyle(titleStyle);

            Row headerRow = sheet.createRow(2);
            String[] headers = {"Booking ID", "User ID", "Username", "Email", "Status", "Amount", "Ticket Info", "Created At"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowNum = 3;
            for (OrganizerAttendeeDTO a : attendees) {
                Row row = sheet.createRow(rowNum++);
                createDataCell(row, 0, a.getBookingId() != null ? a.getBookingId().toString() : "", dataStyle);
                createDataCell(row, 1, a.getUserId() != null ? a.getUserId().toString() : "", dataStyle);
                createDataCell(row, 2, a.getUserName() != null ? a.getUserName() : "", dataStyle);
                createDataCell(row, 3, a.getEmail() != null ? a.getEmail() : "", dataStyle);
                createDataCell(row, 4, a.getStatus() != null ? a.getStatus().name() : "", dataStyle);
                createDataCell(row, 5, a.getTotalAmount() != null ? a.getTotalAmount().toString() : "0", dataStyle);
                createDataCell(row, 6, a.getTicketInfo() != null ? a.getTicketInfo() : "", dataStyle);
                createDataCell(row, 7, a.getCreatedAt() != null ? a.getCreatedAt().toString() : "", dataStyle);
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            workbook.write(baos);
            return baos.toByteArray();
        }
    }

    private void createDataCell(Row row, int col, String value, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }
}
