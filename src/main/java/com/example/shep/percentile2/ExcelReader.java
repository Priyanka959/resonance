package com.example.shep.percentile2;
import org.apache.poi.ss.usermodel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads security data from an Excel file and maps each row to a
 * SecurityDataEntity.
 */
public class ExcelReader {

  private static final Logger log = LoggerFactory.getLogger(ExcelReader.class);

  /**
   * Load Excel rows from the first worksheet and convert them into security data.
   *
   * @param filePath Absolute path to the .xlsx file.
   * @return list of SecurityDataEntity objects built from the sheet rows.
   */
  public List<SecurityDataEntity> readExcel(String filePath) {

    if (filePath == null || filePath.isBlank()) {
      throw new RuntimeException("Excel file path must not be null or blank.");
    }

    List<SecurityDataEntity> dataList = new ArrayList<>();

    try (FileInputStream fis = new FileInputStream(filePath);
        Workbook workbook = WorkbookFactory.create(fis)) {

      Sheet sheet = workbook.getSheetAt(0);
      if (sheet == null) {
        throw new IllegalStateException("Excel workbook does not contain a sheet at index 0.");
      }

      int dateCol = 0;
      int macdWCol = 1;
      int macdStateCol = 2;
      int macdDCol = 3;
      int macdSCol = 4;

      Row headerRow = sheet.getRow(0);
      if (headerRow == null) {
        throw new IllegalStateException("Excel workbook header row is missing or empty.");
      }

      dateCol = findColumnIndex(headerRow, "date is a", "date is A");
      macdWCol = findColumnIndex(headerRow, "macdw is f", "macd w is f");
      macdStateCol = findColumnIndex(headerRow, "macddailystate is ad", "macdDailyState is AD",
          "macd daily state is ad");
      macdDCol = findColumnIndex(headerRow, "macd(h) is h", "macd (h) is h");
      macdSCol = findColumnIndex(headerRow, "macd totals as l");

      if (dateCol < 0 || macdWCol < 0 || macdStateCol < 0 || macdDCol < 0 || macdSCol < 0) {
        throw new IllegalStateException(
            "Excel header row is missing required columns. Expected headers containing: Date is A, macdw is f, macdDailyState is AD, macd(h) is h, macd totals as l.");
      }

      for (int i = 1; i <= sheet.getLastRowNum(); i++) {
        Row row = sheet.getRow(i);
        if (row == null) {
          // Skip this iteration if the row is missing or empty
          continue;
        }

        SecurityDataEntity data = new SecurityDataEntity();

        Cell dateCell = row.getCell(dateCol);
        LocalDate parsedDate = parseDateCell(dateCell);
        data.setDate(parsedDate);

        Cell stateCell = row.getCell(macdStateCol);
        if (stateCell != null) {
          data.setMacdDailyState(stateCell.getCellType() == CellType.STRING
              ? stateCell.getStringCellValue().trim()
              : stateCell.toString().trim());
        }

        data.setMacdW(parseNumericCell(row.getCell(macdWCol)));
        data.setMacdD(parseNumericCell(row.getCell(macdDCol)));
        data.setMacdS(parseNumericCell(row.getCell(macdSCol)));

        if (data.getDate() != null) {
          dataList.add(data);
        }
      }

      if (dataList.isEmpty()) {
        throw new IllegalStateException("No valid data rows found in Excel file: " + filePath);
      }

    } catch (FileNotFoundException e) {
      throw new RuntimeException("Excel file not found: " + filePath, e);
    } catch (IOException e) {
      throw new IllegalStateException("Failed reading Excel file: " + filePath, e);
    }

    return dataList;
  }

  /**
   * Parse the given Excel cell into a LocalDate.
   *
   * @param dateCell the cell containing a date value or date string
   * @return parsed LocalDate or null when the cell is empty or invalid
   */
  private LocalDate parseDateCell(Cell dateCell) {
    if (dateCell == null) {
      return null;
    }

    if (dateCell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(dateCell)) {
      return dateCell.getLocalDateTimeCellValue().toLocalDate();
    }

    if (dateCell.getCellType() == CellType.STRING) {
      String rawValue = dateCell.getStringCellValue().trim();
      if (!rawValue.isBlank()) {
        try {
          return LocalDate.parse(rawValue);
        } catch (DateTimeParseException e) {
          log.warn("Unparseable date '{}' in Excel file - skipping row.", rawValue);
        }
      }
    }

    return null;
  }

  /**
   * Parse the given Excel cell into a BigDecimal.
   *
   * @param numericCell the cell containing a numeric value
   * @return parsed BigDecimal or null when the cell is empty or not numeric
   */
  private BigDecimal parseNumericCell(Cell numericCell) {
    if (numericCell == null) {
      return null;
    }
    try {
      if (numericCell.getCellType() == CellType.NUMERIC) {
        return BigDecimal.valueOf(numericCell.getNumericCellValue());
      }
    } catch (IllegalStateException e) {
      log.warn("Could not read numeric cell due to unexpected cell type change; treating value as null.");
    }
    return null;
  }

  /**
   * Find the first column index whose header matches any of the provided
   * keywords.
   *
   * @param headerRow the header row containing column names
   * @param keywords  search tokens used to match the header text
   * @return the matching column index or -1 when no match is found
   */
  private int findColumnIndex(Row headerRow, String... keywords) {
    for (Cell cell : headerRow) {
      if (cell == null || cell.getCellType() != CellType.STRING) {
        continue;
      }
      String header = cell.getStringCellValue().toLowerCase();
      for (String token : keywords) {
        if (header.contains(token.toLowerCase())) {
          return cell.getColumnIndex();
        }
      }
    }
    return -1;
  }
}
