package com.outputjob.tracker.dto;

import com.outputjob.tracker.entity.JobStatus;
import lombok.Data;

@Data
public class StatusUpdateRequest {
    private JobStatus status;
    private String stage;
    private String notes;
}
