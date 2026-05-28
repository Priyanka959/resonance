package com.example.shep.percentile2;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SecurityDataEntity {

  private LocalDate date;
  private String macdDailyState;
  private BigDecimal macdW;
  private BigDecimal macdD;
  private BigDecimal macdS;

}
