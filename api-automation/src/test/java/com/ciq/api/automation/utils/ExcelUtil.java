package com.ciq.api.automation.utils;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

public class ExcelUtil {

    public static List<Map<String, String>> readExcel(String resourcePath) {

        List<Map<String, String>> data = new ArrayList<>();

        try (InputStream is =
                     ExcelUtil.class
                             .getClassLoader()
                             
                             .getResourceAsStream(resourcePath)) {

            if (is == null) {
                throw new RuntimeException(
                        "Excel file not found in classpath: " + resourcePath);
            }

            Workbook wb = WorkbookFactory.create(is);
            Sheet sheet = wb.getSheetAt(0);
            Row headerRow = sheet.getRow(0);

            int lastColumn = headerRow.getLastCellNum();

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {

                Row row = sheet.getRow(i);
                if (row == null) continue;

                Map<String, String> rowData = new HashMap<>();

                for (int j = 0; j < lastColumn; j++) {

                    Cell headerCell = headerRow.getCell(j);
                    if (headerCell == null) continue;

                    String key = headerCell.getStringCellValue();
                    Cell cell = row.getCell(j);

                    rowData.put(key, getCellValueAsString(cell));
                }
                data.add(rowData);
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return data;
    }

    private static String getCellValueAsString(Cell cell) {

        if (cell == null) return null;

        switch (cell.getCellType()) {

            case STRING:
                return cell.getStringCellValue().trim();

            case NUMERIC:
                return String.valueOf(cell.getNumericCellValue());

            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());

            case BLANK:
                return null;

            default:
                return cell.toString();
        }
    }
}
