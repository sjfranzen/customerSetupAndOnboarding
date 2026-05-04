package com.outputjob.tracker.service;

import lombok.Data;
import java.time.LocalDate;
import java.util.Map;

@Data
public class SLAComplianceReport {
    private LocalDate startDate;
    private LocalDate endDate;
    private int totalCompleted;
    private int metSLA;
    private int missedSLA;
    private double complianceRate;
    private Map<String, SLAStats> serviceLevelBreakdown;
}
