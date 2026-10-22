-- Minimal H2 (MySQL mode) approximation of the schema produced by the Flyway migrations, limited to the columns
-- used by twoguysandadream-queries.xml.

DROP TABLE IF EXISTS leagues;
DROP TABLE IF EXISTS positions;
DROP TABLE IF EXISTS teams;
DROP TABLE IF EXISTS players;
DROP TABLE IF EXISTS auction_players;
DROP TABLE IF EXISTS players_won;

CREATE TABLE leagues (
  id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(50) NOT NULL,
  ownerid INT NOT NULL,
  draft_type VARCHAR(10) NOT NULL DEFAULT 'auction',
  draft_status VARCHAR(10) NOT NULL DEFAULT 'open',
  sport VARCHAR(10) NOT NULL DEFAULT 'baseball',
  salary_cap VARCHAR(5) NOT NULL DEFAULT '',
  auction_length DOUBLE NOT NULL,
  bid_time_ext DOUBLE NOT NULL,
  bid_time_buff DOUBLE NOT NULL
);

CREATE TABLE positions (
  leagueid INT NOT NULL,
  position VARCHAR(10) NOT NULL
);

CREATE TABLE teams (
  id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  ownerid INT NOT NULL,
  leagueid INT NOT NULL,
  name VARCHAR(50) NOT NULL DEFAULT '',
  num_adds SMALLINT NOT NULL DEFAULT 0,
  money_plusminus FLOAT NOT NULL DEFAULT 0
);

CREATE TABLE players (
  playerid INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(60) NOT NULL DEFAULT '',
  sport VARCHAR(10) NOT NULL DEFAULT 'baseball',
  position VARCHAR(15) NOT NULL DEFAULT '',
  team VARCHAR(6) NOT NULL DEFAULT '',
  `rank` INT NOT NULL DEFAULT 0,
  active INT NOT NULL DEFAULT 1
);

CREATE TABLE auction_players (
  playerid INT NOT NULL,
  price VARCHAR(5) NOT NULL DEFAULT '',
  time VARCHAR(20) NOT NULL DEFAULT '',
  rfa_override VARCHAR(4) NOT NULL DEFAULT 'NA',
  teamid INT NULL,
  leagueid INT NOT NULL,
  PRIMARY KEY (leagueid, playerid)
);

CREATE TABLE players_won (
  playerid INT NOT NULL,
  price FLOAT NOT NULL DEFAULT 0,
  time VARCHAR(16) NOT NULL DEFAULT '',
  teamid INT NULL,
  leagueid INT NOT NULL,
  PRIMARY KEY (leagueid, playerid)
);
