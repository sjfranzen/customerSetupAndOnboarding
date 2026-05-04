// CustomerRepository.java
package com.outputjob.tracker.repository;

import com.outputjob.tracker.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByCode(String code);
}

// ServiceLevelRepository.java
package com.outputjob.tracker.repository;

import com.outputjob.tracker.entity.ServiceLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ServiceLevelRepository extends JpaRepository<ServiceLevel, Long> {
}

// JobRepository.java
package com.outputjob.tracker.repository;

import com.outputjob.tracker.entity.Job;
import com.outputjob.tracker.entity.FileFrequency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByCustomerId(Long customerId);
    List<Job> findByActiveTrue();
    List<Job> findByFileFrequency(FileFrequency frequency);
    Optional<Job> findByJobCode(String jobCode);
}

// JobExecutionRepository.java
package com.outputjob.tracker.repository;

import com.outputjob.tracker.entity.JobExecution;
import com.outputjob.tracker.entity.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface JobExecutionRepository extends JpaRepository<JobExecution, Long> {
    List<JobExecution> findByExecutionDate(LocalDate executionDate);
    List<JobExecution> findByStatus(JobStatus status);
    List<JobExecution> findByJobId(Long jobId);
    Optional<JobExecution> findByJobIdAndExecutionDate(Long jobId, LocalDate executionDate);
    
    @Query("SELECT je FROM JobExecution je WHERE je.executionDate = :date ORDER BY je.status, je.job.customer.name")
    List<JobExecution> findByExecutionDateOrderByStatus(LocalDate date);
}

// StatusHistoryRepository.java
package com.outputjob.tracker.repository;

import com.outputjob.tracker.entity.StatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface StatusHistoryRepository extends JpaRepository<StatusHistory, Long> {
    List<StatusHistory> findByJobExecutionIdOrderByChangedAtDesc(Long jobExecutionId);
}

// StatusHistory.java Entity (missing from previous artifact)
package com.outputjob.tracker.entity;

import lombok.Data;
import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "status_history")
@Data
public class StatusHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "job_execution_id", nullable = false)
    private JobExecution jobExecution;
    
    @Column(name = "from_status")
    private String fromStatus;
    
    @Column(name = "to_status", nullable = false)
    private String toStatus;
    
    private String stage;
    
    @Column(columnDefinition = "TEXT")
    private String notes;
    
    @Column(name = "changed_by")
    private String changedBy;
    
    @Column(name = "changed_at")
    private LocalDateTime changedAt;
    
    @PrePersist
    protected void onCreate() {
        changedAt = LocalDateTime.now();
    }
}