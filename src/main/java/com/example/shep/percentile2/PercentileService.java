package com.example.shep.percentile2;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.function.Function;

@Service
public class PercentileService {

        private static final Logger log = LoggerFactory.getLogger(PercentileService.class);
        private static final int OUTPUT_SCALE = 6;

        /**
         * Calculate both negative and positive percentile results from the supplied
         * data.
         *
         * @param data           the security data rows used for percentile calculations
         * @param concludingDate optional date used for future filtering logic
         * @return a response containing both negative and positive percentile lists
         */
        public PercentileResponse calculateAllPercentiles(List<SecurityDataEntity> data,
                        LocalDate concludingDate) {
                if (data == null || data.isEmpty()) {
                        throw new RuntimeException("Security data must not be empty.");
                }
                log.info("Calculating all percentiles for {} rows with concludingDate={}", data.size(), concludingDate);

                PercentileResponse response = new PercentileResponse();
                response.setNegative(calculatePercentiles(data, concludingDate, "negative"));
                response.setPositive(calculatePercentiles(data, concludingDate, "positive"));
                return response;
        }

        /**
         * Calculate percentile results for a specific direction.
         *
         * @param data           the security data rows used for percentile calculations
         * @param concludingDate optional date used for future filtering logic
         * @param percentileType requested percentile direction (positive or negative)
         * @return a response containing only the selected percentile result list
         */
        public PercentileResponse calculatePercentilesByType(List<SecurityDataEntity> data,
                        LocalDate concludingDate, String percentileType) {
                if (data == null || data.isEmpty()) {
                        throw new RuntimeException("Security data must not be empty.");
                }
                String normalizedType = normalizePercentileType(percentileType);
                if (normalizedType == null) {
                        log.info("Percentile type is null; calculating both positive and negative percentiles.");
                        return calculateAllPercentiles(data, concludingDate);
                }
                log.info("Calculating {} percentiles for {} rows with concludingDate={}", normalizedType,
                                data.size(), concludingDate);

                PercentileResponse response = new PercentileResponse();
                if ("negative".equals(normalizedType)) {
                        response.setNegative(calculatePercentiles(data, concludingDate, normalizedType));
                } else {
                        response.setPositive(calculatePercentiles(data, concludingDate, normalizedType));
                }
                return response;
        }

        private String normalizePercentileType(String percentileType) {
                if (percentileType == null || percentileType.isBlank()) {
                        return null;
                }
                if (percentileType.equalsIgnoreCase("positive") || percentileType.equalsIgnoreCase("pos")) {
                        return "positive";
                }
                if (percentileType.equalsIgnoreCase("negative") || percentileType.equalsIgnoreCase("neg")) {
                        return "negative";
                }
                throw new RuntimeException("Unsupported percentile type: " + percentileType);
        }

