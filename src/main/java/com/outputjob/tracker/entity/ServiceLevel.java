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
