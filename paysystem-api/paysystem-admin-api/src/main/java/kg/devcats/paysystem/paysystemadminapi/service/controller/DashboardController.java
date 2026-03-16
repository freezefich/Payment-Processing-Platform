package kg.devcats.paysystem.paysystemadminapi.service.controller;

import kg.devcats.paysystem.paysystemadminapi.service.payload.response.DashboardMetricsResponse;
import kg.devcats.paysystem.paysystemadminapi.service.service.DashboardMetricsService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardMetricsService metricsService;

    public DashboardController(DashboardMetricsService metricsService) {
        this.metricsService = metricsService;
    }

    @GetMapping("/metrics")
    public DashboardMetricsResponse metrics(
            @RequestParam(required = false) String period,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateTo
    ) {
        return metricsService.getMetrics(period, dateFrom, dateTo);
    }
}