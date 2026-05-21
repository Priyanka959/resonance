package com.example.shep.percentile2;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import com.example.shep.security.perc.SecurityDataEntity;

public class PercentileService {

    private PercentileDto calculatePercentiles(List<SecurityDataEntity> data,
                                               LocalDate date) {

        PercentileDto newPercentile = new PercentileDto();

        calculate10YPercentile(data, newPercentile);
        calculate5YPercentile(data, newPercentile);
        calculate3YPercentile(data, newPercentile);
        calculate1YPercentile(data, newPercentile);
        calculate252DPercentile(data, newPercentile);
        calculate126DPercentile(data, newPercentile);
        calculate60DPercentile(data, newPercentile);

        return newPercentile;
    }

    // ==========================================
    // 10 YEAR
    // Excel:
    // EDATE(MAX(date), -120)
    // ==========================================
    private PercentileDto calculate10YPercentile(
            List<SecurityDataEntity> data,
            PercentileDto newPercentile) {

        LocalDate maxDate = getMaxDate(data);
        LocalDate fromDate = maxDate.minusMonths(120);

        double percentile = percentileInc(
                getFilteredValues(data, fromDate),
                0.14 // A2 = 14%
        );

        newPercentile.setPercentile10Y(percentile);

        return newPercentile;
    }

    // ==========================================
    // 5 YEAR
    // Excel:
    // EDATE(MAX(date), -60)
    // ==========================================
    private PercentileDto calculate5YPercentile(
            List<SecurityDataEntity> data,
            PercentileDto newPercentile) {

        LocalDate maxDate = getMaxDate(data);
        LocalDate fromDate = maxDate.minusMonths(60);

        double percentile = percentileInc(
                getFilteredValues(data, fromDate),
                0.14
        );

        newPercentile.setPercentile5Y(percentile);

        return newPercentile;
    }

    // ==========================================
    // 3 YEAR
    // Excel:
    // EDATE(MAX(date), -36)
    // ==========================================
    private PercentileDto calculate3YPercentile(
            List<SecurityDataEntity> data,
            PercentileDto newPercentile) {

        LocalDate maxDate = getMaxDate(data);
        LocalDate fromDate = maxDate.minusMonths(36);

        double percentile = percentileInc(
                getFilteredValues(data, fromDate),
                0.14
        );

        newPercentile.setPercentile3Y(percentile);

        return newPercentile;
    }

    // ==========================================
    // 1 YEAR
    // Excel:
    // EDATE(MAX(date), -12)
    // ==========================================
    private PercentileDto calculate1YPercentile(
            List<SecurityDataEntity> data,
            PercentileDto newPercentile) {

        LocalDate maxDate = getMaxDate(data);
        LocalDate fromDate = maxDate.minusMonths(12);

        double percentile = percentileInc(
                getFilteredValues(data, fromDate),
                0.14
        );

        newPercentile.setPercentile1Y(percentile);

        return newPercentile;
    }

    // ==========================================
    // 252 DAYS
    // Excel:
    // LARGE(date,252)
    // ==========================================
    private PercentileDto calculate252DPercentile(
            List<SecurityDataEntity> data,
            PercentileDto newPercentile) {

        LocalDate thresholdDate = getNthLargestDate(data, 252);

        double percentile = percentileInc(
                getFilteredValues(data, thresholdDate),
                0.14
        );

        newPercentile.setPercentile252D(percentile);

        return newPercentile;
    }

    // ==========================================
    // 126 DAYS
    // Excel:
    // LARGE(date,126)
    // ==========================================
    private PercentileDto calculate126DPercentile(
            List<SecurityDataEntity> data,
            PercentileDto newPercentile) {

        LocalDate thresholdDate = getNthLargestDate(data, 126);

        double percentile = percentileInc(
                getFilteredValues(data, thresholdDate),
                0.14
        );

        newPercentile.setPercentile126D(percentile);

        return newPercentile;
    }

    // ==========================================
    // 60 DAYS
    // Excel:
    // LARGE(date,60)
    // ==========================================
    private PercentileDto calculate60DPercentile(
            List<SecurityDataEntity> data,
            PercentileDto newPercentile) {

        LocalDate thresholdDate = getNthLargestDate(data, 60);

        double percentile = percentileInc(
                getFilteredValues(data, thresholdDate),
                0.14
        );

        newPercentile.setPercentile60D(percentile);

        return newPercentile;
    }

    // ==========================================
    // FILTER LOGIC
    // Excel:
    // AD = "STAY LONG"
    // F >= 0
    // date >= fromDate
    // ==========================================
    private List<Double> getFilteredValues(
            List<SecurityDataEntity> data,
            LocalDate fromDate) {

        return data.stream()
                .filter(d -> !d.getDate().isBefore(fromDate))
                .filter(d -> "STAY LONG".equals(d.getSignal()))
                .filter(d -> d.getValue() >= 0)
                .map(SecurityDataEntity::getValue)
                .sorted()
                .collect(Collectors.toList());
    }

    // ==========================================
    // Excel PERCENTILE.INC equivalent
    // ==========================================
    private double percentileInc(List<Double> values,
                                 double percentile) {

        if (values == null || values.isEmpty()) {
            return 0;
        }

        percentile = Math.min(percentile, 1);

        int n = values.size();

        if (n == 1) {
            return values.get(0);
        }

        double rank = percentile * (n - 1);

        int lower = (int) Math.floor(rank);
        int upper = (int) Math.ceil(rank);

        if (lower == upper) {
            return values.get(lower);
        }

        double fraction = rank - lower;

        return values.get(lower)
                + fraction * (values.get(upper)
                - values.get(lower));
    }

    // ==========================================
    // MAX DATE
    // Excel:
    // MAX(date)
    // ==========================================
    private LocalDate getMaxDate(
            List<SecurityDataEntity> data) {

        return data.stream()
                .map(SecurityDataEntity::getDate)
                .max(LocalDate::compareTo)
                .orElseThrow();
    }

    // ==========================================
    // Excel LARGE(date,n)
    // ==========================================
    private LocalDate getNthLargestDate(
            List<SecurityDataEntity> data,
            int n) {

        return data.stream()
                .map(SecurityDataEntity::getDate)
                .sorted(Comparator.reverseOrder())
                .skip(n - 1)
                .findFirst()
                .orElseThrow();
    }
}