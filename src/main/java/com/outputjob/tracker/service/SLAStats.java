package com.outputjob.tracker.service;

import lombok.Data;

@Data
public class SLAStats {
    int total;
    int met;
    int missed;

    public double getComplianceRate() {
        return total > 0 ? (met * 100.0) / total : 0;
    }
}
