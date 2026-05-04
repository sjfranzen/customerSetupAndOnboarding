package com.outputjob.tracker.repository;

import com.outputjob.tracker.entity.StatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface StatusHistoryRepository extends JpaRepository<StatusHistory, Long> {
    List<StatusHistory> findByJobExecutionIdOrderByChangedAtDesc(Long jobExecutionId);
}
