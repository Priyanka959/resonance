package com.example.shep.percentile2;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class PercentileResponse {

  private List<PercentileDto> negative;

  private List<PercentileDto> positive;

}
