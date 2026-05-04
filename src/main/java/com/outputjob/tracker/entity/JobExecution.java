package com.outputjob.tracker.entity;

import lombok.Data;
import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "job_executions")
@Data
public class JobExecution {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @Column(name = "execution_date", nullable = false)
    private LocalDate executionDate;

    @Column(name = "expected_filename")
    private String expectedFilename;

    @Column(name = "actual_filename")
    private String actualFilename;

    @Column(name = "file_received_at")
    private LocalDateTime fileReceivedAt;

    @Enumerated(EnumType.STRING)
    private JobStatus status = JobStatus.PENDING;

    @Column(name = "current_stage")
    private String currentStage;

    @Column(name = "error_message")
    private String errorMessage;

    // Use TEXT instead of json for H2 compatibility
    @Column(columnDefinition = "TEXT")
    private String metadata;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
