package kg.devcats.paysystem.paysystemadminapi.service.controller;

import kg.devcats.paysystem.paysystemadminapi.service.payload.response.DashboardMetricsResponse;
import kg.devcats.paysystem.paysystemadminapi.service.service.DashboardMetricsService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardMetricsService metricsService;

    public DashboardController(DashboardMetricsService metricsService) {
        this.metricsService = metricsService;
    }

    @GetMapping("/metrics")
    public DashboardMetricsResponse metrics(@RequestParam(defaultValue = "7d") String period) {
        return metricsService.getMetrics(period);
    }
}