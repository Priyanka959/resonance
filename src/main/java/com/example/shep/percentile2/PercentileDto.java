package com.example.shep.percentile2;

import jakarta.persistence.Column;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PercentileDto {

  private double percentile10Y;
  private double percentile5Y;
  private double percentile3Y;
  private double percentile1Y;
  private double percentile252D;
  private double percentile126D;
  private double percentile60D;

  @Column(name = "percentile_rank", nullable = false)
  private double percentileRank;

  @Column(name = "macd_w_10y")
  private double mw10y;
  @Column(name = "macd_w_5y")
  private double mw5y;
  @Column(name = "macd_w_3y")
  private double mw3y;
  @Column(name = "macd_w_1y")
  private double mw1y;
  @Column(name = "macd_w_252d")
  private double mw252d;
  @Column(name = "macd_w_126d")
  private double mw126d;
  @Column(name = "macd_w_60d")
  private double mw60d;
  @Column(name = "macd_w_now_factor")
  private double mwNowFactor;

  @Column(name = "macd_d_10y")
  private double md10y;
  @Column(name = "macd_d_5y")
  private double md5y;
  @Column(name = "macd_d_3y")
  private double md3y;
  @Column(name = "macd_d_1y")
  private double md1y;
  @Column(name = "macd_d_252d")
  private double md252d;
  @Column(name = "macd_d_126d")
  private double md126d;
  @Column(name = "macd_d_60d")
  private double md60d;
  @Column(name = "macd_d_now_factor")
  private double mdNowFactor;

  @Column(name = "macd_s_10y")
  private double ms10y;
  @Column(name = "macd_s_5y")
  private double ms5y;
  @Column(name = "macd_s_3y")
  private double ms3y;
  @Column(name = "macd_s_1y")
  private double ms1y;
  @Column(name = "macd_s_252d")
  private double ms252d;
  @Column(name = "macd_s_126d")
  private double ms126d;
  @Column(name = "macd_s_60d")
  private double ms60d;
  @Column(name = "macd_s_now_factor")
  private double msNowFactor;

}
