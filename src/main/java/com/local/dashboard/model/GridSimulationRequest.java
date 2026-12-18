package com.local.dashboard.model;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class GridSimulationRequest {

    private String direction = "BUY";
    private BigDecimal balance = new BigDecimal("10000");
    private BigDecimal initialPrice = new BigDecimal("3000");
    private BigDecimal futurePrice;
    private BigDecimal lotSize = new BigDecimal("0.01");
    private BigDecimal gridInterval = new BigDecimal("10");
    private BigDecimal contractSize = new BigDecimal("100");
    private BigDecimal leverage = new BigDecimal("500");
    private BigDecimal stopOutLevel = BigDecimal.ZERO;
    private Integer maxOrders = 10000;
}