package com.example.shep.percentile2;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/percentiles")
public class PercentileController {

  private static final Logger log = LoggerFactory.getLogger(PercentileController.class);

  private final PercentileService percentileService;

  /**
   * Create a controller that delegates percentile calculations to the service.
   *
   * @param percentileService service used to calculate percentile results
   */
  public PercentileController(PercentileService percentileService) {
    this.percentileService = percentileService;
  }

  /**
   * Handle POST /api/percentiles/percentile and calculate percentile results.
   *
   * @param request request payload containing optional Excel file path,
   *                date, and type
   * @return percentile response
   */
  @PostMapping("/percentile")
  public ResponseEntity<PercentileResponse> calculatePercentilesFromExcel(
      @RequestBody ExcelRequest request) {

    try {

      ExcelReader reader = new ExcelReader();

      String inputPath = request.getFilePath();

      // use default path if request path is empty
      if (inputPath == null || inputPath.isBlank()) {
        inputPath = ExcelPathConfig.DEFAULT_EXCEL_PATH;
      }

      // validate file path
      if (inputPath == null || inputPath.isBlank()) {

        log.error("No Excel file path provided");

        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "No Excel file path provided.");
      }

      log.info("Processing percentile request for file path={}", inputPath);

      // read excel data
      List<SecurityDataEntity> data = reader.readExcel(inputPath);

      // validate data
      if (data == null || data.isEmpty()) {

        log.error("No security data found in file: {}", inputPath);

        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "No security data found: " + inputPath);
      }

      

      String typeValue = request.getType();
      String normalizedType = normalizePercentileType(typeValue);

      // calculate percentile result
      PercentileResponse result = (normalizedType == null)
          ? percentileService.calculateAllPercentiles(
              data,
              request.getDate())
          : percentileService.calculatePercentilesByType(
              data,
              request.getDate(),
              normalizedType);

      log.info("Returning percentile response for type={}",
          normalizedType == null ? "ALL" : normalizedType);

      return ResponseEntity.ok(result);

    } catch (ResponseStatusException e) {

      // rethrow already handled HTTP exceptions
      throw e;

    } catch (Exception e) {

      log.error("Unhandled request error", e);

      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST,
          "Invalid request payload",
          e);
    }
  }

  /**
   * Handle malformed JSON request body.
   */
  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ErrorResponse> handleBadJson(
      HttpMessageNotReadableException e) {

    String message = "Malformed JSON request";

    if (e.getMostSpecificCause() != null) {
      message += ": " + e.getMostSpecificCause().getMessage();
    }

    return ResponseEntity
        .badRequest()
        .body(new ErrorResponse(400, message));
  }

  private String normalizePercentileType(String typeValue) {
    if (typeValue == null || typeValue.isBlank()) {
      return null;
    }
    if (typeValue.equalsIgnoreCase("positive") || typeValue.equalsIgnoreCase("pos")) {
      return "positive";
    }
    if (typeValue.equalsIgnoreCase("negative") || typeValue.equalsIgnoreCase("neg")) {
      return "negative";
    }
    throw new ResponseStatusException(
        HttpStatus.BAD_REQUEST,
        "Unsupported percentile type: " + typeValue);
  }
}