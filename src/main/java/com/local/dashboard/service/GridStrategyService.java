package com.local.dashboard.service;

import com.local.dashboard.model.GridOrderResult;
import com.local.dashboard.model.GridSimulationRequest;
import com.local.dashboard.model.GridSimulationResult;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
public class GridStrategyService {

    private static final int SCALE = 10;
    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

    /**
     * Main simulation method.
     */
    public GridSimulationResult simulate(GridSimulationRequest request) {

        List<BigDecimal> entries = new ArrayList<>();

        BigDecimal currentPrice = request.getInitialPrice();
        BigDecimal gridInterval = request.getGridInterval();

        boolean isBuy = isBuy(request);

        while (true) {
            // Open a new order at the current grid price.
            entries.add(currentPrice);

            // Calculate the next adverse price level.
            BigDecimal nextPrice = isBuy
                    ? currentPrice.subtract(gridInterval)
                    : currentPrice.add(gridInterval);

            // Calculate liquidation price using current open positions.
            BigDecimal usedMargin = calculateUsedMargin(request, entries);

            BigDecimal liquidationPrice = calculateLiquidationPrice(request, entries, usedMargin);

            // Check whether liquidation happens before reaching
            // the next grid level.
            if (isLiquidationBetween(
                    liquidationPrice,
                    currentPrice,
                    nextPrice,
                    isBuy
            )) {
                return buildResult(
                        request,
                        entries,
                        liquidationPrice,
                        true,
                        "Estimated stop-out reached."
                );
            }

            // Stop adding positions when the maximum order limit is reached.
            if (entries.size() >= request.getMaxOrders()) {
                return buildResult(
                        request,
                        entries,
                        currentPrice,
                        false,
                        "Maximum order limit reached before stop-out."
                );
            }

            // Move to the next grid level.
            currentPrice = nextPrice;
        }
    }

    /**
     * Determine whether the selected direction is BUY.
     */
    private boolean isBuy(GridSimulationRequest request) {
        return !"SELL".equalsIgnoreCase(request.getDirection());
    }

    /**
     * Calculate floating P/L for one order.
     *
     * BUY  = (current price - entry price) * volume
     * SELL = (entry price - current price) * volume
     */
    private BigDecimal calculateFloatingPnl(
            BigDecimal currentPrice,
            BigDecimal entryPrice,
            BigDecimal lotSize,
            BigDecimal contractSize,
            String direction
    ) {

        BigDecimal priceDifference;

        if ("SELL".equalsIgnoreCase(direction)) {
            priceDifference = entryPrice.subtract(currentPrice);
        } else {
            priceDifference = currentPrice.subtract(entryPrice);
        }

        return priceDifference
                .multiply(lotSize)
                .multiply(contractSize);
    }
    /**
     * Calculate used margin.
     *
     * Margin = Entry Price * Lot Size * Contract Size / Leverage
     *
     * This is a simplified entry-price-based margin model.
     */
    private BigDecimal calculateUsedMargin(
            GridSimulationRequest request,
            List<BigDecimal> entries
    ) {

        BigDecimal totalMargin = BigDecimal.ZERO;

        for (BigDecimal entry : entries) {

            BigDecimal orderMargin = entry
                    .multiply(request.getLotSize())
                    .multiply(request.getContractSize())
                    .divide(request.getLeverage(), SCALE, ROUNDING);

            totalMargin = totalMargin.add(orderMargin);
        }

        return totalMargin;
    }

    /**
     * Calculate estimated liquidation price.
     *
     * BUY:
     * Equity = Balance + (Price * Volume - Weighted Entry)
     *
     * SELL:
     * Equity = Balance + (Weighted Entry - Price * Volume)
     *
     * Stop-out occurs when:
     * Equity = Used Margin * Stop-out Level / 100
     */
    private BigDecimal calculateLiquidationPrice(
            GridSimulationRequest request,
            List<BigDecimal> entries,
            BigDecimal usedMargin
    ) {

        BigDecimal totalVolume = BigDecimal.ZERO;
        BigDecimal weightedEntry = BigDecimal.ZERO;

        for (BigDecimal entry : entries) {
            BigDecimal volume = request.getLotSize().multiply(request.getContractSize());
            totalVolume = totalVolume.add(volume);
            weightedEntry = weightedEntry.add(entry.multiply(volume));
        }

        BigDecimal stopOutEquity = usedMargin
                .multiply(request.getStopOutLevel())
                .divide(BigDecimal.valueOf(100), SCALE, ROUNDING);

        BigDecimal numerator;

        if (isBuy(request)) {
            // BUY liquidation price:
            // (Stop-out Equity - Balance + Weighted Entry) / Volume
            numerator = stopOutEquity
                    .subtract(request.getBalance())
                    .add(weightedEntry);

        } else {
            // SELL liquidation price:
            // (Balance + Weighted Entry - Stop-out Equity) / Volume
            numerator = request.getBalance()
                    .add(weightedEntry)
                    .subtract(stopOutEquity);
        }

        return numerator.divide(
                totalVolume,
                SCALE,
                ROUNDING
        );
    }

