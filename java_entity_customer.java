// Customer.java
package com.outputjob.tracker.entity;

import lombok.Data;
import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "customers")
@Data
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false, unique = true)
    private String code;
    
    private String contactEmail;
    private String contactPhone;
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

// ServiceLevel.java
package com.outputjob.tracker.entity;

import lombok.Data;
import javax.persistence.*;

@Entity
@Table(name = "service_levels")
@Data
public class ServiceLevel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    private String description;
    
    @Column(name = "sla_hours", nullable = false)
    private Integer slaHours;
    
    private Boolean active = true;
}

// Job.java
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

// JobExecution.java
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
    
    @Column(columnDefinition = "json")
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

// Enums
package com.outputjob.tracker.entity;

public enum FileFrequency {
    DAILY, WEEKLY, MONTHLY, ON_DEMAND
}

public enum JobStatus {
    PENDING, RECEIVED, PROCESSING, GENERATED, DELIVERED, COMPLETED, ERROR, CANCELLED
}