package com.location.util;

import java.util.List;
import java.util.Map;

public interface ExcelDataProvider {

    /**
     * Returns value from specific cell by column name and row index.
     */
    String getValue(String columnName, int rowIndex);

    /**
     * Returns first available data row index.
     */
    int getFirstRowIndex();

    /**
     * Returns last available data row index (size - 1).
     */
    int getLastRowIndex();

    /**
     * Returns all data rows as a list of maps (columnName -> value).
     */
    List<Map<String, String>> getAllRows();

    List<Map<String, String>> findRowsMatching(String columnName, String regex);
}
