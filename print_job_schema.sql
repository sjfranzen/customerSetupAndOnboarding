-- Create Database
CREATE DATABASE IF NOT EXISTS output_job_tracker;
USE output_job_tracker;

-- Customers Table
CREATE TABLE customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    code VARCHAR(50) UNIQUE NOT NULL,
    contact_email VARCHAR(255),
    contact_phone VARCHAR(50),
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Service Levels Reference
CREATE TABLE service_levels (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    sla_hours INT NOT NULL,
    active BOOLEAN DEFAULT TRUE
);

-- Jobs Table
CREATE TABLE jobs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    job_name VARCHAR(255) NOT NULL,
    job_code VARCHAR(100) UNIQUE NOT NULL,
    service_level_id BIGINT NOT NULL,
    file_name_pattern VARCHAR(255),
    file_frequency ENUM('DAILY', 'WEEKLY', 'MONTHLY', 'ON_DEMAND') DEFAULT 'DAILY',
    expected_day_of_week VARCHAR(20),
    expected_time TIME,
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(id),
    FOREIGN KEY (service_level_id) REFERENCES service_levels(id)
);

-- Job Status Tracking
CREATE TABLE job_executions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_id BIGINT NOT NULL,
    execution_date DATE NOT NULL,
    expected_filename VARCHAR(255),
    actual_filename VARCHAR(255),
    file_received_at TIMESTAMP NULL,
    status ENUM('PENDING', 'RECEIVED', 'PROCESSING', 'GENERATED', 'DELIVERED', 'COMPLETED', 'ERROR', 'CANCELLED') DEFAULT 'PENDING',
    current_stage VARCHAR(100),
    error_message TEXT,
    metadata JSON,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (job_id) REFERENCES jobs(id),
    UNIQUE KEY unique_job_execution (job_id, execution_date)
);

-- Status History for Audit Trail
CREATE TABLE status_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_execution_id BIGINT NOT NULL,
    from_status VARCHAR(50),
    to_status VARCHAR(50) NOT NULL,
    stage VARCHAR(100),
    notes TEXT,
    changed_by VARCHAR(100),
    changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (job_execution_id) REFERENCES job_executions(id)
);

-- Insert Sample Service Levels
INSERT INTO service_levels (name, description, sla_hours) VALUES
('Standard', 'Standard turnaround time', 48),
('Express', 'Expedited processing', 24),
('Rush', 'Priority rush service', 12),
('Same Day', 'Same day delivery', 8);

-- Create Indexes for Performance
CREATE INDEX idx_job_executions_date ON job_executions(execution_date);
CREATE INDEX idx_job_executions_status ON job_executions(status);
CREATE INDEX idx_jobs_customer ON jobs(customer_id);
CREATE INDEX idx_jobs_active ON jobs(active);
CREATE INDEX idx_customers_code ON customers(code);