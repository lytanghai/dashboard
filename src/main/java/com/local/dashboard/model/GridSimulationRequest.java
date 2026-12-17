package com.local.dashboard.model;

import java.math.BigDecimal;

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

    public String getDirection() {
        return direction;
    }

    public void setDirection(String direction) {
        this.direction = direction;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public BigDecimal getInitialPrice() {
        return initialPrice;
    }

    public void setInitialPrice(BigDecimal initialPrice) {
        this.initialPrice = initialPrice;
    }

    public BigDecimal getLotSize() {
        return lotSize;
    }

    public void setLotSize(BigDecimal lotSize) {
        this.lotSize = lotSize;
    }

    public BigDecimal getGridInterval() {
        return gridInterval;
    }

    public void setGridInterval(BigDecimal gridInterval) {
        this.gridInterval = gridInterval;
    }

    public BigDecimal getContractSize() {
        return contractSize;
    }

    public void setContractSize(BigDecimal contractSize) {
        this.contractSize = contractSize;
    }

    public BigDecimal getLeverage() {
        return leverage;
    }

    public void setLeverage(BigDecimal leverage) {
        this.leverage = leverage;
    }

    public BigDecimal getStopOutLevel() {
        return stopOutLevel;
    }

    public void setStopOutLevel(BigDecimal stopOutLevel) {
        this.stopOutLevel = stopOutLevel;
    }

    public Integer getMaxOrders() {
        return maxOrders;
    }

    public void setMaxOrders(Integer maxOrders) {
        this.maxOrders = maxOrders;
    }

    public BigDecimal getFuturePrice() {
        return futurePrice;
    }

    public void setFuturePrice(BigDecimal futurePrice) {
        this.futurePrice = futurePrice;
    }
}