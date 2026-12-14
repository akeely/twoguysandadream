-- Keeper selection works from the finalized roster, so `final_rosters` needs to be keyed like `players_won`.
-- V1.4 converted `players_won` to league IDs but left `final_rosters` on the legacy league name.
ALTER TABLE `final_rosters` ADD `leagueid` INT NULL;
UPDATE `final_rosters` f
  INNER JOIN `leagues` l
    ON f.league = l.name
SET f.leagueid = l.id;
DELETE FROM `final_rosters` WHERE `leagueid` IS NULL OR `playerid` IS NULL;
ALTER TABLE `final_rosters` DROP `league`;
ALTER TABLE `final_rosters` MODIFY `leagueid` INT NOT NULL;

-- De-duplicate the legacy table before it can take a real primary key.
ALTER TABLE `final_rosters` ADD `final_roster_id` INT NOT NULL AUTO_INCREMENT PRIMARY KEY;
DELETE f1 FROM `final_rosters` f1
  INNER JOIN `final_rosters` f2
    ON f1.leagueid = f2.leagueid
   AND f1.playerid = f2.playerid
   AND f1.final_roster_id > f2.final_roster_id;
ALTER TABLE `final_rosters` DROP PRIMARY KEY, DROP COLUMN `final_roster_id`,
  ADD PRIMARY KEY (`leagueid`, `playerid`),
  ADD KEY `final_rosters_team_index` (`leagueid`, `teamid`);

-- Per-league keeper configuration. The legacy tables used league names; these new tables use league IDs so they can
-- be written by the current application without touching the legacy tables still used by the cgi-bin app.
CREATE TABLE `keeper_settings` (
  `leagueid` INT NOT NULL,
  `keeper_increase` DECIMAL(5,3) NOT NULL DEFAULT 1.100 COMMENT 'Multiplier applied to a player cost each keeper year',
  `keepers_locked` BOOLEAN NOT NULL DEFAULT FALSE COMMENT 'Commissioner-wide lock on keeper changes',
  PRIMARY KEY (`leagueid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `keeper_slot_settings` (
  `leagueid` INT NOT NULL,
  `min_years` INT NOT NULL,
  `max_years` INT NOT NULL,
  `num_contracts` INT NOT NULL,
  PRIMARY KEY (`leagueid`, `min_years`, `max_years`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `keeper_fa_prices` (
  `leagueid` INT NOT NULL,
  `position` VARCHAR(8) NOT NULL,
  `price` DECIMAL(6,2) NOT NULL,
  PRIMARY KEY (`leagueid`, `position`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `keeper_contracts` (
  `leagueid` INT NOT NULL,
  `playerid` INT NOT NULL,
  `teamid` INT NOT NULL COMMENT 'The team that owns the contract',
  `contract_type` VARCHAR(1) NOT NULL COMMENT 'The contract slot letter, e.g. A, B, C',
  `total_years` INT NOT NULL,
  `years_left` INT NOT NULL,
  `current_cost` DECIMAL(8,2) NOT NULL,
  `broken` BOOLEAN NOT NULL DEFAULT FALSE,
  `penalty` DECIMAL(8,2) NULL,
  `locked` BOOLEAN NOT NULL DEFAULT FALSE,
  PRIMARY KEY (`leagueid`, `playerid`),
  KEY `keeper_contracts_team_index` (`leagueid`, `teamid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `keeper_tags` (
  `leagueid` INT NOT NULL,
  `playerid` INT NOT NULL,
  `teamid` INT NOT NULL,
  `tag_type` VARCHAR(1) NOT NULL COMMENT 'F for franchise, T for transition',
  `cost` DECIMAL(8,2) NOT NULL,
  `locked` BOOLEAN NOT NULL DEFAULT FALSE,
  `active` BOOLEAN NOT NULL DEFAULT TRUE,
  PRIMARY KEY (`leagueid`, `playerid`),
  KEY `keeper_tags_team_index` (`leagueid`, `teamid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Give every existing league a usable default keeper configuration.
INSERT INTO `keeper_settings` (`leagueid`, `keeper_increase`, `keepers_locked`)
SELECT l.id, 1.100, FALSE
FROM `leagues` l
WHERE NOT EXISTS (SELECT 1 FROM `keeper_settings` s WHERE s.leagueid = l.id);

INSERT INTO `keeper_slot_settings` (`leagueid`, `min_years`, `max_years`, `num_contracts`)
SELECT l.id, 1, 3, 1
FROM `leagues` l
WHERE NOT EXISTS (SELECT 1 FROM `keeper_slot_settings` s
                  WHERE s.leagueid = l.id AND s.min_years = 1 AND s.max_years = 3);

INSERT INTO `keeper_slot_settings` (`leagueid`, `min_years`, `max_years`, `num_contracts`)
SELECT l.id, 1, 2, 2
FROM `leagues` l
WHERE NOT EXISTS (SELECT 1 FROM `keeper_slot_settings` s
                  WHERE s.leagueid = l.id AND s.min_years = 1 AND s.max_years = 2);

INSERT INTO `keeper_fa_prices` (`leagueid`, `position`, `price`)
SELECT l.id, p.position, p.price
FROM `leagues` l
JOIN (
  SELECT 'football' AS sport, 'QB' AS position, 3 AS price
  UNION ALL SELECT 'football', 'RB', 5
  UNION ALL SELECT 'football', 'WR', 5
  UNION ALL SELECT 'football', 'TE', 3
  UNION ALL SELECT 'football', 'K', 1
  UNION ALL SELECT 'football', 'DEF', 1
  UNION ALL SELECT 'baseball', 'C', 3
  UNION ALL SELECT 'baseball', '1B', 5
  UNION ALL SELECT 'baseball', '2B', 5
  UNION ALL SELECT 'baseball', '3B', 5
  UNION ALL SELECT 'baseball', 'SS', 5
  UNION ALL SELECT 'baseball', 'OF', 5
  UNION ALL SELECT 'baseball', 'DH', 3
  UNION ALL SELECT 'baseball', 'SP', 5
  UNION ALL SELECT 'baseball', 'RP', 3
) p ON p.sport = l.sport
WHERE NOT EXISTS (SELECT 1 FROM `keeper_fa_prices` f
                  WHERE f.leagueid = l.id AND f.position = p.position);
