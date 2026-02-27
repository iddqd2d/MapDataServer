package com.location.util;

import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;

@Service
public class XLSProviderService {

    public ExcelDataProvider getXLSData(byte[] fileBytes, int sheetNumber, int headerRowNum)
            throws IOException {
        try (InputStream is = new ByteArrayInputStream(fileBytes);
             Workbook workbook = WorkbookFactory.create(is)) {
            return extractProvider(workbook, sheetNumber, headerRowNum);
        }
    }

    public ExcelDataProvider getXLSData(InputStream inputStream, int sheetNumber, int headerRowNum)
            throws IOException {
        Workbook workbook = WorkbookFactory.create(inputStream);
        return extractProvider(workbook, sheetNumber, headerRowNum);
    }

    public ExcelDataProvider extractProvider(Workbook workbook, int sheetNumber, int headerRowNum) {
        Sheet sheet = workbook.getSheetAt(sheetNumber);
        DataFormatter dataFormatter = new DataFormatter();

        Row headerRow = sheet.getRow(headerRowNum);
        Map<String, Integer> headerMap = new LinkedHashMap<>();
        for (Cell cell : headerRow) {
            String columnName = dataFormatter.formatCellValue(cell);
            headerMap.put(columnName, cell.getColumnIndex());
        }

        List<Row> dataRows = new ArrayList<>();
        for (int i = headerRowNum + 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row != null) dataRows.add(row);
        }

        return new ExcelDataProvider() {

            @Override
            public String getValue(String columnName, int rowIndex) {
                Integer colIndex = headerMap.get(columnName);
                if (colIndex == null || rowIndex < 0 || rowIndex >= dataRows.size()) return null;

                Row row = dataRows.get(headerRowNum + rowIndex);
                if (row == null) return null;

                Cell cell = row.getCell(colIndex);
                return cell != null ? dataFormatter.formatCellValue(cell) : null;
            }

            @Override
            public int getFirstRowIndex() {
                return headerRowNum + 1;
            }

            @Override
            public int getLastRowIndex() {
                return headerRowNum + 1 + dataRows.size() - 1;
            }

            @Override
            public List<Map<String, String>> getAllRows() {
                List<Map<String, String>> result = new ArrayList<>();
                for (Row row : dataRows) {
                    Map<String, String> rowMap = new LinkedHashMap<>();
                    for (Map.Entry<String, Integer> entry : headerMap.entrySet()) {
                        String colName = entry.getKey();
                        int colIndex = entry.getValue();
                        Cell cell = row.getCell(colIndex);
                        rowMap.put(colName, cell != null ? dataFormatter.formatCellValue(cell) : null);
                    }
                    result.add(rowMap);
                }
                return result;
            }

            @Override
            public List<Map<String, String>> findRowsMatching(String columnName, String regex) {
                Integer colIndex = headerMap.get(columnName);
                if (colIndex == null) return Collections.emptyList();

                List<Map<String, String>> matches = new ArrayList<>();
                for (Map<String, String> row : getAllRows()) {
                    String value = row.get(columnName);
                    if (value != null && value.matches(regex)) {
                        matches.add(row);
                    }
                }
                return matches;
            }
        };
    }
}