        /**
         * Calculate percentile values for the selected type and all configured periods.
         *
         * @param data           the security data rows used for percentile calculations
         * @param concludingDate optional date used for future filtering logic
         * @param percentileType requested percentile direction (positive or negative)
         * @return a list of percentile DTOs covering 0.00 through 1.00
         */
        public List<PercentileDto> calculatePercentiles(List<SecurityDataEntity> data,
                        LocalDate concludingDate, String percentileType) {
                String normalizedType = normalizePercentileType(percentileType);
                List<PercentileDto> percentileDtos = new ArrayList<>();

                LocalDate latestDate = findLatestDate(data);

                for (int i = 0; i <= 100; i++) {

                        BigDecimal percentile = BigDecimal.valueOf(i).divide(BigDecimal.valueOf(100), 6,
                                        RoundingMode.HALF_UP);

                        PercentileDto newPercentile = new PercentileDto();
                        newPercentile.setPercentileRank(percentile);

                        newPercentile.setMacdW10y(safeCalculate(data, percentile, "10y", SecurityDataEntity::getMacdW,
                                        normalizedType, latestDate));
                        newPercentile.setMacdW5y(safeCalculate(data, percentile, "5y", SecurityDataEntity::getMacdW,
                                        normalizedType, latestDate));
                        newPercentile.setMacdW3y(safeCalculate(data, percentile, "3y", SecurityDataEntity::getMacdW,
                                        normalizedType, latestDate));
                        newPercentile.setMacdW1y(safeCalculate(data, percentile, "1y", SecurityDataEntity::getMacdW,
                                        normalizedType, latestDate));
                        newPercentile.setMacdW252d(safeCalculate(data, percentile, "252d", SecurityDataEntity::getMacdW,
                                        normalizedType, latestDate));
                        newPercentile.setMacdW126d(safeCalculate(data, percentile, "126d", SecurityDataEntity::getMacdW,
                                        normalizedType, latestDate));
                        newPercentile.setMacdW60d(safeCalculate(data, percentile, "60d", SecurityDataEntity::getMacdW,
                                        normalizedType, latestDate));

                        newPercentile.setMacdD10y(safeCalculate(data, percentile, "10y", SecurityDataEntity::getMacdD,
                                        normalizedType, latestDate));
                        newPercentile.setMacdD5y(safeCalculate(data, percentile, "5y", SecurityDataEntity::getMacdD,
                                        normalizedType, latestDate));
                        newPercentile.setMacdD3y(safeCalculate(data, percentile, "3y", SecurityDataEntity::getMacdD,
                                        normalizedType, latestDate));
                        newPercentile.setMacdD1y(safeCalculate(data, percentile, "1y", SecurityDataEntity::getMacdD,
                                        normalizedType, latestDate));
                        newPercentile.setMacdD252d(safeCalculate(data, percentile, "252d", SecurityDataEntity::getMacdD,
                                        normalizedType, latestDate));
                        newPercentile.setMacdD126d(safeCalculate(data, percentile, "126d", SecurityDataEntity::getMacdD,
                                        normalizedType, latestDate));
                        newPercentile.setMacdD60d(safeCalculate(data, percentile, "60d", SecurityDataEntity::getMacdD,
                                        normalizedType, latestDate));

                        newPercentile.setMacdS10y(safeCalculate(data, percentile, "10y", SecurityDataEntity::getMacdS,
                                        normalizedType, latestDate));
                        newPercentile.setMacdS5y(safeCalculate(data, percentile, "5y", SecurityDataEntity::getMacdS,
                                        normalizedType, latestDate));
                        newPercentile.setMacdS3y(safeCalculate(data, percentile, "3y", SecurityDataEntity::getMacdS,
                                        normalizedType, latestDate));
                        newPercentile.setMacdS1y(safeCalculate(data, percentile, "1y", SecurityDataEntity::getMacdS,
                                        normalizedType, latestDate));
                        newPercentile.setMacdS252d(safeCalculate(data, percentile, "252d", SecurityDataEntity::getMacdS,
                                        normalizedType, latestDate));
                        newPercentile.setMacdS126d(safeCalculate(data, percentile, "126d", SecurityDataEntity::getMacdS,
                                        normalizedType, latestDate));
                        newPercentile.setMacdS60d(safeCalculate(data, percentile, "60d", SecurityDataEntity::getMacdS,
                                        normalizedType, latestDate));

                        percentileDtos.add(newPercentile);
                }

                BigDecimal capW10y = percentileDtos.isEmpty() ? null
                                : percentileDtos.get(percentileDtos.size() - 1).getMacdW10y();
                BigDecimal capD10y = percentileDtos.isEmpty() ? null
                                : percentileDtos.get(percentileDtos.size() - 1).getMacdD10y();
                BigDecimal capS10y = percentileDtos.isEmpty() ? null
                                : percentileDtos.get(percentileDtos.size() - 1).getMacdS10y();
                for (PercentileDto dto : percentileDtos) {
                        dto.setMacdWNowFactor(calculateNowFactor(dto.getPercentileRank(), dto.getMacdW10y(),
                                        dto.getMacdW5y(), dto.getMacdW3y(), capW10y));
                        dto.setMacdDNowFactor(calculateNowFactor(dto.getPercentileRank(), dto.getMacdD10y(),
                                        dto.getMacdD5y(), dto.getMacdD3y(), capD10y));
                        dto.setMacdSNowFactor(calculateNowFactor(dto.getPercentileRank(), dto.getMacdS10y(),
                                        dto.getMacdS5y(), dto.getMacdS3y(), capS10y));
                }

                return percentileDtos;
        }

