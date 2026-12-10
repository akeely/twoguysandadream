-- Administrators can access the admin tools. Everyone else defaults to a normal user.
ALTER TABLE `passwd` ADD `is_admin` BOOLEAN NOT NULL DEFAULT FALSE;
