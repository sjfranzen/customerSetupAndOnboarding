-- Service Levels
INSERT INTO service_levels (name, description, sla_hours, active) VALUES
  ('Standard', 'Standard 24-hour processing', 24, true),
  ('Express', 'Express 8-hour processing', 8, true),
  ('Overnight', 'Overnight 12-hour processing', 12, true);

-- Customers
INSERT INTO customers (name, code, contact_email, contact_phone, active, created_at, updated_at) VALUES
  ('Acme Corporation', 'ACME', 'contact@acme.com', '555-1001', true, NOW(), NOW()),
  ('Globex Industries', 'GLOB', 'ops@globex.com', '555-1002', true, NOW(), NOW()),
  ('Initech LLC', 'INIT', 'print@initech.com', '555-1003', true, NOW(), NOW());

-- Jobs
INSERT INTO jobs (customer_id, job_name, job_code, service_level_id, file_name_pattern, file_frequency, expected_time, active, created_at, updated_at) VALUES
  (1, 'Monthly Statement', 'ACME-STMT', 1, '{customer}_statement_{date}.pdf', 'DAILY', '09:00:00', true, NOW(), NOW()),
  (1, 'Weekly Report', 'ACME-RPT', 2, '{customer}_report_{date}.pdf', 'WEEKLY', '08:00:00', true, NOW(), NOW()),
  (2, 'Invoice Run', 'GLOB-INV', 2, '{customer}_invoice_{date}.pdf', 'DAILY', '07:00:00', true, NOW(), NOW()),
  (3, 'Payroll Output', 'INIT-PAY', 3, '{customer}_payroll_{date}.pdf', 'WEEKLY', '06:00:00', true, NOW(), NOW());