        /**
         * Calculate the NowFactor value for a percentile row.
         *
         * <p>
         * This uses the same formula for W, D, and S outputs. It combines the
         * 10y, 5y, and 3y percentile values, applies the provided weights, and then
         * caps the result at the 10y value.
         *
         * @param percentile percentile rank in the range [0,1]
         * @param b10y       percentile value from the 10y window
         * @param c5y        percentile value from the 5y window
         * @param d3y        percentile value from the 3y window
         * @param capB10y    cap value taken from the last available 10y percentile row
         * @return the calculated NowFactor or null when required values are missing
         */
        private BigDecimal calculateNowFactor(BigDecimal percentile, BigDecimal macd10y,
                        BigDecimal macd5y, BigDecimal macd3y, BigDecimal maxMacd10y) {
                if (percentile == null || macd10y == null || macd5y == null || macd3y == null || maxMacd10y == null) {
                        return null;
                }

                BigDecimal deltaDminusC = macd3y.subtract(macd5y, MathContext.DECIMAL128);
                BigDecimal deltaCminusB = macd5y.subtract(macd10y, MathContext.DECIMAL128);
                BigDecimal term1 = deltaDminusC.multiply(BigDecimal.valueOf(0.7), MathContext.DECIMAL128);
                BigDecimal term2 = deltaCminusB.divide(BigDecimal.valueOf(2.5), MathContext.DECIMAL128)
                                .multiply(BigDecimal.valueOf(0.3), MathContext.DECIMAL128);
                BigDecimal slope = term1.add(term2, MathContext.DECIMAL128)
                                .multiply(BigDecimal.valueOf(1.5), MathContext.DECIMAL128);

                BigDecimal oneMinusPower = BigDecimal.ONE.subtract(percentile.pow(3, MathContext.DECIMAL128),
                                MathContext.DECIMAL128);
                BigDecimal adjusted = slope.multiply(oneMinusPower, MathContext.DECIMAL128);
                BigDecimal rawNowFactor = macd3y.add(adjusted, MathContext.DECIMAL128);

                return scaleValue(rawNowFactor.min(maxMacd10y));
        }

        /**
         * Calculate a single percentile value using the given period and filter rules.
         *
         * @param securityDataList the security data rows to filter and rank
         * @param percentileValue  percentile position in the range [0,1]
         * @param period           the time window identifier, e.g. 10y or 252d
         * @param valueExtractor   function to extract the MACD value for ranking
         * @param percentileType   requested percentile direction (positive or negative)
         * @return the interpolated percentile value for the filtered set
         */
        private BigDecimal calculatePercentile(List<SecurityDataEntity> securityDataList, BigDecimal percentileValue,
                        String period, Function<SecurityDataEntity, BigDecimal> valueExtractor,
                        String percentileType, LocalDate latestDate) {

                LocalDate fromDate;
                LocalDate toDate = latestDate;
                switch (period.toLowerCase()) {
                        case "10y":
                                fromDate = latestDate.minusMonths(120);
                                break;
                        case "5y":
                                fromDate = latestDate.minusMonths(60);
                                break;
                        case "3y":
                                fromDate = latestDate.minusMonths(36);
                                break;
                        case "1y":
                                fromDate = latestDate.minusMonths(12);
                                break;
                        case "252d":
                                fromDate = getNthLatestDate(securityDataList, 252);
                                break;
                        case "126d":
                                fromDate = getNthLatestDate(securityDataList, 126);
                                break;
                        case "60d":
                                fromDate = getNthLatestDate(securityDataList, 60);
                                break;
                        default:
                                throw new RuntimeException("Unsupported period: " + period);
                }

                if (fromDate == null) {
                        return null;
                }

                String effectiveType = normalizePercentileType(percentileType);
                if (effectiveType == null) {
                        throw new RuntimeException(
                                        "Percentile type must be provided for individual percentile calculation.");
                }
                String requiredState = effectiveType.equals("negative")
                                ? "STAY SHORT"
                                : "STAY LONG";
                boolean allowZeroOrPositive = effectiveType.equals("positive");

                List<BigDecimal> filteredValues = securityDataList.stream()
                                .filter(data -> data.getDate() != null
                                                && !data.getDate().isBefore(fromDate)
                                                && !data.getDate().isAfter(toDate))
                                .filter(data -> requiredState.equals(data.getMacdDailyState()))
                                .map(valueExtractor)
                                .filter(Objects::nonNull)
                                .filter(value -> allowZeroOrPositive ? value.compareTo(BigDecimal.ZERO) >= 0
                                                : value.compareTo(BigDecimal.ZERO) < 0)
                                .sorted()
                                .toList();

                if (filteredValues.isEmpty()) {
                        return null;
                }

                BigDecimal percentile = percentileValue.max(BigDecimal.ZERO).min(BigDecimal.ONE);
                int valueCount = filteredValues.size();
                if (valueCount == 1) {
                        return filteredValues.get(0);
                }

                BigDecimal rank = percentile.multiply(BigDecimal.valueOf(valueCount - 1), MathContext.DECIMAL128);
                int low = rank.intValue();
                int high = rank.compareTo(BigDecimal.valueOf(low)) > 0 ? low + 1 : low;

                BigDecimal lowValue = filteredValues.get(low);
                BigDecimal highValue = filteredValues.get(high);
                if (low == high) {
                        return lowValue;
                }

                BigDecimal fraction = rank.subtract(BigDecimal.valueOf(low));
                return lowValue.add(highValue.subtract(lowValue)
                                .multiply(fraction, MathContext.DECIMAL128));
        }

