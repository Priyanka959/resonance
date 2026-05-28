package com.example.shep.percentile2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

class PercentileServiceTest {

  private final PercentileService service = new PercentileService();

  @Test
  void shouldReturnBothPositiveAndNegativeListsWhenCalculateAllPercentilesCalled() {
    List<SecurityDataEntity> data = List.of(
        createEntity(0, "STAY SHORT", -1.0, -1.0, -1.0),
        createEntity(1, "STAY LONG", 1.0, 1.0, 1.0),
        createEntity(2, "STAY LONG", 2.0, 2.0, 2.0));

    PercentileResponse response = service.calculateAllPercentiles(data, null);

    assertNotNull(response);
    assertNotNull(response.getNegative());
    assertNotNull(response.getPositive());
    assertEquals(101, response.getNegative().size());
    assertEquals(101, response.getPositive().size());
  }

  @Test
  void shouldThrowWhenDataIsNullForCalculatePercentilesByType() {
    assertThrows(RuntimeException.class,
        () -> service.calculatePercentilesByType(null, null, "negative"));
  }

  @Test
  void shouldThrowWhenDataIsNullForCalculateAllPercentiles() {
    assertThrows(RuntimeException.class,
        () -> service.calculateAllPercentiles(null, null));
  }

  @Test
  void shouldThrowWhenInputHasNoValidDates() {
    SecurityDataEntity row = createEntity(0, "STAY SHORT", -1.0, -1.0, -1.0);
    row.setDate(null);

    assertThrows(RuntimeException.class,
        () -> service.calculateAllPercentiles(List.of(row), null));
  }

  @Test
  void shouldReturnNullHistoricWindowsWhenInsufficientRowsForNegativeType() {
    List<SecurityDataEntity> data = List.of(
        createEntity(0, "STAY SHORT", -1.0, -1.0, -1.0),
        createEntity(1, "STAY SHORT", -2.0, -2.0, -2.0),
        createEntity(2, "STAY SHORT", -3.0, -3.0, -3.0));

    PercentileResponse response = service.calculatePercentilesByType(data, null, "negative");

    assertNotNull(response);
    assertNotNull(response.getNegative());
    assertEquals(101, response.getNegative().size());
    PercentileDto firstRank = response.getNegative().get(0);
    assertNull(firstRank.getMacdW252d());
    assertNull(firstRank.getMacdW126d());
    assertNull(firstRank.getMacdW60d());
  }

  private SecurityDataEntity createEntity(int daysAgo, String state, double macdW, double macdD,
      double macdS) {
    SecurityDataEntity entity = new SecurityDataEntity();
    entity.setDate(LocalDate.now().minusDays(daysAgo));
    entity.setMacdDailyState(state);
    entity.setMacdW(BigDecimal.valueOf(macdW));
    entity.setMacdD(BigDecimal.valueOf(macdD));
    entity.setMacdS(BigDecimal.valueOf(macdS));
    return entity;
  }
}
