package com.outputjob.tracker.controller;

import com.outputjob.tracker.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
public class ReportingController {

    @Autowired
    private ReportingService reportingService;

    @GetMapping("/daily")
    public ResponseEntity<DailySummary> getDailySummary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(reportingService.generateDailySummary(date != null ? date : LocalDate.now()));
    }

    @GetMapping("/weekly")
    public ResponseEntity<WeeklyReport> getWeeklyReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(reportingService.generateWeeklyReport(startDate, endDate));
    }

    @GetMapping("/weekly/current")
    public ResponseEntity<WeeklyReport> getCurrentWeekReport() {
        LocalDate end = LocalDate.now();
        return ResponseEntity.ok(reportingService.generateWeeklyReport(end.minusDays(7), end));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<CustomerPerformanceReport> getCustomerReport(
            @PathVariable Long customerId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(reportingService.generateCustomerReport(customerId, startDate, endDate));
    }

    @GetMapping("/sla")
    public ResponseEntity<SLAComplianceReport> getSLAReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(reportingService.generateSLAReport(startDate, endDate));
    }

    @GetMapping("/sla/monthly")
    public ResponseEntity<SLAComplianceReport> getMonthlySLAReport(
            @RequestParam int year, @RequestParam int month) {
        LocalDate start = LocalDate.of(year, month, 1);
        return ResponseEntity.ok(reportingService.generateSLAReport(start, start.withDayOfMonth(start.lengthOfMonth())));
    }
}
