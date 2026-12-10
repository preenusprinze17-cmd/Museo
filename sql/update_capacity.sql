-- update_capacity.sql : removes the old "capacity must be 20 to 30" rule from the shows table.
-- The allowed range is now set in src/util/Limits.java.
-- Run these in the MySQL Command Line Client, ONE BLOCK AT A TIME.

USE museo;

-- Block 1: find the name of the rule (look for the row that contains the word "between")
SELECT CONSTRAINT_NAME, CHECK_CLAUSE
FROM information_schema.CHECK_CONSTRAINTS
WHERE CONSTRAINT_SCHEMA = 'museo';

-- Block 2: delete that rule. Replace shows_chk_1 with the name you saw in Block 1.
-- ALTER TABLE shows DROP CHECK shows_chk_1;

-- Block 3 (optional): a simple safety rule instead
-- ALTER TABLE shows ADD CONSTRAINT chk_capacity_positive CHECK (capacity > 0);
