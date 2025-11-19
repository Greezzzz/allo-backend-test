package com.zaky.aggregator.dto;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class HistoryIDRDto {

	private String base;
    private String start_date;
    private String end_date;
    private Map<String, Map<String, Double>> rates;
    private Double usdBuySpreadIdr;
}
