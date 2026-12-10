-- Users are identified by the email address they log in with, which can be longer than 30 characters. Widen the
-- column to the maximum length of an email address, keeping its existing character set and collation.
ALTER TABLE `passwd` MODIFY `email` VARCHAR(254) CHARACTER SET latin1 COLLATE latin1_general_cs DEFAULT NULL;
