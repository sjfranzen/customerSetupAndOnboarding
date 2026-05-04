package com.outputjob.tracker.controller;

import com.outputjob.tracker.entity.Job;
import com.outputjob.tracker.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/jobs")
@CrossOrigin(origins = "*")
public class JobController {

    @Autowired
    private JobRepository jobRepository;

    @GetMapping
    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Job> getJobById(@PathVariable Long id) {
        return jobRepository.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/customer/{customerId}")
    public List<Job> getJobsByCustomer(@PathVariable Long customerId) {
        return jobRepository.findByCustomerId(customerId);
    }

    @PostMapping
    public Job createJob(@RequestBody Job job) {
        return jobRepository.save(job);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Job> updateJob(@PathVariable Long id, @RequestBody Job jobDetails) {
        return jobRepository.findById(id)
            .map(job -> {
                job.setJobName(jobDetails.getJobName());
                job.setJobCode(jobDetails.getJobCode());
                job.setCustomer(jobDetails.getCustomer());
                job.setServiceLevel(jobDetails.getServiceLevel());
                job.setFileNamePattern(jobDetails.getFileNamePattern());
                job.setFileFrequency(jobDetails.getFileFrequency());
                job.setExpectedDayOfWeek(jobDetails.getExpectedDayOfWeek());
                job.setExpectedTime(jobDetails.getExpectedTime());
                job.setActive(jobDetails.getActive());
                return ResponseEntity.ok(jobRepository.save(job));
            })
            .orElse(ResponseEntity.notFound().build());
    }
}
