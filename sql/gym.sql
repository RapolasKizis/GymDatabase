CREATE TABLE ClassType (
    class_type_id       INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name                VARCHAR(80) NOT NULL UNIQUE,
    description         TEXT
);

CREATE TABLE Member (
    member_id           INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    first_name          VARCHAR(80) NOT NULL,
    last_name           VARCHAR(80) NOT NULL,
    birth_date          DATE NOT NULL CHECK (birth_date <= CURRENT_DATE),
    street              VARCHAR(80),
    city                VARCHAR(80),
    postal_code         VARCHAR(80)
);

CREATE TABLE Trainer (
    trainer_id          INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name                VARCHAR(80) NOT NULL,
    specialisation      TEXT
);

CREATE TABLE Plan (
    plan_id             INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name                VARCHAR(80) NOT NULL UNIQUE,
    price               NUMERIC(9, 2) NOT NULL CHECK (price >= 0),
    duration_days       INT CHECK (duration_days > 0),
    monthly_class_limit INT CHECK (monthly_class_limit > 0)
);

CREATE TABLE Subscription (
    subscription_id     INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    member_id           INT NOT NULL REFERENCES Member(member_id),
    plan_id             INT NOT NULL REFERENCES Plan(plan_id) ON DELETE NO ACTION,
    start_date          DATE NOT NULL DEFAULT CURRENT_DATE,
    end_date            DATE CHECK (end_date >= start_date)
);

CREATE TABLE GroupClass (
    class_id            INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    title               VARCHAR(80) NOT NULL,
    start_time          TIMESTAMP NOT NULL,
    room                VARCHAR(80),
    capacity            INT NOT NULL CHECK(capacity BETWEEN 1 AND 100),
    class_type_id       INT NOT NULL REFERENCES ClassType(class_type_id)
);

CREATE TABLE PersonalSession (
    session_id          INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    start_time          TIMESTAMP NOT NULL,
    duration_minutes    INT NOT NULL DEFAULT 60 CHECK (duration_minutes BETWEEN 15 AND 180),
    trainer_id          INT NOT NULL REFERENCES Trainer(trainer_id)
);

CREATE TABLE MemberEmail (
    member_id           INT NOT NULL REFERENCES Member(member_id) ON DELETE CASCADE,
    email               VARCHAR(80) NOT NULL UNIQUE CHECK (email LIKE '%_@_%._%'),
    PRIMARY KEY (member_id, email)
);

CREATE TABLE MemberPhone (
    member_id           INT NOT NULL REFERENCES Member(member_id) ON DELETE CASCADE,
    phone               VARCHAR(20) NOT NULL,
    PRIMARY KEY (member_id, phone)
);

CREATE TABLE TrainerEmail (
    trainer_id          INT NOT NULL REFERENCES Trainer(trainer_id) ON DELETE CASCADE,
    email               VARCHAR(80) NOT NULL UNIQUE CHECK (email LIKE '%_@_%._%'),
    PRIMARY KEY (trainer_id, email)
);

CREATE TABLE TrainerPhone (
    trainer_id          INT NOT NULL REFERENCES Trainer(trainer_id) ON DELETE CASCADE,
    phone               VARCHAR(20) NOT NULL,
    PRIMARY KEY (trainer_id, phone)
);

CREATE TABLE ClassTrainer (
    class_id            INT NOT NULL REFERENCES GroupClass(class_id) ON DELETE CASCADE,
    trainer_id          INT NOT NULL REFERENCES Trainer(trainer_id) ON DELETE CASCADE,
    PRIMARY KEY (class_id, trainer_id)
);

CREATE TABLE Booking (
    subscription_id     INT NOT NULL REFERENCES Subscription(subscription_id) ON DELETE CASCADE,
    class_id            INT NOT NULL REFERENCES GroupClass(class_id) ON DELETE CASCADE,
    booked_at           TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status              VARCHAR(80) NOT NULL DEFAULT 'booked' CHECK (status IN ('booked', 'cancelled')),
    PRIMARY KEY (subscription_id, class_id)
);

CREATE TABLE Session (
    session_id          INT NOT NULL REFERENCES PersonalSession(session_id) ON DELETE CASCADE,
    member_id           INT NOT NULL REFERENCES Member(member_id) ON DELETE CASCADE,
    PRIMARY KEY (session_id, member_id)
);



CREATE UNIQUE INDEX udx_member ON Member(first_name, last_name, birth_date);
CREATE INDEX idx_booking ON Booking(class_id);



CREATE VIEW ActiveSubscription AS
    SELECT
            m.first_name, 
            m.last_name, 
            p.name AS plan,
            s.start_date,
            s.end_date
        FROM Subscription s
        JOIN Member m ON m.member_id = s.member_id
        JOIN Plan p ON p.plan_id = s.plan_id
        WHERE s.start_date <= CURRENT_DATE
            AND (s.end_date IS NULL OR s.end_date >= CURRENT_DATE);

CREATE VIEW ClassOccupancy AS
    SELECT
            g.class_id,
            g.title,
            g.start_time,
            g.capacity,
            count(b.class_id) AS booked,
            g.capacity - count(b.class_id) AS free_places
        FROM GroupClass g
        LEFT JOIN Booking b ON b.class_id = g.class_id
            AND b.status = 'booked'
        GROUP BY g.class_id
        ORDER BY g.class_id;

CREATE MATERIALIZED VIEW PlanStatistics AS
    SELECT
            p.name,
            p.price,
            count(s.plan_id) AS subscriptions
        FROM Plan p
        LEFT JOIN Subscription s ON p.plan_id = s.plan_id
        GROUP BY p.plan_id
        ORDER BY p.plan_id;



CREATE FUNCTION check_booking_subscription() RETURNS trigger AS $$
    DECLARE
        class_date  DATE;
        sub_start   DATE;
        sub_end     DATE;
    BEGIN
        IF NEW.status = 'booked' THEN
            SELECT start_time::date INTO class_date
                FROM GroupClass WHERE class_id = NEW.class_id;
            SELECT start_date, end_date INTO sub_start, sub_end
                FROM Subscription WHERE subscription_id = NEW.subscription_id;
            IF class_date < sub_start OR (sub_end IS NOT NULL AND class_date > sub_end) THEN
                RAISE EXCEPTION 'Subscription % is not active on %', NEW.subscription_id, class_date;
            END IF;
        END IF;
        RETURN NEW;
    END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_booking_subscription_active
    BEFORE INSERT OR UPDATE ON Booking
    FOR EACH ROW EXECUTE FUNCTION check_booking_subscription();

CREATE FUNCTION check_class_capacity() RETURNS trigger AS $$
    DECLARE
        class_capacity INT;
        booked_count   INT;
    BEGIN
        IF NEW.status = 'booked' THEN
            SELECT capacity INTO class_capacity
                FROM GroupClass WHERE class_id = NEW.class_id;

            SELECT count(*) INTO booked_count
                FROM Booking
                WHERE class_id = NEW.class_id
                  AND status = 'booked'
                  AND NOT (subscription_id = NEW.subscription_id AND class_id = NEW.class_id);

            IF booked_count >= class_capacity THEN
                RAISE EXCEPTION 'Class % is full', NEW.class_id;
            END IF;
        END IF;
        RETURN NEW;
    END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_class_capacity_full
    BEFORE INSERT OR UPDATE ON Booking
    FOR EACH ROW EXECUTE FUNCTION check_class_capacity();