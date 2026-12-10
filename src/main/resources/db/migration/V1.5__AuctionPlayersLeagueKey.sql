-- V1.4 dropped the league column from auction_players, which also removed it from the primary key, leaving the key as
-- (playerid) alone. A player could then only be up for auction in one league at a time. Key on the league and player,
-- as V1.4 did for players_won.
ALTER TABLE `auction_players` DROP PRIMARY KEY, ADD PRIMARY KEY (`leagueid`, `playerid`);