        /**
         * Scale the supplied value to the configured output precision.
         *
         * @param value raw value to scale
         * @return scaled value or null when input is null
         */
        private BigDecimal scaleValue(BigDecimal value) {
                return value == null ? null : value.setScale(OUTPUT_SCALE, RoundingMode.HALF_UP);
        }

        private LocalDate findLatestDate(List<SecurityDataEntity> securityDataList) {
                return securityDataList.stream()
                                .map(SecurityDataEntity::getDate)
                                .filter(Objects::nonNull)
                                .max(LocalDate::compareTo)
                                .orElseThrow(() -> new RuntimeException("No dates available in input data"));
        }

        /**
         * Safely calculate a percentile value for a single window and return a scaled
         * result or null when there is insufficient data.
         *
         * @param data           the security data rows used for percentile calculations
         * @param percentile     percentile fraction to calculate
         * @param period         the time window identifier, e.g. 10y or 252d
         * @param valueExtractor function to extract the MACD field from each row
         * @param percentileType requested percentile direction
         * @param latestDate     latest available date in the dataset
         * @return scaled percentile result or null when the window is not available
         */
        private BigDecimal safeCalculate(List<SecurityDataEntity> data, BigDecimal percentile,
                        String period, Function<SecurityDataEntity, BigDecimal> valueExtractor,
                        String percentileType, LocalDate latestDate) {
                try {
                        return scaleValue(calculatePercentile(data, percentile, period, valueExtractor,
                                        percentileType, latestDate));
                } catch (Exception e) {
                        log.error("Skipping {} window: {}", period, e.getMessage());
                        return null;
                }
        }

        /**
         * Find the date corresponding to the nth latest entry in the dataset.
         *
         * @param securityDataList list of security data rows with dates
         * @param n                ordinal position of the date to return (1-based)
         * @return the nth latest date found in the data
         */
        private LocalDate getNthLatestDate(List<SecurityDataEntity> securityDataList, int n) {
                try {
                        List<LocalDate> sortedDates = securityDataList.stream()
                                        .map(SecurityDataEntity::getDate)
                                        .filter(Objects::nonNull)
                                        .sorted(Comparator.reverseOrder())
                                        .toList();
                        if (sortedDates.isEmpty()) {
                                throw new Exception("No valid dates available for percentile calculation.");
                        }

                        // If requested window exceeds available data,
                        // return oldest valid available date
                        if (sortedDates.size() < n) {
                                log.warn("Requested {}-day window exceeds available data; using oldest available date: {}",
                                                n,
                                                sortedDates.get(sortedDates.size() - 1));
                                return sortedDates.get(sortedDates.size() - 1);
                        }

                        return sortedDates.get(n - 1);
                } catch (Exception e) {
                        log.error("Unable to determine {}-day window start date: {}", n, e.getMessage());
                        return null;
                }
        }

}