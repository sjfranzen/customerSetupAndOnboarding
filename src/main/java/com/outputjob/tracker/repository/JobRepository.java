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
