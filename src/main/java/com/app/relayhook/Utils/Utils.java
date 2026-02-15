package com.app.relayhook.Utils;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

public final class Utils {

    private Utils() {}

    public static Long getCurrentUserId() {
        ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            throw new IllegalStateException("No request context available");
        }
        HttpServletRequest request = attrs.getRequest();
        Object userId = request.getAttribute("userId");
        if (userId == null) {
            throw new IllegalStateException("userId not set in request");
        }
        return (Long) userId;
    }

    // ----------------------- CSV/Excel to JSON -----------------------
    public static List<Map<String, Object>> fileToJson(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is empty or null");
        }

        String filename = file.getOriginalFilename().toLowerCase();
        try (InputStream inputStream = file.getInputStream()) {
            if (filename.endsWith(".csv")) {
                return parseCsv(inputStream);
            } else if (filename.endsWith(".xls") || filename.endsWith(".xlsx")) {
                return parseExcel(inputStream);
            } else {
                throw new IllegalArgumentException("Unsupported file format: " + filename);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to convert file to JSON: " + e.getMessage(), e);
        }
    }

    // ----------------------- Robust CSV parser -----------------------
    private static List<Map<String, Object>> parseCsv(InputStream inputStream) throws Exception {
        List<Map<String, Object>> result = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            String headerLine = reader.readLine();
            if (headerLine == null) return result;

            List<String> headers = parseCsvLine(headerLine);

            String line;
            while ((line = reader.readLine()) != null) {
                List<String> values = parseCsvLine(line);
                Map<String, Object> obj = new HashMap<>();
                for (int i = 0; i < headers.size() && i < values.size(); i++) {
                    obj.put(headers.get(i), values.get(i));
                }
                result.add(obj);
            }
        }
        return result;
    }

    /**
     * Parse a CSV line into fields, respecting quotes and commas inside quotes.
     */
    private static List<String> parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        if (line == null || line.isEmpty()) return result;

        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (c == '"') {
                // handle double quotes inside quoted field
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    sb.append('"');
                    i++; // skip next quote
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                result.add(sb.toString());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        result.add(sb.toString());
        return result;
    }

    // ----------------------- Excel parser -----------------------
    private static List<Map<String, Object>> parseExcel(InputStream inputStream) throws Exception {
        List<Map<String, Object>> result = new ArrayList<>();
        Workbook workbook = WorkbookFactory.create(inputStream); // XLS/XLSX
        Sheet sheet = workbook.getSheetAt(0);
        List<String> headers = new ArrayList<>();
        Iterator<Row> rowIterator = sheet.iterator();

        if (rowIterator.hasNext()) {
            Row headerRow = rowIterator.next();
            for (Cell cell : headerRow) {
                headers.add(cell.getStringCellValue());
            }
        }

        while (rowIterator.hasNext()) {
            Row row = rowIterator.next();
            Map<String, Object> obj = new HashMap<>();
            for (int i = 0; i < headers.size(); i++) {
                Cell cell = row.getCell(i);
                obj.put(headers.get(i), getCellValue(cell));
            }
            result.add(obj);
        }

        workbook.close();
        return result;
    }

    private static Object getCellValue(Cell cell) {
        if (cell == null) return null;
        switch (cell.getCellType()) {
            case STRING -> { return cell.getStringCellValue(); }
            case BOOLEAN -> { return cell.getBooleanCellValue(); }
            case NUMERIC -> { 
                return DateUtil.isCellDateFormatted(cell) ? cell.getDateCellValue() : cell.getNumericCellValue();
            }
            case FORMULA -> { return cell.getCellFormula(); }
            case BLANK -> { return null; }
            default -> { return cell.toString(); }
        }
    }
}
