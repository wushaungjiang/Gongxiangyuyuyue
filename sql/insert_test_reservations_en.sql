-- Insert test reservation data
USE lab_resource_db;

-- Insert multiple reservation records
INSERT INTO t_reservation (user_id, user_name, resource_type, resource_id, resource_name, start_time, end_time, purpose, status, create_time, update_time) VALUES
(5, 'S2024001', '1', 1, 'Lab Room 1', NOW(), DATE_ADD(NOW(), INTERVAL 2 HOUR), 'Course Experiment', '0', NOW(), NOW()),
(4, 'T2024001', '1', 2, 'Lab Room 2', NOW(), DATE_ADD(NOW(), INTERVAL 3 HOUR), 'Teaching Activity', '1', NOW(), NOW()),
(5, 'S2024001', '2', 1, 'Microscope', NOW(), DATE_ADD(NOW(), INTERVAL 4 HOUR), 'Research', '0', NOW(), NOW()),
(3, 'labmanager', '1', 3, 'Lab Room 3', NOW(), DATE_ADD(NOW(), INTERVAL 5 HOUR), 'Lab Management', '2', NOW(), NOW());

-- Query results
SELECT COUNT(*) as total_reservations FROM t_reservation;
SELECT * FROM t_reservation;