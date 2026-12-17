package com.local.dashboard.model;

import java.math.BigDecimal;

public record GridOrderResult(
        int orderNumber,
        BigDecimal entryPrice,
        BigDecimal lotSize,
        BigDecimal floatingPnl,
        BigDecimal usedMargin,
        BigDecimal futurePnl
) {
}