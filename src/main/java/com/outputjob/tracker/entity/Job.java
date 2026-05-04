package com.outputjob.tracker.entity;

import lombok.Data;
import javax.persistence.*;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "jobs")
@Data
public class Job {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "job_name", nullable = false)
    private String jobName;

    @Column(name = "job_code", nullable = false, unique = true)
    private String jobCode;

    @ManyToOne
    @JoinColumn(name = "service_level_id", nullable = false)
    private ServiceLevel serviceLevel;

    @Column(name = "file_name_pattern")
    private String fileNamePattern;

    @Enumerated(EnumType.STRING)
    @Column(name = "file_frequency")
    private FileFrequency fileFrequency = FileFrequency.DAILY;

    @Column(name = "expected_day_of_week")
    private String expectedDayOfWeek;

    @Column(name = "expected_time")
    private LocalTime expectedTime;

    private Boolean active = true;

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
