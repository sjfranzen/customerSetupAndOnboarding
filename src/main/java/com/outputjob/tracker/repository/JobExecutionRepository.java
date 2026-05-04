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
