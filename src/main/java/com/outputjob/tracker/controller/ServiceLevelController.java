package com.outputjob.tracker.controller;

import com.outputjob.tracker.entity.ServiceLevel;
import com.outputjob.tracker.repository.ServiceLevelRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/service-levels")
@CrossOrigin(origins = "*")
public class ServiceLevelController {

    @Autowired
    private ServiceLevelRepository serviceLevelRepository;

    @GetMapping
    public List<ServiceLevel> getAllServiceLevels() {
        return serviceLevelRepository.findAll();
    }

    @PostMapping
    public ServiceLevel createServiceLevel(@RequestBody ServiceLevel serviceLevel) {
        return serviceLevelRepository.save(serviceLevel);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteServiceLevel(@PathVariable Long id) {
        return serviceLevelRepository.findById(id)
            .map(sl -> { serviceLevelRepository.delete(sl); return ResponseEntity.ok().build(); })
            .orElse(ResponseEntity.notFound().build());
    }
}
