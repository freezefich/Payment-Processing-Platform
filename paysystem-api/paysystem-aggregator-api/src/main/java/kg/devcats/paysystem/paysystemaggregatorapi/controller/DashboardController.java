package kg.devcats.paysystem.paysystemaggregatorapi.controller;

import kg.devcats.paysystem.paysystemcore.payload.response.DashboardMetricsResponse;
import kg.devcats.paysystem.paysystemaggregatorapi.service.DashboardMetricsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardMetricsService metricsService;

    public DashboardController(DashboardMetricsService metricsService) {
        this.metricsService = metricsService;
        System.out.println(">>> DashboardController CREATED <<<");
    }

    @GetMapping("/metrics")
    public DashboardMetricsResponse metrics(@RequestParam(defaultValue = "7d") String period) {
        return new DashboardMetricsResponse(
                metricsService.totalPayments(),
                metricsService.successPayments(),
                metricsService.failedPayments(),
                metricsService.rollbackPayments(),
                metricsService.manualFinalizations()
        );
    }
}