    /**
     * Check whether liquidation price is between two grid levels.
     */
    private boolean isLiquidationBetween(
            BigDecimal liquidationPrice,
            BigDecimal currentPrice,
            BigDecimal nextPrice,
            boolean isBuy) {

        if (isBuy) {
            // BUY positions lose money when price falls.
            return liquidationPrice.compareTo(currentPrice) <= 0
                    && liquidationPrice.compareTo(nextPrice) >= 0;

        } else {
            // SELL positions lose money when price rises.
            return liquidationPrice.compareTo(currentPrice) >= 0
                    && liquidationPrice.compareTo(nextPrice) <= 0;
        }
    }

    /**
     * Build the final simulation result.
     */


    private GridSimulationResult buildResult(
            GridSimulationRequest request,
            List<BigDecimal> entries,
            BigDecimal finalPrice,
            boolean stopOutReached,
            String message
    ) {

        List<GridOrderResult> orderResults = new ArrayList<>();

        BigDecimal totalPnl = BigDecimal.ZERO;
        BigDecimal totalMargin = BigDecimal.ZERO;
        BigDecimal totalLots = BigDecimal.ZERO;
        BigDecimal weightedEntry = BigDecimal.ZERO;

        BigDecimal futureTotalPnl = BigDecimal.ZERO;
        BigDecimal futurePrice = request.getFuturePrice();

        boolean hasFuturePrice = futurePrice != null
                && futurePrice.compareTo(BigDecimal.ZERO) > 0;

        int orderNumber = 1;

        for (BigDecimal entry : entries) {

            // 1. Calculate current floating P/L
            BigDecimal orderPnl = calculateFloatingPnl(
                    finalPrice,
                    entry,
                    request.getLotSize(),
                    request.getContractSize(),
                    request.getDirection()
            );

            // 2. Calculate order margin
            BigDecimal orderMargin = entry
                    .multiply(request.getLotSize())
                    .multiply(request.getContractSize())
                    .divide(request.getLeverage(), SCALE, ROUNDING);

            // 3. Calculate future P/L (only once per order)
            BigDecimal orderFuturePnl = null;

            if (hasFuturePrice) {

                orderFuturePnl = calculateFloatingPnl(
                        futurePrice,
                        entry,
                        request.getLotSize(),
                        request.getContractSize(),
                        request.getDirection()
                );

                futureTotalPnl = futureTotalPnl.add(orderFuturePnl);
            }

            // 4. Build individual order result
            orderResults.add(new GridOrderResult(
                    orderNumber,
                    entry,
                    request.getLotSize(),
                    orderPnl,
                    orderMargin,
                    orderFuturePnl
            ));

            // 5. Accumulate current account statistics
            totalPnl = totalPnl.add(orderPnl);
            totalMargin = totalMargin.add(orderMargin);
            totalLots = totalLots.add(request.getLotSize());

            weightedEntry = weightedEntry.add(
                    entry.multiply(request.getLotSize())
            );

            orderNumber++;
        }

        // 6. Current account calculations
        BigDecimal equity = request.getBalance().add(totalPnl);

        BigDecimal freeMargin = equity.subtract(totalMargin);

        BigDecimal averageEntryPrice = weightedEntry.divide(
                totalLots,
                SCALE,
                ROUNDING
        );

        BigDecimal marginLevel = BigDecimal.ZERO;

        if (totalMargin.compareTo(BigDecimal.ZERO) > 0) {
            marginLevel = equity
                    .multiply(BigDecimal.valueOf(100))
                    .divide(totalMargin, SCALE, ROUNDING);
        }

        // 7. Future account calculations
        BigDecimal futureEquity = null;

        if (hasFuturePrice) {
            futureEquity = request.getBalance().add(futureTotalPnl);
        }

        // 8. Return simulation result
        return new GridSimulationResult(
                request.getBalance(),
                stopOutReached ? finalPrice : null,
                entries.size(),
                totalLots,
                averageEntryPrice,
                totalPnl,
                hasFuturePrice ? futureTotalPnl : null,
                futurePrice,
                hasFuturePrice ? futureTotalPnl : null,
                futureEquity,
                equity,
                totalMargin,
                freeMargin,
                marginLevel,
                stopOutReached,
                message,
                orderResults
        );
    }


}