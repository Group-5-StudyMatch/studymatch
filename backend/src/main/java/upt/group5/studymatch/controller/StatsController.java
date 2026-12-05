package upt.group5.studymatch.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import upt.group5.studymatch.dto.DashboardStatsResponse;
import upt.group5.studymatch.service.StatsService;

// only ADMIN and TEACHER may call this endpoint (see SecurityConfig)
@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping
    public DashboardStatsResponse getStats() {
        return statsService.getStats();
    }
}