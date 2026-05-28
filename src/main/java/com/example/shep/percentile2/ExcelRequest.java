package com.example.shep.percentile2;

import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Request payload for Excel-based percentile calculations.
 */
@Getter
@Setter
public class ExcelRequest {

  /**
   * Absolute path to the Excel file containing security data.
   * Example: C:/Users/priya/Downloads/shepdata.xlsx
   */
  private String filePath;

  /**
   * Optional date parameter. Currently passed through to the service.
   * This can be used for future filtering or calculation logic.
   */
  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
  private LocalDate date;

  /**
   * The percentile direction to calculate. Valid values are POSITIVE or NEGATIVE.
   * If omitted, both positive and negative values will be returned.
   */
  private String type;
}