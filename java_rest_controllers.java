// CustomerController.java
package com.outputjob.tracker.controller;

import com.outputjob.tracker.entity.Customer;
import com.outputjob.tracker.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "*")
public class CustomerController {
    
    @Autowired
    private CustomerRepository customerRepository;
    
    @GetMapping
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Customer> getCustomerById(@PathVariable Long id) {
        return customerRepository.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public Customer createCustomer(@RequestBody Customer customer) {
        return customerRepository.save(customer);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Customer> updateCustomer(@PathVariable Long id, @RequestBody Customer customerDetails) {
        return customerRepository.findById(id)
            .map(customer -> {
                customer.setName(customerDetails.getName());
                customer.setCode(customerDetails.getCode());
                customer.setContactEmail(customerDetails.getContactEmail());
                customer.setContactPhone(customerDetails.getContactPhone());
                customer.setActive(customerDetails.getActive());
                return ResponseEntity.ok(customerRepository.save(customer));
            })
            .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCustomer(@PathVariable Long id) {
        return customerRepository.findById(id)
            .map(customer -> {
                customerRepository.delete(customer);
                return ResponseEntity.ok().build();
            })
            .orElse(ResponseEntity.notFound().build());
    }
}

// JobController.java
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

// JobExecutionController.java
package com.outputjob.tracker.controller;

import com.outputjob.tracker.entity.JobExecution;
import com.outputjob.tracker.entity.JobStatus;
import com.outputjob.tracker.dto.StatusUpdateRequest;
import com.outputjob.tracker.repository.JobExecutionRepository;
import com.outputjob.tracker.service.JobExecutionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/job-executions")
@CrossOrigin(origins = "*")
public class JobExecutionController {
    
    @Autowired
    private JobExecutionRepository jobExecutionRepository;
    
    @Autowired
    private JobExecutionService jobExecutionService;
    
    @GetMapping
    public List<JobExecution> getAllJobExecutions() {
        return jobExecutionRepository.findAll();
    }
    
    @GetMapping("/date/{date}")
    public List<JobExecution> getJobExecutionsByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return jobExecutionRepository.findByExecutionDate(date);
    }
    
    @GetMapping("/today")
    public List<JobExecution> getTodayJobExecutions() {
        return jobExecutionRepository.findByExecutionDate(LocalDate.now());
    }
    
    @GetMapping("/status/{status}")
    public List<JobExecution> getJobExecutionsByStatus(@PathVariable JobStatus status) {
        return jobExecutionRepository.findByStatus(status);
    }
    
    @PostMapping("/{id}/file-received")
    public ResponseEntity<JobExecution> markFileReceived(
            @PathVariable Long id, 
            @RequestBody FileReceivedRequest request) {
        return jobExecutionRepository.findById(id)
            .map(execution -> {
                execution.setActualFilename(request.getFilename());
                execution.setFileReceivedAt(java.time.LocalDateTime.now());
                execution.setStatus(JobStatus.RECEIVED);
                return ResponseEntity.ok(jobExecutionRepository.save(execution));
            })
            .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping("/{id}/update-status")
    public ResponseEntity<JobExecution> updateStatus(
            @PathVariable Long id, 
            @RequestBody StatusUpdateRequest request) {
        return ResponseEntity.ok(
            jobExecutionService.updateStatus(id, request.getStatus(), request.getStage(), request.getNotes())
        );
    }
    
    @PostMapping("/generate-today")
    public ResponseEntity<List<JobExecution>> generateTodayExecutions() {
        List<JobExecution> executions = jobExecutionService.generateExecutionsForDate(LocalDate.now());
        return ResponseEntity.ok(executions);
    }
}

// DTOs
package com.outputjob.tracker.dto;

import com.outputjob.tracker.entity.JobStatus;
import lombok.Data;

@Data
public class StatusUpdateRequest {
    private JobStatus status;
    private String stage;
    private String notes;
}

@Data
class FileReceivedRequest {
    private String filename;
}