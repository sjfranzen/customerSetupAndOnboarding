package com.outputjob.tracker.repository;

import com.outputjob.tracker.entity.ServiceLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ServiceLevelRepository extends JpaRepository<ServiceLevel, Long> {
}
