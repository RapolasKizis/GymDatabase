DROP TRIGGER trg_class_capacity_full ON Booking;
DROP TRIGGER trg_booking_subscription_active ON Booking;
DROP FUNCTION check_class_capacity();
DROP FUNCTION check_booking_subscription();

DROP MATERIALIZED VIEW PlanStatistics;
DROP VIEW ClassOccupancy;
DROP VIEW ActiveSubscription;

DROP INDEX idx_booking;
DROP INDEX udx_member;

DROP TABLE Session;
DROP TABLE Booking;
DROP TABLE ClassTrainer;
DROP TABLE TrainerPhone;
DROP TABLE TrainerEmail;
DROP TABLE MemberPhone;
DROP TABLE MemberEmail;
DROP TABLE PersonalSession;
DROP TABLE GroupClass;
DROP TABLE Subscription;
DROP TABLE Plan;
DROP TABLE Trainer;
DROP TABLE Member;
DROP TABLE ClassType;