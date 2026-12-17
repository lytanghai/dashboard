package com.local.dashboard.model;

import java.math.BigDecimal;
import java.util.List;

public record GridSimulationResult(
        BigDecimal balance,
        BigDecimal liquidationPrice,
        int totalOrders,
        BigDecimal totalLots,
        BigDecimal averageEntryPrice,
        BigDecimal floatingPnl,
        BigDecimal futurePnl,
        BigDecimal futurePrice,
        BigDecimal futureTotalPnl,
        BigDecimal futureEquity,
        BigDecimal equity,
        BigDecimal usedMargin,
        BigDecimal freeMargin,
        BigDecimal marginLevel,
        boolean stopOutReached,
        String message,
        List<GridOrderResult> orders
) {
}