package com.local.dashboard.controller;

import com.local.dashboard.model.GridSimulationRequest;
import com.local.dashboard.service.GridStrategyService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

@Controller
public class GridSimulatorController {

    private final GridStrategyService gridStrategyService;

    public GridSimulatorController(
            GridStrategyService gridStrategyService) {
        this.gridStrategyService = gridStrategyService;
    }

    @GetMapping("/calculator")
    public String index(Model model) {
        model.addAttribute("request", new GridSimulationRequest());
        return "calculator";
    }

    @PostMapping("/simulate")
    public String simulate(
            @ModelAttribute("request") GridSimulationRequest request,
            Model model) {

        if (!isValid(request)) {
            model.addAttribute(
                    "error",
                    "Please enter valid positive values for all settings."
            );
            return "calculator";
        }

        var result = gridStrategyService.simulate(request);

        model.addAttribute("result", result);

        return "calculator";
    }

    private boolean isValid(GridSimulationRequest request) {
        if (!"BUY".equals(request.getDirection())
                && !"SELL".equals(request.getDirection())) {
            return false;
        }
        return request.getBalance() != null
                && request.getBalance().signum() > 0
                && request.getInitialPrice() != null
                && request.getInitialPrice().signum() > 0
                && request.getLotSize() != null
                && request.getLotSize().signum() > 0
                && request.getGridInterval() != null
                && request.getGridInterval().signum() > 0
                && request.getContractSize() != null
                && request.getContractSize().signum() > 0
                && request.getLeverage() != null
                && request.getLeverage().signum() > 0
                && request.getStopOutLevel() != null
                && request.getStopOutLevel().signum() >= 0
                && request.getStopOutLevel().compareTo(
                    new java.math.BigDecimal("100")) <= 0
                && request.getMaxOrders() != null
                && request.getMaxOrders() >= 1
                && request.getMaxOrders() <= 10000;
    }
}