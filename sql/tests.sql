INSERT INTO Plan (name, price) VALUES ('Broken', -5);
INSERT INTO Plan (name, price, duration_days) VALUES ('Zero', 10, 0);
INSERT INTO Plan (name, price, monthly_class_limit) VALUES ('NoClasses', 10, 0);
INSERT INTO Plan (name, price) VALUES ('Basic', 10);
INSERT INTO Plan (name, price) VALUES (NULL, 10);
INSERT INTO Plan (plan_id, name, price) VALUES (100, 'Manual', 10);

INSERT INTO Member (first_name, last_name, birth_date) VALUES ('Future', 'Person', '2999-01-01');
INSERT INTO Member (first_name, last_name, birth_date) VALUES (NULL, 'Nameless', '2000-01-01');

INSERT INTO Subscription (member_id, plan_id, start_date, end_date) VALUES (1, 1, '2026-12-10', '2026-12-01');
INSERT INTO Subscription (member_id, plan_id) VALUES (999, 1);
INSERT INTO Subscription (member_id, plan_id) VALUES (1, 999);

INSERT INTO GroupClass (title, start_time, capacity, class_type_id) VALUES ('Empty', '2026-12-20 10:00', 0, 1);
INSERT INTO GroupClass (title, start_time, capacity, class_type_id) VALUES ('Stadium', '2026-12-20 10:00', 101, 1);
INSERT INTO PersonalSession (start_time, duration_minutes, trainer_id) VALUES ('2026-12-20 10:00', 10, 1);

INSERT INTO MemberEmail (member_id, email) VALUES (2, 'not-an-email');
INSERT INTO MemberEmail (member_id, email) VALUES (2, 'mantas.kazlauskas@example.com');

INSERT INTO Booking (subscription_id, class_id, status) VALUES (4, 1, 'maybe');
INSERT INTO Booking (subscription_id, class_id) VALUES (1, 1);

DELETE FROM Member WHERE member_id = 1;

BEGIN;
INSERT INTO Subscription (member_id, plan_id) VALUES (4, 2) RETURNING *;
INSERT INTO Booking (subscription_id, class_id) VALUES (5, 4) RETURNING *;
INSERT INTO PersonalSession (start_time, trainer_id) VALUES ('2026-12-20 10:00', 1) RETURNING *;
ROLLBACK;

BEGIN;
DELETE FROM GroupClass WHERE class_id = 7;
SELECT (SELECT count(*) FROM Booking WHERE class_id = 7) AS bookings_left, (SELECT count(*) FROM ClassTrainer WHERE class_id = 7) AS trainers_left;
ROLLBACK;

SELECT indexname, indexdef FROM pg_indexes WHERE schemaname = 'raki1805' AND indexname IN ('udx_member', 'idx_booking');

INSERT INTO Member (first_name, last_name, birth_date, street, city, postal_code) VALUES ('Mantas', 'Kazlauskas', '1998-03-14', 'Gedimino pr. 12', 'Vilnius', 'LT-01103');

BEGIN;
INSERT INTO Member (first_name, last_name, birth_date) VALUES ('Mantas', 'Kazlauskas', '1998-03-15') RETURNING *;
ROLLBACK;

SELECT * FROM ActiveSubscription;
SELECT * FROM ClassOccupancy;
SELECT * FROM PlanStatistics;

BEGIN;
INSERT INTO Subscription (member_id, plan_id) VALUES (4, 2);
SELECT * FROM PlanStatistics;
REFRESH MATERIALIZED VIEW PlanStatistics;
SELECT * FROM PlanStatistics;
ROLLBACK;

INSERT INTO Booking (subscription_id, class_id) VALUES (4, 1);
INSERT INTO Booking (subscription_id, class_id) VALUES (1, 7);

BEGIN;
UPDATE Booking SET status = 'cancelled' WHERE subscription_id = 3 AND class_id = 7 RETURNING *;
ROLLBACK;

INSERT INTO Booking (subscription_id, class_id) VALUES (1, 3);

BEGIN;
UPDATE Booking SET status = 'cancelled' WHERE subscription_id = 2 AND class_id = 3;
INSERT INTO Booking (subscription_id, class_id) VALUES (1, 3);
SELECT * FROM ClassOccupancy WHERE class_id = 3;
ROLLBACK;

BEGIN;
UPDATE Booking SET status = 'cancelled' WHERE subscription_id = 2 AND class_id = 3;
INSERT INTO Booking (subscription_id, class_id) VALUES (1, 3);
UPDATE Booking SET status = 'booked' WHERE subscription_id = 2 AND class_id = 3;
ROLLBACK;

UPDATE Booking SET class_id = 7 WHERE subscription_id = 1 AND class_id = 5;
