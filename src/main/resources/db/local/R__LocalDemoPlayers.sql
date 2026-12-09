-- Demo players for local development. Only runs when `classpath:db/local` is enabled (local profile).
-- Guarded so it only seeds when the players table is empty.
INSERT INTO players (name, sport, position, team, `rank`, active, yahooid)
SELECT * FROM (
  SELECT 'Oscar Shaw' AS name, 'football' AS sport, 'RB' AS position, 'ARI' AS team, 1 AS `rank`, 1 AS active, 100001 AS yahooid
  UNION ALL
  SELECT 'Hunter Griffin' AS name, 'football' AS sport, 'DEF' AS position, 'ATL' AS team, 2 AS `rank`, 1 AS active, 100002 AS yahooid
  UNION ALL
  SELECT 'Logan Graham' AS name, 'football' AS sport, 'WR' AS position, 'BAL' AS team, 3 AS `rank`, 1 AS active, 100003 AS yahooid
  UNION ALL
  SELECT 'Knox Foster' AS name, 'football' AS sport, 'DEF' AS position, 'BUF' AS team, 4 AS `rank`, 1 AS active, 100004 AS yahooid
  UNION ALL
  SELECT 'Alex Ramsey' AS name, 'football' AS sport, 'WR' AS position, 'CAR' AS team, 5 AS `rank`, 1 AS active, 100005 AS yahooid
  UNION ALL
  SELECT 'Quinn Ingram' AS name, 'football' AS sport, 'TE' AS position, 'CHI' AS team, 6 AS `rank`, 1 AS active, 100006 AS yahooid
  UNION ALL
  SELECT 'Uri Kemp' AS name, 'football' AS sport, 'QB' AS position, 'CIN' AS team, 7 AS `rank`, 1 AS active, 100007 AS yahooid
  UNION ALL
  SELECT 'Beau Graham' AS name, 'football' AS sport, 'QB' AS position, 'CLE' AS team, 8 AS `rank`, 1 AS active, 100008 AS yahooid
  UNION ALL
  SELECT 'Caleb Baker' AS name, 'football' AS sport, 'RB' AS position, 'DAL' AS team, 9 AS `rank`, 1 AS active, 100009 AS yahooid
  UNION ALL
  SELECT 'Owen Jensen' AS name, 'football' AS sport, 'RB' AS position, 'DEN' AS team, 10 AS `rank`, 1 AS active, 100010 AS yahooid
  UNION ALL
  SELECT 'Tate Frost' AS name, 'football' AS sport, 'TE' AS position, 'DET' AS team, 11 AS `rank`, 1 AS active, 100011 AS yahooid
  UNION ALL
  SELECT 'Evan York' AS name, 'football' AS sport, 'DEF' AS position, 'GB' AS team, 12 AS `rank`, 1 AS active, 100012 AS yahooid
  UNION ALL
  SELECT 'Gavin Hale' AS name, 'football' AS sport, 'TE' AS position, 'HOU' AS team, 13 AS `rank`, 1 AS active, 100013 AS yahooid
  UNION ALL
  SELECT 'Sawyer Holt' AS name, 'football' AS sport, 'WR' AS position, 'IND' AS team, 14 AS `rank`, 1 AS active, 100014 AS yahooid
  UNION ALL
  SELECT 'Quinn Foster' AS name, 'football' AS sport, 'K' AS position, 'JAX' AS team, 15 AS `rank`, 1 AS active, 100015 AS yahooid
  UNION ALL
  SELECT 'Orion Walsh' AS name, 'football' AS sport, 'DEF' AS position, 'KC' AS team, 16 AS `rank`, 1 AS active, 100016 AS yahooid
  UNION ALL
  SELECT 'Finn Vega' AS name, 'football' AS sport, 'RB' AS position, 'LV' AS team, 17 AS `rank`, 1 AS active, 100017 AS yahooid
  UNION ALL
  SELECT 'Brooks Gibbs' AS name, 'football' AS sport, 'TE' AS position, 'LAC' AS team, 18 AS `rank`, 1 AS active, 100018 AS yahooid
  UNION ALL
  SELECT 'Noah Vega' AS name, 'football' AS sport, 'RB' AS position, 'LAR' AS team, 19 AS `rank`, 1 AS active, 100019 AS yahooid
  UNION ALL
  SELECT 'Caleb Drake' AS name, 'football' AS sport, 'QB' AS position, 'MIA' AS team, 20 AS `rank`, 1 AS active, 100020 AS yahooid
  UNION ALL
  SELECT 'Leo Turner' AS name, 'football' AS sport, 'K' AS position, 'MIN' AS team, 21 AS `rank`, 1 AS active, 100021 AS yahooid
  UNION ALL
  SELECT 'Flynn Underwood' AS name, 'football' AS sport, 'QB' AS position, 'NE' AS team, 22 AS `rank`, 1 AS active, 100022 AS yahooid
  UNION ALL
  SELECT 'Wyatt Drake' AS name, 'football' AS sport, 'RB' AS position, 'NO' AS team, 23 AS `rank`, 1 AS active, 100023 AS yahooid
  UNION ALL
  SELECT 'Drew Walker' AS name, 'football' AS sport, 'TE' AS position, 'NYG' AS team, 24 AS `rank`, 1 AS active, 100024 AS yahooid
  UNION ALL
  SELECT 'Shane Drake' AS name, 'football' AS sport, 'DEF' AS position, 'NYJ' AS team, 25 AS `rank`, 1 AS active, 100025 AS yahooid
  UNION ALL
  SELECT 'Gray Jacobs' AS name, 'football' AS sport, 'K' AS position, 'PHI' AS team, 26 AS `rank`, 1 AS active, 100026 AS yahooid
  UNION ALL
  SELECT 'Uri Nelson' AS name, 'football' AS sport, 'RB' AS position, 'PIT' AS team, 27 AS `rank`, 1 AS active, 100027 AS yahooid
  UNION ALL
  SELECT 'York Ellis' AS name, 'football' AS sport, 'WR' AS position, 'SF' AS team, 28 AS `rank`, 1 AS active, 100028 AS yahooid
  UNION ALL
  SELECT 'Kyle Dalton' AS name, 'football' AS sport, 'QB' AS position, 'SEA' AS team, 29 AS `rank`, 1 AS active, 100029 AS yahooid
  UNION ALL
  SELECT 'Avery Marsh' AS name, 'football' AS sport, 'DEF' AS position, 'TB' AS team, 30 AS `rank`, 1 AS active, 100030 AS yahooid
  UNION ALL
  SELECT 'Utah Ortega' AS name, 'football' AS sport, 'RB' AS position, 'TEN' AS team, 31 AS `rank`, 1 AS active, 100031 AS yahooid
  UNION ALL
  SELECT 'Emery Dalton' AS name, 'football' AS sport, 'TE' AS position, 'WAS' AS team, 32 AS `rank`, 1 AS active, 100032 AS yahooid
  UNION ALL
  SELECT 'Drew Zimmer' AS name, 'football' AS sport, 'QB' AS position, 'ARI' AS team, 33 AS `rank`, 1 AS active, 100033 AS yahooid
  UNION ALL
  SELECT 'Brett Ramsey' AS name, 'football' AS sport, 'RB' AS position, 'ATL' AS team, 34 AS `rank`, 1 AS active, 100034 AS yahooid
  UNION ALL
  SELECT 'Knox Irwin' AS name, 'football' AS sport, 'K' AS position, 'BAL' AS team, 35 AS `rank`, 1 AS active, 100035 AS yahooid
  UNION ALL
  SELECT 'Knox Tucker' AS name, 'football' AS sport, 'RB' AS position, 'BUF' AS team, 36 AS `rank`, 1 AS active, 100036 AS yahooid
  UNION ALL
  SELECT 'Preston Cross' AS name, 'football' AS sport, 'RB' AS position, 'CAR' AS team, 37 AS `rank`, 1 AS active, 100037 AS yahooid
  UNION ALL
  SELECT 'Tyler Ramsey' AS name, 'football' AS sport, 'DEF' AS position, 'CHI' AS team, 38 AS `rank`, 1 AS active, 100038 AS yahooid
  UNION ALL
  SELECT 'Drew Owens' AS name, 'football' AS sport, 'RB' AS position, 'CIN' AS team, 39 AS `rank`, 1 AS active, 100039 AS yahooid
  UNION ALL
  SELECT 'Indy Walker' AS name, 'football' AS sport, 'DEF' AS position, 'CLE' AS team, 40 AS `rank`, 1 AS active, 100040 AS yahooid
  UNION ALL
  SELECT 'Gavin Ingram' AS name, 'football' AS sport, 'DEF' AS position, 'DAL' AS team, 41 AS `rank`, 1 AS active, 100041 AS yahooid
  UNION ALL
  SELECT 'Evan Nelson' AS name, 'football' AS sport, 'RB' AS position, 'DEN' AS team, 42 AS `rank`, 1 AS active, 100042 AS yahooid
  UNION ALL
  SELECT 'Isaac Holt' AS name, 'football' AS sport, 'QB' AS position, 'DET' AS team, 43 AS `rank`, 1 AS active, 100043 AS yahooid
  UNION ALL
  SELECT 'Utah Pierce' AS name, 'football' AS sport, 'TE' AS position, 'GB' AS team, 44 AS `rank`, 1 AS active, 100044 AS yahooid
  UNION ALL
  SELECT 'Felix Sharp' AS name, 'football' AS sport, 'K' AS position, 'HOU' AS team, 45 AS `rank`, 1 AS active, 100045 AS yahooid
  UNION ALL
  SELECT 'Preston Owens' AS name, 'football' AS sport, 'RB' AS position, 'IND' AS team, 46 AS `rank`, 1 AS active, 100046 AS yahooid
  UNION ALL
  SELECT 'Zeke Lowe' AS name, 'football' AS sport, 'TE' AS position, 'JAX' AS team, 47 AS `rank`, 1 AS active, 100047 AS yahooid
  UNION ALL
  SELECT 'Zane Harris' AS name, 'football' AS sport, 'WR' AS position, 'KC' AS team, 48 AS `rank`, 1 AS active, 100048 AS yahooid
  UNION ALL
  SELECT 'Finn Holt' AS name, 'football' AS sport, 'WR' AS position, 'LV' AS team, 49 AS `rank`, 1 AS active, 100049 AS yahooid
  UNION ALL
  SELECT 'Alex Barrett' AS name, 'football' AS sport, 'WR' AS position, 'LAC' AS team, 50 AS `rank`, 1 AS active, 100050 AS yahooid
  UNION ALL
  SELECT 'Tyler Abbott' AS name, 'football' AS sport, 'WR' AS position, 'LAR' AS team, 51 AS `rank`, 1 AS active, 100051 AS yahooid
  UNION ALL
  SELECT 'Wade Holt' AS name, 'football' AS sport, 'WR' AS position, 'MIA' AS team, 52 AS `rank`, 1 AS active, 100052 AS yahooid
  UNION ALL
  SELECT 'Ian Ramsey' AS name, 'football' AS sport, 'WR' AS position, 'MIN' AS team, 53 AS `rank`, 1 AS active, 100053 AS yahooid
  UNION ALL
  SELECT 'Leo Pierce' AS name, 'football' AS sport, 'K' AS position, 'NE' AS team, 54 AS `rank`, 1 AS active, 100054 AS yahooid
  UNION ALL
  SELECT 'Parker Nash' AS name, 'football' AS sport, 'RB' AS position, 'NO' AS team, 55 AS `rank`, 1 AS active, 100055 AS yahooid
  UNION ALL
  SELECT 'Oscar Ortega' AS name, 'football' AS sport, 'QB' AS position, 'NYG' AS team, 56 AS `rank`, 1 AS active, 100056 AS yahooid
  UNION ALL
  SELECT 'Chase Quinn' AS name, 'football' AS sport, 'K' AS position, 'NYJ' AS team, 57 AS `rank`, 1 AS active, 100057 AS yahooid
  UNION ALL
  SELECT 'Brett Morris' AS name, 'football' AS sport, 'DEF' AS position, 'PHI' AS team, 58 AS `rank`, 1 AS active, 100058 AS yahooid
  UNION ALL
  SELECT 'Beau Quincy' AS name, 'football' AS sport, 'QB' AS position, 'PIT' AS team, 59 AS `rank`, 1 AS active, 100059 AS yahooid
  UNION ALL
  SELECT 'Zane Ford' AS name, 'football' AS sport, 'WR' AS position, 'SF' AS team, 60 AS `rank`, 1 AS active, 100060 AS yahooid
  UNION ALL
  SELECT 'York Walker' AS name, 'football' AS sport, 'WR' AS position, 'SEA' AS team, 61 AS `rank`, 1 AS active, 100061 AS yahooid
  UNION ALL
  SELECT 'Kurt Jennings' AS name, 'football' AS sport, 'RB' AS position, 'TB' AS team, 62 AS `rank`, 1 AS active, 100062 AS yahooid
  UNION ALL
  SELECT 'Nico Cross' AS name, 'football' AS sport, 'K' AS position, 'TEN' AS team, 63 AS `rank`, 1 AS active, 100063 AS yahooid
  UNION ALL
  SELECT 'Beau Adams' AS name, 'football' AS sport, 'DEF' AS position, 'WAS' AS team, 64 AS `rank`, 1 AS active, 100064 AS yahooid
  UNION ALL
  SELECT 'Nico Long' AS name, 'football' AS sport, 'TE' AS position, 'ARI' AS team, 65 AS `rank`, 1 AS active, 100065 AS yahooid
  UNION ALL
  SELECT 'Brooks Holt' AS name, 'football' AS sport, 'WR' AS position, 'ATL' AS team, 66 AS `rank`, 1 AS active, 100066 AS yahooid
  UNION ALL
  SELECT 'Gavin Sharp' AS name, 'football' AS sport, 'WR' AS position, 'BAL' AS team, 67 AS `rank`, 1 AS active, 100067 AS yahooid
  UNION ALL
  SELECT 'Rowan Nolan' AS name, 'football' AS sport, 'QB' AS position, 'BUF' AS team, 68 AS `rank`, 1 AS active, 100068 AS yahooid
  UNION ALL
  SELECT 'Grant Kemp' AS name, 'football' AS sport, 'QB' AS position, 'CAR' AS team, 69 AS `rank`, 1 AS active, 100069 AS yahooid
  UNION ALL
  SELECT 'Cole Wells' AS name, 'football' AS sport, 'DEF' AS position, 'CHI' AS team, 70 AS `rank`, 1 AS active, 100070 AS yahooid
  UNION ALL
  SELECT 'Kyle Voss' AS name, 'football' AS sport, 'K' AS position, 'CIN' AS team, 71 AS `rank`, 1 AS active, 100071 AS yahooid
  UNION ALL
  SELECT 'Kai Long' AS name, 'football' AS sport, 'DEF' AS position, 'CLE' AS team, 72 AS `rank`, 1 AS active, 100072 AS yahooid
  UNION ALL
  SELECT 'Preston Watts' AS name, 'football' AS sport, 'RB' AS position, 'DAL' AS team, 73 AS `rank`, 1 AS active, 100073 AS yahooid
  UNION ALL
  SELECT 'Shane Lawson' AS name, 'football' AS sport, 'WR' AS position, 'DEN' AS team, 74 AS `rank`, 1 AS active, 100074 AS yahooid
  UNION ALL
  SELECT 'Flynn Ortega' AS name, 'football' AS sport, 'DEF' AS position, 'DET' AS team, 75 AS `rank`, 1 AS active, 100075 AS yahooid
  UNION ALL
  SELECT 'Dakota Abbott' AS name, 'football' AS sport, 'RB' AS position, 'GB' AS team, 76 AS `rank`, 1 AS active, 100076 AS yahooid
  UNION ALL
  SELECT 'Sawyer Dixon' AS name, 'football' AS sport, 'WR' AS position, 'HOU' AS team, 77 AS `rank`, 1 AS active, 100077 AS yahooid
  UNION ALL
  SELECT 'Finn Gibbs' AS name, 'football' AS sport, 'WR' AS position, 'IND' AS team, 78 AS `rank`, 1 AS active, 100078 AS yahooid
  UNION ALL
  SELECT 'Kyle Warner' AS name, 'football' AS sport, 'RB' AS position, 'JAX' AS team, 79 AS `rank`, 1 AS active, 100079 AS yahooid
  UNION ALL
  SELECT 'Jace Marsh' AS name, 'football' AS sport, 'DEF' AS position, 'KC' AS team, 80 AS `rank`, 1 AS active, 100080 AS yahooid
  UNION ALL
  SELECT 'Dane Lowe' AS name, 'football' AS sport, 'WR' AS position, 'LV' AS team, 81 AS `rank`, 1 AS active, 100081 AS yahooid
  UNION ALL
  SELECT 'Zane Archer' AS name, 'football' AS sport, 'WR' AS position, 'LAC' AS team, 82 AS `rank`, 1 AS active, 100082 AS yahooid
  UNION ALL
  SELECT 'Nate Cross' AS name, 'football' AS sport, 'WR' AS position, 'LAR' AS team, 83 AS `rank`, 1 AS active, 100083 AS yahooid
  UNION ALL
  SELECT 'Gray Sutton' AS name, 'football' AS sport, 'TE' AS position, 'MIA' AS team, 84 AS `rank`, 1 AS active, 100084 AS yahooid
  UNION ALL
  SELECT 'Alex Nelson' AS name, 'football' AS sport, 'TE' AS position, 'MIN' AS team, 85 AS `rank`, 1 AS active, 100085 AS yahooid
  UNION ALL
  SELECT 'Eli Dalton' AS name, 'football' AS sport, 'RB' AS position, 'NE' AS team, 86 AS `rank`, 1 AS active, 100086 AS yahooid
  UNION ALL
  SELECT 'Wyatt Barrett' AS name, 'football' AS sport, 'QB' AS position, 'NO' AS team, 87 AS `rank`, 1 AS active, 100087 AS yahooid
  UNION ALL
  SELECT 'Jake Griffin' AS name, 'football' AS sport, 'TE' AS position, 'NYG' AS team, 88 AS `rank`, 1 AS active, 100088 AS yahooid
  UNION ALL
  SELECT 'Caleb Gibbs' AS name, 'football' AS sport, 'TE' AS position, 'NYJ' AS team, 89 AS `rank`, 1 AS active, 100089 AS yahooid
  UNION ALL
  SELECT 'Parker Marsh' AS name, 'football' AS sport, 'DEF' AS position, 'PHI' AS team, 90 AS `rank`, 1 AS active, 100090 AS yahooid
  UNION ALL
  SELECT 'Reed Nolan' AS name, 'football' AS sport, 'RB' AS position, 'PIT' AS team, 91 AS `rank`, 1 AS active, 100091 AS yahooid
  UNION ALL
  SELECT 'Seth Hardy' AS name, 'football' AS sport, 'WR' AS position, 'SF' AS team, 92 AS `rank`, 1 AS active, 100092 AS yahooid
  UNION ALL
  SELECT 'Isaac Pierce' AS name, 'football' AS sport, 'K' AS position, 'SEA' AS team, 93 AS `rank`, 1 AS active, 100093 AS yahooid
  UNION ALL
  SELECT 'Grant Warner' AS name, 'football' AS sport, 'WR' AS position, 'TB' AS team, 94 AS `rank`, 1 AS active, 100094 AS yahooid
  UNION ALL
  SELECT 'Oscar Graham' AS name, 'football' AS sport, 'K' AS position, 'TEN' AS team, 95 AS `rank`, 1 AS active, 100095 AS yahooid
  UNION ALL
  SELECT 'Beau Lane' AS name, 'football' AS sport, 'WR' AS position, 'WAS' AS team, 96 AS `rank`, 1 AS active, 100096 AS yahooid
  UNION ALL
  SELECT 'Uri Parks' AS name, 'football' AS sport, 'RB' AS position, 'ARI' AS team, 97 AS `rank`, 1 AS active, 100097 AS yahooid
  UNION ALL
  SELECT 'Hank Ingram' AS name, 'football' AS sport, 'DEF' AS position, 'ATL' AS team, 98 AS `rank`, 1 AS active, 100098 AS yahooid
  UNION ALL
  SELECT 'Gray Knight' AS name, 'football' AS sport, 'WR' AS position, 'BAL' AS team, 99 AS `rank`, 1 AS active, 100099 AS yahooid
  UNION ALL
  SELECT 'Reid Shaw' AS name, 'football' AS sport, 'RB' AS position, 'BUF' AS team, 100 AS `rank`, 1 AS active, 100100 AS yahooid
  UNION ALL
  SELECT 'Micah Fleming' AS name, 'football' AS sport, 'DEF' AS position, 'CAR' AS team, 101 AS `rank`, 1 AS active, 100101 AS yahooid
  UNION ALL
  SELECT 'Knox Kemp' AS name, 'football' AS sport, 'QB' AS position, 'CHI' AS team, 102 AS `rank`, 1 AS active, 100102 AS yahooid
  UNION ALL
  SELECT 'Jace Long' AS name, 'football' AS sport, 'RB' AS position, 'CIN' AS team, 103 AS `rank`, 1 AS active, 100103 AS yahooid
  UNION ALL
  SELECT 'Flynn Jacobs' AS name, 'football' AS sport, 'DEF' AS position, 'CLE' AS team, 104 AS `rank`, 1 AS active, 100104 AS yahooid
  UNION ALL
  SELECT 'Shane Pierce' AS name, 'football' AS sport, 'WR' AS position, 'DAL' AS team, 105 AS `rank`, 1 AS active, 100105 AS yahooid
  UNION ALL
  SELECT 'Zach Keller' AS name, 'football' AS sport, 'WR' AS position, 'DEN' AS team, 106 AS `rank`, 1 AS active, 100106 AS yahooid
  UNION ALL
  SELECT 'Reed Turner' AS name, 'football' AS sport, 'TE' AS position, 'DET' AS team, 107 AS `rank`, 1 AS active, 100107 AS yahooid
  UNION ALL
  SELECT 'Emery Archer' AS name, 'football' AS sport, 'TE' AS position, 'GB' AS team, 108 AS `rank`, 1 AS active, 100108 AS yahooid
  UNION ALL
  SELECT 'Tate Cooper' AS name, 'football' AS sport, 'DEF' AS position, 'HOU' AS team, 109 AS `rank`, 1 AS active, 100109 AS yahooid
  UNION ALL
  SELECT 'Ian Ford' AS name, 'football' AS sport, 'TE' AS position, 'IND' AS team, 110 AS `rank`, 1 AS active, 100110 AS yahooid
  UNION ALL
  SELECT 'Chase Ramsey' AS name, 'football' AS sport, 'DEF' AS position, 'JAX' AS team, 111 AS `rank`, 1 AS active, 100111 AS yahooid
  UNION ALL
  SELECT 'Zach Nolan' AS name, 'football' AS sport, 'TE' AS position, 'KC' AS team, 112 AS `rank`, 1 AS active, 100112 AS yahooid
  UNION ALL
  SELECT 'Dane Hayes' AS name, 'football' AS sport, 'RB' AS position, 'LV' AS team, 113 AS `rank`, 1 AS active, 100113 AS yahooid
  UNION ALL
  SELECT 'Brooks Ford' AS name, 'football' AS sport, 'RB' AS position, 'LAC' AS team, 114 AS `rank`, 1 AS active, 100114 AS yahooid
  UNION ALL
  SELECT 'Zeke Mann' AS name, 'football' AS sport, 'DEF' AS position, 'LAR' AS team, 115 AS `rank`, 1 AS active, 100115 AS yahooid
  UNION ALL
  SELECT 'Casey Lowe' AS name, 'football' AS sport, 'TE' AS position, 'MIA' AS team, 116 AS `rank`, 1 AS active, 100116 AS yahooid
  UNION ALL
  SELECT 'York Rhodes' AS name, 'football' AS sport, 'K' AS position, 'MIN' AS team, 117 AS `rank`, 1 AS active, 100117 AS yahooid
  UNION ALL
  SELECT 'Alex Vega' AS name, 'football' AS sport, 'TE' AS position, 'NE' AS team, 118 AS `rank`, 1 AS active, 100118 AS yahooid
  UNION ALL
  SELECT 'Nico Archer' AS name, 'football' AS sport, 'TE' AS position, 'NO' AS team, 119 AS `rank`, 1 AS active, 100119 AS yahooid
  UNION ALL
  SELECT 'Dane Dunn' AS name, 'football' AS sport, 'QB' AS position, 'NYG' AS team, 120 AS `rank`, 1 AS active, 100120 AS yahooid
  UNION ALL
  SELECT 'Zach Sharp' AS name, 'football' AS sport, 'WR' AS position, 'NYJ' AS team, 121 AS `rank`, 1 AS active, 100121 AS yahooid
  UNION ALL
  SELECT 'Dakota Shaw' AS name, 'football' AS sport, 'WR' AS position, 'PHI' AS team, 122 AS `rank`, 1 AS active, 100122 AS yahooid
  UNION ALL
  SELECT 'Dakota Jacobs' AS name, 'football' AS sport, 'QB' AS position, 'PIT' AS team, 123 AS `rank`, 1 AS active, 100123 AS yahooid
  UNION ALL
  SELECT 'Felix Shaw' AS name, 'football' AS sport, 'WR' AS position, 'SF' AS team, 124 AS `rank`, 1 AS active, 100124 AS yahooid
  UNION ALL
  SELECT 'Drew Archer' AS name, 'football' AS sport, 'K' AS position, 'SEA' AS team, 125 AS `rank`, 1 AS active, 100125 AS yahooid
  UNION ALL
  SELECT 'Troy Cross' AS name, 'football' AS sport, 'WR' AS position, 'TB' AS team, 126 AS `rank`, 1 AS active, 100126 AS yahooid
  UNION ALL
  SELECT 'Vince Nolan' AS name, 'football' AS sport, 'WR' AS position, 'TEN' AS team, 127 AS `rank`, 1 AS active, 100127 AS yahooid
  UNION ALL
  SELECT 'Quinn Watts' AS name, 'football' AS sport, 'RB' AS position, 'WAS' AS team, 128 AS `rank`, 1 AS active, 100128 AS yahooid
  UNION ALL
  SELECT 'Tyler Dixon' AS name, 'football' AS sport, 'RB' AS position, 'ARI' AS team, 129 AS `rank`, 1 AS active, 100129 AS yahooid
  UNION ALL
  SELECT 'Aiden Page' AS name, 'football' AS sport, 'WR' AS position, 'ATL' AS team, 130 AS `rank`, 1 AS active, 100130 AS yahooid
  UNION ALL
  SELECT 'Dylan Dixon' AS name, 'football' AS sport, 'WR' AS position, 'BAL' AS team, 131 AS `rank`, 1 AS active, 100131 AS yahooid
  UNION ALL
  SELECT 'Kai Graham' AS name, 'football' AS sport, 'RB' AS position, 'BUF' AS team, 132 AS `rank`, 1 AS active, 100132 AS yahooid
  UNION ALL
  SELECT 'Xander C Griffin' AS name, 'football' AS sport, 'WR' AS position, 'CAR' AS team, 133 AS `rank`, 1 AS active, 100133 AS yahooid
  UNION ALL
  SELECT 'Indy Zeller' AS name, 'football' AS sport, 'WR' AS position, 'CHI' AS team, 134 AS `rank`, 1 AS active, 100134 AS yahooid
  UNION ALL
  SELECT 'Rowan Cooper' AS name, 'football' AS sport, 'DEF' AS position, 'CIN' AS team, 135 AS `rank`, 1 AS active, 100135 AS yahooid
  UNION ALL
  SELECT 'Ivan Quinn' AS name, 'football' AS sport, 'K' AS position, 'CLE' AS team, 136 AS `rank`, 1 AS active, 100136 AS yahooid
  UNION ALL
  SELECT 'Troy Zeller' AS name, 'football' AS sport, 'RB' AS position, 'DAL' AS team, 137 AS `rank`, 1 AS active, 100137 AS yahooid
  UNION ALL
  SELECT 'Knox Ford' AS name, 'football' AS sport, 'DEF' AS position, 'DEN' AS team, 138 AS `rank`, 1 AS active, 100138 AS yahooid
  UNION ALL
  SELECT 'Hunter Keller' AS name, 'football' AS sport, 'K' AS position, 'DET' AS team, 139 AS `rank`, 1 AS active, 100139 AS yahooid
  UNION ALL
  SELECT 'Kyle Carter' AS name, 'football' AS sport, 'WR' AS position, 'GB' AS team, 140 AS `rank`, 1 AS active, 100140 AS yahooid
  UNION ALL
  SELECT 'Zach Griffin' AS name, 'football' AS sport, 'RB' AS position, 'HOU' AS team, 141 AS `rank`, 1 AS active, 100141 AS yahooid
  UNION ALL
  SELECT 'Utah Dalton' AS name, 'football' AS sport, 'K' AS position, 'IND' AS team, 142 AS `rank`, 1 AS active, 100142 AS yahooid
  UNION ALL
  SELECT 'Ian Foster' AS name, 'football' AS sport, 'QB' AS position, 'JAX' AS team, 143 AS `rank`, 1 AS active, 100143 AS yahooid
  UNION ALL
  SELECT 'Drew Gibbs' AS name, 'football' AS sport, 'RB' AS position, 'KC' AS team, 144 AS `rank`, 1 AS active, 100144 AS yahooid
  UNION ALL
  SELECT 'Avery Carter' AS name, 'football' AS sport, 'WR' AS position, 'LV' AS team, 145 AS `rank`, 1 AS active, 100145 AS yahooid
  UNION ALL
  SELECT 'Flynn P Quincy' AS name, 'football' AS sport, 'WR' AS position, 'LAC' AS team, 146 AS `rank`, 1 AS active, 100146 AS yahooid
  UNION ALL
  SELECT 'Kyle Owens' AS name, 'football' AS sport, 'TE' AS position, 'LAR' AS team, 147 AS `rank`, 1 AS active, 100147 AS yahooid
  UNION ALL
  SELECT 'Dylan Cooper' AS name, 'football' AS sport, 'QB' AS position, 'MIA' AS team, 148 AS `rank`, 1 AS active, 100148 AS yahooid
  UNION ALL
  SELECT 'Jake Harris' AS name, 'football' AS sport, 'WR' AS position, 'MIN' AS team, 149 AS `rank`, 1 AS active, 100149 AS yahooid
  UNION ALL
  SELECT 'Xavi Voss' AS name, 'football' AS sport, 'RB' AS position, 'NE' AS team, 150 AS `rank`, 1 AS active, 100150 AS yahooid
  UNION ALL
  SELECT 'Jett Sharp' AS name, 'football' AS sport, 'TE' AS position, 'NO' AS team, 151 AS `rank`, 1 AS active, 100151 AS yahooid
  UNION ALL
  SELECT 'Owen Underwood' AS name, 'football' AS sport, 'WR' AS position, 'NYG' AS team, 152 AS `rank`, 1 AS active, 100152 AS yahooid
  UNION ALL
  SELECT 'Orion Nelson' AS name, 'football' AS sport, 'QB' AS position, 'NYJ' AS team, 153 AS `rank`, 1 AS active, 100153 AS yahooid
  UNION ALL
  SELECT 'Gavin Dixon' AS name, 'football' AS sport, 'RB' AS position, 'PHI' AS team, 154 AS `rank`, 1 AS active, 100154 AS yahooid
  UNION ALL
  SELECT 'Orion Lowe' AS name, 'football' AS sport, 'WR' AS position, 'PIT' AS team, 155 AS `rank`, 1 AS active, 100155 AS yahooid
  UNION ALL
  SELECT 'York Bennett' AS name, 'football' AS sport, 'WR' AS position, 'SF' AS team, 156 AS `rank`, 1 AS active, 100156 AS yahooid
  UNION ALL
  SELECT 'Avery Jensen' AS name, 'football' AS sport, 'QB' AS position, 'SEA' AS team, 157 AS `rank`, 1 AS active, 100157 AS yahooid
  UNION ALL
  SELECT 'Holden Gibbs' AS name, 'football' AS sport, 'WR' AS position, 'TB' AS team, 158 AS `rank`, 1 AS active, 100158 AS yahooid
  UNION ALL
  SELECT 'Noah Nash' AS name, 'football' AS sport, 'DEF' AS position, 'TEN' AS team, 159 AS `rank`, 1 AS active, 100159 AS yahooid
  UNION ALL
  SELECT 'Isaac Porter' AS name, 'football' AS sport, 'DEF' AS position, 'WAS' AS team, 160 AS `rank`, 1 AS active, 100160 AS yahooid
  UNION ALL
  SELECT 'Dylan Foster' AS name, 'football' AS sport, 'WR' AS position, 'ARI' AS team, 161 AS `rank`, 1 AS active, 100161 AS yahooid
  UNION ALL
  SELECT 'Utah Dunn' AS name, 'football' AS sport, 'DEF' AS position, 'ATL' AS team, 162 AS `rank`, 1 AS active, 100162 AS yahooid
  UNION ALL
  SELECT 'Eli York' AS name, 'football' AS sport, 'RB' AS position, 'BAL' AS team, 163 AS `rank`, 1 AS active, 100163 AS yahooid
  UNION ALL
  SELECT 'Ian Webb' AS name, 'football' AS sport, 'DEF' AS position, 'BUF' AS team, 164 AS `rank`, 1 AS active, 100164 AS yahooid
  UNION ALL
  SELECT 'Troy Baker' AS name, 'football' AS sport, 'WR' AS position, 'CAR' AS team, 165 AS `rank`, 1 AS active, 100165 AS yahooid
  UNION ALL
  SELECT 'Dane Shaw' AS name, 'football' AS sport, 'DEF' AS position, 'CHI' AS team, 166 AS `rank`, 1 AS active, 100166 AS yahooid
  UNION ALL
  SELECT 'Noah Holt' AS name, 'football' AS sport, 'RB' AS position, 'CIN' AS team, 167 AS `rank`, 1 AS active, 100167 AS yahooid
  UNION ALL
  SELECT 'Wade Marsh' AS name, 'football' AS sport, 'QB' AS position, 'CLE' AS team, 168 AS `rank`, 1 AS active, 100168 AS yahooid
  UNION ALL
  SELECT 'Tate Holt' AS name, 'football' AS sport, 'WR' AS position, 'DAL' AS team, 169 AS `rank`, 1 AS active, 100169 AS yahooid
  UNION ALL
  SELECT 'Jude N Warner' AS name, 'football' AS sport, 'K' AS position, 'DEN' AS team, 170 AS `rank`, 1 AS active, 100170 AS yahooid
  UNION ALL
  SELECT 'Tyler Rhodes' AS name, 'football' AS sport, 'WR' AS position, 'DET' AS team, 171 AS `rank`, 1 AS active, 100171 AS yahooid
  UNION ALL
  SELECT 'Jake Holt' AS name, 'football' AS sport, 'RB' AS position, 'GB' AS team, 172 AS `rank`, 1 AS active, 100172 AS yahooid
  UNION ALL
  SELECT 'Holden Jacobs' AS name, 'football' AS sport, 'WR' AS position, 'HOU' AS team, 173 AS `rank`, 1 AS active, 100173 AS yahooid
  UNION ALL
  SELECT 'Rowan Gibbs' AS name, 'football' AS sport, 'DEF' AS position, 'IND' AS team, 174 AS `rank`, 1 AS active, 100174 AS yahooid
  UNION ALL
  SELECT 'Logan Knight' AS name, 'football' AS sport, 'DEF' AS position, 'JAX' AS team, 175 AS `rank`, 1 AS active, 100175 AS yahooid
  UNION ALL
  SELECT 'Hank Gibbs' AS name, 'football' AS sport, 'RB' AS position, 'KC' AS team, 176 AS `rank`, 1 AS active, 100176 AS yahooid
  UNION ALL
  SELECT 'Jake Jennings' AS name, 'football' AS sport, 'TE' AS position, 'LV' AS team, 177 AS `rank`, 1 AS active, 100177 AS yahooid
  UNION ALL
  SELECT 'Kurt Zeller' AS name, 'football' AS sport, 'DEF' AS position, 'LAC' AS team, 178 AS `rank`, 1 AS active, 100178 AS yahooid
  UNION ALL
  SELECT 'Troy Dixon' AS name, 'football' AS sport, 'K' AS position, 'LAR' AS team, 179 AS `rank`, 1 AS active, 100179 AS yahooid
  UNION ALL
  SELECT 'Nate Quinn' AS name, 'football' AS sport, 'TE' AS position, 'MIA' AS team, 180 AS `rank`, 1 AS active, 100180 AS yahooid
  UNION ALL
  SELECT 'Xander Shaw' AS name, 'football' AS sport, 'RB' AS position, 'MIN' AS team, 181 AS `rank`, 1 AS active, 100181 AS yahooid
  UNION ALL
  SELECT 'Cole Vega' AS name, 'football' AS sport, 'RB' AS position, 'NE' AS team, 182 AS `rank`, 1 AS active, 100182 AS yahooid
  UNION ALL
  SELECT 'Indy Stone' AS name, 'football' AS sport, 'QB' AS position, 'NO' AS team, 183 AS `rank`, 1 AS active, 100183 AS yahooid
  UNION ALL
  SELECT 'Knox Reid' AS name, 'football' AS sport, 'QB' AS position, 'NYG' AS team, 184 AS `rank`, 1 AS active, 100184 AS yahooid
  UNION ALL
  SELECT 'Knox Hardy' AS name, 'football' AS sport, 'QB' AS position, 'NYJ' AS team, 185 AS `rank`, 1 AS active, 100185 AS yahooid
  UNION ALL
  SELECT 'Blake Barrett' AS name, 'football' AS sport, 'WR' AS position, 'PHI' AS team, 186 AS `rank`, 1 AS active, 100186 AS yahooid
  UNION ALL
  SELECT 'Zane Keller' AS name, 'football' AS sport, 'K' AS position, 'PIT' AS team, 187 AS `rank`, 1 AS active, 100187 AS yahooid
  UNION ALL
  SELECT 'Flynn Drake' AS name, 'football' AS sport, 'QB' AS position, 'SF' AS team, 188 AS `rank`, 1 AS active, 100188 AS yahooid
  UNION ALL
  SELECT 'Max Hardy' AS name, 'football' AS sport, 'TE' AS position, 'SEA' AS team, 189 AS `rank`, 1 AS active, 100189 AS yahooid
  UNION ALL
  SELECT 'Flynn Parks' AS name, 'football' AS sport, 'DEF' AS position, 'TB' AS team, 190 AS `rank`, 1 AS active, 100190 AS yahooid
  UNION ALL
  SELECT 'Max Lane' AS name, 'football' AS sport, 'RB' AS position, 'TEN' AS team, 191 AS `rank`, 1 AS active, 100191 AS yahooid
  UNION ALL
  SELECT 'Casey Lawson' AS name, 'football' AS sport, 'DEF' AS position, 'WAS' AS team, 192 AS `rank`, 1 AS active, 100192 AS yahooid
  UNION ALL
  SELECT 'Miles Dalton' AS name, 'football' AS sport, 'RB' AS position, 'ARI' AS team, 193 AS `rank`, 1 AS active, 100193 AS yahooid
  UNION ALL
  SELECT 'Brett Gibbs' AS name, 'football' AS sport, 'RB' AS position, 'ATL' AS team, 194 AS `rank`, 1 AS active, 100194 AS yahooid
  UNION ALL
  SELECT 'Orion Mann' AS name, 'football' AS sport, 'RB' AS position, 'BAL' AS team, 195 AS `rank`, 1 AS active, 100195 AS yahooid
  UNION ALL
  SELECT 'Xavi Parks' AS name, 'football' AS sport, 'WR' AS position, 'BUF' AS team, 196 AS `rank`, 1 AS active, 100196 AS yahooid
  UNION ALL
  SELECT 'Beau Coleman' AS name, 'football' AS sport, 'DEF' AS position, 'CAR' AS team, 197 AS `rank`, 1 AS active, 100197 AS yahooid
  UNION ALL
  SELECT 'Utah Graham' AS name, 'football' AS sport, 'QB' AS position, 'CHI' AS team, 198 AS `rank`, 1 AS active, 100198 AS yahooid
  UNION ALL
  SELECT 'Beau Ramsey' AS name, 'football' AS sport, 'RB' AS position, 'CIN' AS team, 199 AS `rank`, 1 AS active, 100199 AS yahooid
  UNION ALL
  SELECT 'Vaughn Marsh' AS name, 'football' AS sport, 'K' AS position, 'CLE' AS team, 200 AS `rank`, 1 AS active, 100200 AS yahooid
  UNION ALL
  SELECT 'Jude Ortega' AS name, 'baseball' AS sport, 'SS' AS position, 'ARI' AS team, 1 AS `rank`, 1 AS active, 200001 AS yahooid
  UNION ALL
  SELECT 'Hunter Easton' AS name, 'baseball' AS sport, 'OF' AS position, 'ATL' AS team, 2 AS `rank`, 1 AS active, 200002 AS yahooid
  UNION ALL
  SELECT 'Parker Zimmer' AS name, 'baseball' AS sport, 'SP' AS position, 'BAL' AS team, 3 AS `rank`, 1 AS active, 200003 AS yahooid
  UNION ALL
  SELECT 'Peyton Porter' AS name, 'baseball' AS sport, 'SP' AS position, 'BOS' AS team, 4 AS `rank`, 1 AS active, 200004 AS yahooid
  UNION ALL
  SELECT 'Tyler Young' AS name, 'baseball' AS sport, 'DH' AS position, 'CHC' AS team, 5 AS `rank`, 1 AS active, 200005 AS yahooid
  UNION ALL
  SELECT 'Zane Cooper' AS name, 'baseball' AS sport, 'OF' AS position, 'CWS' AS team, 6 AS `rank`, 1 AS active, 200006 AS yahooid
  UNION ALL
  SELECT 'Liam Knight' AS name, 'baseball' AS sport, 'SP' AS position, 'CIN' AS team, 7 AS `rank`, 1 AS active, 200007 AS yahooid
  UNION ALL
  SELECT 'Holden Coleman' AS name, 'baseball' AS sport, 'SP' AS position, 'CLE' AS team, 8 AS `rank`, 1 AS active, 200008 AS yahooid
  UNION ALL
  SELECT 'Isaac Long' AS name, 'baseball' AS sport, 'DH' AS position, 'COL' AS team, 9 AS `rank`, 1 AS active, 200009 AS yahooid
  UNION ALL
  SELECT 'Mason Zimmer' AS name, 'baseball' AS sport, 'SS' AS position, 'DET' AS team, 10 AS `rank`, 1 AS active, 200010 AS yahooid
  UNION ALL
  SELECT 'Miles Easton' AS name, 'baseball' AS sport, 'OF' AS position, 'HOU' AS team, 11 AS `rank`, 1 AS active, 200011 AS yahooid
  UNION ALL
  SELECT 'Wade Walker' AS name, 'baseball' AS sport, 'OF' AS position, 'KC' AS team, 12 AS `rank`, 1 AS active, 200012 AS yahooid
  UNION ALL
  SELECT 'Nico Baker' AS name, 'baseball' AS sport, '2B' AS position, 'LAA' AS team, 13 AS `rank`, 1 AS active, 200013 AS yahooid
  UNION ALL
  SELECT 'Tyler Quincy' AS name, 'baseball' AS sport, 'OF' AS position, 'LAD' AS team, 14 AS `rank`, 1 AS active, 200014 AS yahooid
  UNION ALL
  SELECT 'Knox Foster' AS name, 'baseball' AS sport, '1B' AS position, 'MIA' AS team, 15 AS `rank`, 1 AS active, 200015 AS yahooid
  UNION ALL
  SELECT 'Gabe Hale' AS name, 'baseball' AS sport, 'C' AS position, 'MIL' AS team, 16 AS `rank`, 1 AS active, 200016 AS yahooid
  UNION ALL
  SELECT 'Miles Quincy' AS name, 'baseball' AS sport, '2B' AS position, 'MIN' AS team, 17 AS `rank`, 1 AS active, 200017 AS yahooid
  UNION ALL
  SELECT 'Max Nelson' AS name, 'baseball' AS sport, 'SP' AS position, 'NYM' AS team, 18 AS `rank`, 1 AS active, 200018 AS yahooid
  UNION ALL
  SELECT 'Blake Lowe' AS name, 'baseball' AS sport, 'OF' AS position, 'NYY' AS team, 19 AS `rank`, 1 AS active, 200019 AS yahooid
  UNION ALL
  SELECT 'Lane Parks' AS name, 'baseball' AS sport, '3B' AS position, 'OAK' AS team, 20 AS `rank`, 1 AS active, 200020 AS yahooid
  UNION ALL
  SELECT 'Liam Kemp' AS name, 'baseball' AS sport, 'DH' AS position, 'PHI' AS team, 21 AS `rank`, 1 AS active, 200021 AS yahooid
  UNION ALL
  SELECT 'Troy Young' AS name, 'baseball' AS sport, 'SP' AS position, 'PIT' AS team, 22 AS `rank`, 1 AS active, 200022 AS yahooid
  UNION ALL
  SELECT 'Gabe Harris' AS name, 'baseball' AS sport, 'C' AS position, 'SD' AS team, 23 AS `rank`, 1 AS active, 200023 AS yahooid
  UNION ALL
  SELECT 'Liam Owens' AS name, 'baseball' AS sport, 'SS' AS position, 'SF' AS team, 24 AS `rank`, 1 AS active, 200024 AS yahooid
  UNION ALL
  SELECT 'Ian Cross' AS name, 'baseball' AS sport, 'C' AS position, 'SEA' AS team, 25 AS `rank`, 1 AS active, 200025 AS yahooid
  UNION ALL
  SELECT 'Max Jensen' AS name, 'baseball' AS sport, 'SS' AS position, 'STL' AS team, 26 AS `rank`, 1 AS active, 200026 AS yahooid
  UNION ALL
  SELECT 'Eric Griffin' AS name, 'baseball' AS sport, 'RP' AS position, 'TB' AS team, 27 AS `rank`, 1 AS active, 200027 AS yahooid
  UNION ALL
  SELECT 'Tate Turner' AS name, 'baseball' AS sport, 'C' AS position, 'TEX' AS team, 28 AS `rank`, 1 AS active, 200028 AS yahooid
  UNION ALL
  SELECT 'Dylan Nash' AS name, 'baseball' AS sport, '1B' AS position, 'TOR' AS team, 29 AS `rank`, 1 AS active, 200029 AS yahooid
  UNION ALL
  SELECT 'Kai Gibbs' AS name, 'baseball' AS sport, 'RP' AS position, 'WAS' AS team, 30 AS `rank`, 1 AS active, 200030 AS yahooid
  UNION ALL
  SELECT 'Parker Hardy' AS name, 'baseball' AS sport, 'OF' AS position, 'ARI' AS team, 31 AS `rank`, 1 AS active, 200031 AS yahooid
  UNION ALL
  SELECT 'Dane Sharp' AS name, 'baseball' AS sport, 'DH' AS position, 'ATL' AS team, 32 AS `rank`, 1 AS active, 200032 AS yahooid
  UNION ALL
  SELECT 'Isaac Watts' AS name, 'baseball' AS sport, '3B' AS position, 'BAL' AS team, 33 AS `rank`, 1 AS active, 200033 AS yahooid
  UNION ALL
  SELECT 'Dakota Barrett' AS name, 'baseball' AS sport, '1B' AS position, 'BOS' AS team, 34 AS `rank`, 1 AS active, 200034 AS yahooid
  UNION ALL
  SELECT 'York Lane' AS name, 'baseball' AS sport, '3B' AS position, 'CHC' AS team, 35 AS `rank`, 1 AS active, 200035 AS yahooid
  UNION ALL
  SELECT 'Grant Nash' AS name, 'baseball' AS sport, '1B' AS position, 'CWS' AS team, 36 AS `rank`, 1 AS active, 200036 AS yahooid
  UNION ALL
  SELECT 'Holden Graham' AS name, 'baseball' AS sport, '2B' AS position, 'CIN' AS team, 37 AS `rank`, 1 AS active, 200037 AS yahooid
  UNION ALL
  SELECT 'Orion Jennings' AS name, 'baseball' AS sport, 'OF' AS position, 'CLE' AS team, 38 AS `rank`, 1 AS active, 200038 AS yahooid
  UNION ALL
  SELECT 'Leo Hayes' AS name, 'baseball' AS sport, '3B' AS position, 'COL' AS team, 39 AS `rank`, 1 AS active, 200039 AS yahooid
  UNION ALL
  SELECT 'Kurt Miller' AS name, 'baseball' AS sport, '2B' AS position, 'DET' AS team, 40 AS `rank`, 1 AS active, 200040 AS yahooid
  UNION ALL
  SELECT 'Brooks Cooper' AS name, 'baseball' AS sport, '2B' AS position, 'HOU' AS team, 41 AS `rank`, 1 AS active, 200041 AS yahooid
  UNION ALL
  SELECT 'Indy Keller' AS name, 'baseball' AS sport, 'RP' AS position, 'KC' AS team, 42 AS `rank`, 1 AS active, 200042 AS yahooid
  UNION ALL
  SELECT 'Uri Fleming' AS name, 'baseball' AS sport, 'C' AS position, 'LAA' AS team, 43 AS `rank`, 1 AS active, 200043 AS yahooid
  UNION ALL
  SELECT 'Wyatt Hale' AS name, 'baseball' AS sport, 'RP' AS position, 'LAD' AS team, 44 AS `rank`, 1 AS active, 200044 AS yahooid
  UNION ALL
  SELECT 'Jace Underwood' AS name, 'baseball' AS sport, '1B' AS position, 'MIA' AS team, 45 AS `rank`, 1 AS active, 200045 AS yahooid
  UNION ALL
  SELECT 'Alex Drake' AS name, 'baseball' AS sport, 'SP' AS position, 'MIL' AS team, 46 AS `rank`, 1 AS active, 200046 AS yahooid
  UNION ALL
  SELECT 'Hank Reid' AS name, 'baseball' AS sport, '2B' AS position, 'MIN' AS team, 47 AS `rank`, 1 AS active, 200047 AS yahooid
  UNION ALL
  SELECT 'Kyle Morris' AS name, 'baseball' AS sport, 'OF' AS position, 'NYM' AS team, 48 AS `rank`, 1 AS active, 200048 AS yahooid
  UNION ALL
  SELECT 'Evan Easton' AS name, 'baseball' AS sport, 'RP' AS position, 'NYY' AS team, 49 AS `rank`, 1 AS active, 200049 AS yahooid
  UNION ALL
  SELECT 'Lane Long' AS name, 'baseball' AS sport, 'SP' AS position, 'OAK' AS team, 50 AS `rank`, 1 AS active, 200050 AS yahooid
  UNION ALL
  SELECT 'Ivan Jensen' AS name, 'baseball' AS sport, 'DH' AS position, 'PHI' AS team, 51 AS `rank`, 1 AS active, 200051 AS yahooid
  UNION ALL
  SELECT 'Emery Ingram' AS name, 'baseball' AS sport, 'SS' AS position, 'PIT' AS team, 52 AS `rank`, 1 AS active, 200052 AS yahooid
  UNION ALL
  SELECT 'Micah Page' AS name, 'baseball' AS sport, 'RP' AS position, 'SD' AS team, 53 AS `rank`, 1 AS active, 200053 AS yahooid
  UNION ALL
  SELECT 'Avery Graham' AS name, 'baseball' AS sport, '2B' AS position, 'SF' AS team, 54 AS `rank`, 1 AS active, 200054 AS yahooid
  UNION ALL
  SELECT 'Owen Frost' AS name, 'baseball' AS sport, 'SS' AS position, 'SEA' AS team, 55 AS `rank`, 1 AS active, 200055 AS yahooid
  UNION ALL
  SELECT 'Dakota Turner' AS name, 'baseball' AS sport, 'SP' AS position, 'STL' AS team, 56 AS `rank`, 1 AS active, 200056 AS yahooid
  UNION ALL
  SELECT 'Jude Sutton' AS name, 'baseball' AS sport, 'RP' AS position, 'TB' AS team, 57 AS `rank`, 1 AS active, 200057 AS yahooid
  UNION ALL
  SELECT 'Jace Hayes' AS name, 'baseball' AS sport, 'SS' AS position, 'TEX' AS team, 58 AS `rank`, 1 AS active, 200058 AS yahooid
  UNION ALL
  SELECT 'Vince Ortega' AS name, 'baseball' AS sport, 'OF' AS position, 'TOR' AS team, 59 AS `rank`, 1 AS active, 200059 AS yahooid
  UNION ALL
  SELECT 'Isaac Jennings' AS name, 'baseball' AS sport, 'OF' AS position, 'WAS' AS team, 60 AS `rank`, 1 AS active, 200060 AS yahooid
  UNION ALL
  SELECT 'Lane Kemp' AS name, 'baseball' AS sport, 'OF' AS position, 'ARI' AS team, 61 AS `rank`, 1 AS active, 200061 AS yahooid
  UNION ALL
  SELECT 'Parker Nolan' AS name, 'baseball' AS sport, '2B' AS position, 'ATL' AS team, 62 AS `rank`, 1 AS active, 200062 AS yahooid
  UNION ALL
  SELECT 'Nico Cross' AS name, 'baseball' AS sport, '1B' AS position, 'BAL' AS team, 63 AS `rank`, 1 AS active, 200063 AS yahooid
  UNION ALL
  SELECT 'Jude Webb' AS name, 'baseball' AS sport, 'SS' AS position, 'BOS' AS team, 64 AS `rank`, 1 AS active, 200064 AS yahooid
  UNION ALL
  SELECT 'Zach Tate' AS name, 'baseball' AS sport, 'SP' AS position, 'CHC' AS team, 65 AS `rank`, 1 AS active, 200065 AS yahooid
  UNION ALL
  SELECT 'Grant Keller' AS name, 'baseball' AS sport, '1B' AS position, 'CWS' AS team, 66 AS `rank`, 1 AS active, 200066 AS yahooid
  UNION ALL
  SELECT 'Isaac Foster' AS name, 'baseball' AS sport, 'SP' AS position, 'CIN' AS team, 67 AS `rank`, 1 AS active, 200067 AS yahooid
  UNION ALL
  SELECT 'Felix Quinn' AS name, 'baseball' AS sport, 'OF' AS position, 'CLE' AS team, 68 AS `rank`, 1 AS active, 200068 AS yahooid
  UNION ALL
  SELECT 'Jett Harris' AS name, 'baseball' AS sport, 'RP' AS position, 'COL' AS team, 69 AS `rank`, 1 AS active, 200069 AS yahooid
  UNION ALL
  SELECT 'Drew Lawson' AS name, 'baseball' AS sport, 'OF' AS position, 'DET' AS team, 70 AS `rank`, 1 AS active, 200070 AS yahooid
  UNION ALL
  SELECT 'Emery Lowe' AS name, 'baseball' AS sport, 'SP' AS position, 'HOU' AS team, 71 AS `rank`, 1 AS active, 200071 AS yahooid
  UNION ALL
  SELECT 'Holden Carter' AS name, 'baseball' AS sport, '1B' AS position, 'KC' AS team, 72 AS `rank`, 1 AS active, 200072 AS yahooid
  UNION ALL
  SELECT 'Jude Lowe' AS name, 'baseball' AS sport, 'C' AS position, 'LAA' AS team, 73 AS `rank`, 1 AS active, 200073 AS yahooid
  UNION ALL
  SELECT 'Finn Walker' AS name, 'baseball' AS sport, 'SS' AS position, 'LAD' AS team, 74 AS `rank`, 1 AS active, 200074 AS yahooid
  UNION ALL
  SELECT 'Kyle Barrett' AS name, 'baseball' AS sport, 'OF' AS position, 'MIA' AS team, 75 AS `rank`, 1 AS active, 200075 AS yahooid
  UNION ALL
  SELECT 'Grant Knight' AS name, 'baseball' AS sport, '1B' AS position, 'MIL' AS team, 76 AS `rank`, 1 AS active, 200076 AS yahooid
  UNION ALL
  SELECT 'Xander Mann' AS name, 'baseball' AS sport, 'SS' AS position, 'MIN' AS team, 77 AS `rank`, 1 AS active, 200077 AS yahooid
  UNION ALL
  SELECT 'Felix Shaw' AS name, 'baseball' AS sport, '3B' AS position, 'NYM' AS team, 78 AS `rank`, 1 AS active, 200078 AS yahooid
  UNION ALL
  SELECT 'Logan Parks' AS name, 'baseball' AS sport, 'OF' AS position, 'NYY' AS team, 79 AS `rank`, 1 AS active, 200079 AS yahooid
  UNION ALL
  SELECT 'Utah Drake' AS name, 'baseball' AS sport, 'OF' AS position, 'OAK' AS team, 80 AS `rank`, 1 AS active, 200080 AS yahooid
  UNION ALL
  SELECT 'Shane Quinn' AS name, 'baseball' AS sport, 'OF' AS position, 'PHI' AS team, 81 AS `rank`, 1 AS active, 200081 AS yahooid
  UNION ALL
  SELECT 'Noah Underwood' AS name, 'baseball' AS sport, 'SP' AS position, 'PIT' AS team, 82 AS `rank`, 1 AS active, 200082 AS yahooid
  UNION ALL
  SELECT 'Shane Drake' AS name, 'baseball' AS sport, '2B' AS position, 'SD' AS team, 83 AS `rank`, 1 AS active, 200083 AS yahooid
  UNION ALL
  SELECT 'Nate Long' AS name, 'baseball' AS sport, 'SP' AS position, 'SF' AS team, 84 AS `rank`, 1 AS active, 200084 AS yahooid
  UNION ALL
  SELECT 'Brett Hale' AS name, 'baseball' AS sport, 'DH' AS position, 'SEA' AS team, 85 AS `rank`, 1 AS active, 200085 AS yahooid
  UNION ALL
  SELECT 'Evan Marsh' AS name, 'baseball' AS sport, 'SS' AS position, 'STL' AS team, 86 AS `rank`, 1 AS active, 200086 AS yahooid
  UNION ALL
  SELECT 'Logan Pierce' AS name, 'baseball' AS sport, 'SP' AS position, 'TB' AS team, 87 AS `rank`, 1 AS active, 200087 AS yahooid
  UNION ALL
  SELECT 'Hunter Quinn' AS name, 'baseball' AS sport, 'OF' AS position, 'TEX' AS team, 88 AS `rank`, 1 AS active, 200088 AS yahooid
  UNION ALL
  SELECT 'Owen Cross' AS name, 'baseball' AS sport, '2B' AS position, 'TOR' AS team, 89 AS `rank`, 1 AS active, 200089 AS yahooid
  UNION ALL
  SELECT 'Preston Adams' AS name, 'baseball' AS sport, 'SP' AS position, 'WAS' AS team, 90 AS `rank`, 1 AS active, 200090 AS yahooid
  UNION ALL
  SELECT 'Zach Nolan' AS name, 'baseball' AS sport, 'DH' AS position, 'ARI' AS team, 91 AS `rank`, 1 AS active, 200091 AS yahooid
  UNION ALL
  SELECT 'Chase Griffin' AS name, 'baseball' AS sport, 'OF' AS position, 'ATL' AS team, 92 AS `rank`, 1 AS active, 200092 AS yahooid
  UNION ALL
  SELECT 'Zane Barrett' AS name, 'baseball' AS sport, 'OF' AS position, 'BAL' AS team, 93 AS `rank`, 1 AS active, 200093 AS yahooid
  UNION ALL
  SELECT 'Wade Watts' AS name, 'baseball' AS sport, 'RP' AS position, 'BOS' AS team, 94 AS `rank`, 1 AS active, 200094 AS yahooid
  UNION ALL
  SELECT 'Nate Kemp' AS name, 'baseball' AS sport, 'DH' AS position, 'CHC' AS team, 95 AS `rank`, 1 AS active, 200095 AS yahooid
  UNION ALL
  SELECT 'Gabe Bishop' AS name, 'baseball' AS sport, 'OF' AS position, 'CWS' AS team, 96 AS `rank`, 1 AS active, 200096 AS yahooid
  UNION ALL
  SELECT 'Jude Hale' AS name, 'baseball' AS sport, 'OF' AS position, 'CIN' AS team, 97 AS `rank`, 1 AS active, 200097 AS yahooid
  UNION ALL
  SELECT 'Quinn Long' AS name, 'baseball' AS sport, 'SP' AS position, 'CLE' AS team, 98 AS `rank`, 1 AS active, 200098 AS yahooid
  UNION ALL
  SELECT 'Grant Shaw' AS name, 'baseball' AS sport, '2B' AS position, 'COL' AS team, 99 AS `rank`, 1 AS active, 200099 AS yahooid
  UNION ALL
  SELECT 'Parker Dixon' AS name, 'baseball' AS sport, 'SP' AS position, 'DET' AS team, 100 AS `rank`, 1 AS active, 200100 AS yahooid
  UNION ALL
  SELECT 'Micah Sharp' AS name, 'baseball' AS sport, 'SP' AS position, 'HOU' AS team, 101 AS `rank`, 1 AS active, 200101 AS yahooid
  UNION ALL
  SELECT 'Flynn Underwood' AS name, 'baseball' AS sport, 'SP' AS position, 'KC' AS team, 102 AS `rank`, 1 AS active, 200102 AS yahooid
  UNION ALL
  SELECT 'Orion Hale' AS name, 'baseball' AS sport, 'C' AS position, 'LAA' AS team, 103 AS `rank`, 1 AS active, 200103 AS yahooid
  UNION ALL
  SELECT 'Blake Hale' AS name, 'baseball' AS sport, 'SP' AS position, 'LAD' AS team, 104 AS `rank`, 1 AS active, 200104 AS yahooid
  UNION ALL
  SELECT 'Chase Lawson' AS name, 'baseball' AS sport, 'OF' AS position, 'MIA' AS team, 105 AS `rank`, 1 AS active, 200105 AS yahooid
  UNION ALL
  SELECT 'Dakota Owens' AS name, 'baseball' AS sport, 'C' AS position, 'MIL' AS team, 106 AS `rank`, 1 AS active, 200106 AS yahooid
  UNION ALL
  SELECT 'Jake Porter' AS name, 'baseball' AS sport, 'RP' AS position, 'MIN' AS team, 107 AS `rank`, 1 AS active, 200107 AS yahooid
  UNION ALL
  SELECT 'Tate Tate' AS name, 'baseball' AS sport, 'SP' AS position, 'NYM' AS team, 108 AS `rank`, 1 AS active, 200108 AS yahooid
  UNION ALL
  SELECT 'Miles Wells' AS name, 'baseball' AS sport, '3B' AS position, 'NYY' AS team, 109 AS `rank`, 1 AS active, 200109 AS yahooid
  UNION ALL
  SELECT 'Jude Ford' AS name, 'baseball' AS sport, 'SP' AS position, 'OAK' AS team, 110 AS `rank`, 1 AS active, 200110 AS yahooid
  UNION ALL
  SELECT 'Liam Parks' AS name, 'baseball' AS sport, '3B' AS position, 'PHI' AS team, 111 AS `rank`, 1 AS active, 200111 AS yahooid
  UNION ALL
  SELECT 'Gray Marsh' AS name, 'baseball' AS sport, '1B' AS position, 'PIT' AS team, 112 AS `rank`, 1 AS active, 200112 AS yahooid
  UNION ALL
  SELECT 'Beau Sutton' AS name, 'baseball' AS sport, 'RP' AS position, 'SD' AS team, 113 AS `rank`, 1 AS active, 200113 AS yahooid
  UNION ALL
  SELECT 'Zeke Zimmer' AS name, 'baseball' AS sport, 'RP' AS position, 'SF' AS team, 114 AS `rank`, 1 AS active, 200114 AS yahooid
  UNION ALL
  SELECT 'Isaac Wells' AS name, 'baseball' AS sport, 'OF' AS position, 'SEA' AS team, 115 AS `rank`, 1 AS active, 200115 AS yahooid
  UNION ALL
  SELECT 'Reed Irwin' AS name, 'baseball' AS sport, 'C' AS position, 'STL' AS team, 116 AS `rank`, 1 AS active, 200116 AS yahooid
  UNION ALL
  SELECT 'Knox Ford' AS name, 'baseball' AS sport, 'SP' AS position, 'TB' AS team, 117 AS `rank`, 1 AS active, 200117 AS yahooid
  UNION ALL
  SELECT 'Troy Webb' AS name, 'baseball' AS sport, 'OF' AS position, 'TEX' AS team, 118 AS `rank`, 1 AS active, 200118 AS yahooid
  UNION ALL
  SELECT 'Jude Adams' AS name, 'baseball' AS sport, 'SS' AS position, 'TOR' AS team, 119 AS `rank`, 1 AS active, 200119 AS yahooid
  UNION ALL
  SELECT 'Lane Nash' AS name, 'baseball' AS sport, 'OF' AS position, 'WAS' AS team, 120 AS `rank`, 1 AS active, 200120 AS yahooid
  UNION ALL
  SELECT 'Holden Mann' AS name, 'baseball' AS sport, 'C' AS position, 'ARI' AS team, 121 AS `rank`, 1 AS active, 200121 AS yahooid
  UNION ALL
  SELECT 'Max Turner' AS name, 'baseball' AS sport, 'C' AS position, 'ATL' AS team, 122 AS `rank`, 1 AS active, 200122 AS yahooid
  UNION ALL
  SELECT 'Hank Dunn' AS name, 'baseball' AS sport, 'SS' AS position, 'BAL' AS team, 123 AS `rank`, 1 AS active, 200123 AS yahooid
  UNION ALL
  SELECT 'Liam Tucker' AS name, 'baseball' AS sport, 'OF' AS position, 'BOS' AS team, 124 AS `rank`, 1 AS active, 200124 AS yahooid
  UNION ALL
  SELECT 'Shane Hale' AS name, 'baseball' AS sport, 'SP' AS position, 'CHC' AS team, 125 AS `rank`, 1 AS active, 200125 AS yahooid
  UNION ALL
  SELECT 'Zach Zeller' AS name, 'baseball' AS sport, 'SP' AS position, 'CWS' AS team, 126 AS `rank`, 1 AS active, 200126 AS yahooid
  UNION ALL
  SELECT 'Ivan Quinn' AS name, 'baseball' AS sport, 'SP' AS position, 'CIN' AS team, 127 AS `rank`, 1 AS active, 200127 AS yahooid
  UNION ALL
  SELECT 'Zane Fleming' AS name, 'baseball' AS sport, 'C' AS position, 'CLE' AS team, 128 AS `rank`, 1 AS active, 200128 AS yahooid
  UNION ALL
  SELECT 'Eric Archer' AS name, 'baseball' AS sport, 'SP' AS position, 'COL' AS team, 129 AS `rank`, 1 AS active, 200129 AS yahooid
  UNION ALL
  SELECT 'Emery Drake' AS name, 'baseball' AS sport, 'OF' AS position, 'DET' AS team, 130 AS `rank`, 1 AS active, 200130 AS yahooid
  UNION ALL
  SELECT 'Finn Pierce' AS name, 'baseball' AS sport, 'SP' AS position, 'HOU' AS team, 131 AS `rank`, 1 AS active, 200131 AS yahooid
  UNION ALL
  SELECT 'Kyle Zeller' AS name, 'baseball' AS sport, '2B' AS position, 'KC' AS team, 132 AS `rank`, 1 AS active, 200132 AS yahooid
  UNION ALL
  SELECT 'Zeke Turner' AS name, 'baseball' AS sport, 'SP' AS position, 'LAA' AS team, 133 AS `rank`, 1 AS active, 200133 AS yahooid
  UNION ALL
  SELECT 'Nate Ellis' AS name, 'baseball' AS sport, '2B' AS position, 'LAD' AS team, 134 AS `rank`, 1 AS active, 200134 AS yahooid
  UNION ALL
  SELECT 'Quinn Webb' AS name, 'baseball' AS sport, 'OF' AS position, 'MIA' AS team, 135 AS `rank`, 1 AS active, 200135 AS yahooid
  UNION ALL
  SELECT 'Holden Ramsey' AS name, 'baseball' AS sport, 'SP' AS position, 'MIL' AS team, 136 AS `rank`, 1 AS active, 200136 AS yahooid
  UNION ALL
  SELECT 'Mason Kemp' AS name, 'baseball' AS sport, '2B' AS position, 'MIN' AS team, 137 AS `rank`, 1 AS active, 200137 AS yahooid
  UNION ALL
  SELECT 'Mason Coleman' AS name, 'baseball' AS sport, 'RP' AS position, 'NYM' AS team, 138 AS `rank`, 1 AS active, 200138 AS yahooid
  UNION ALL
  SELECT 'Ivan Baker' AS name, 'baseball' AS sport, '1B' AS position, 'NYY' AS team, 139 AS `rank`, 1 AS active, 200139 AS yahooid
  UNION ALL
  SELECT 'Sawyer Drake' AS name, 'baseball' AS sport, 'RP' AS position, 'OAK' AS team, 140 AS `rank`, 1 AS active, 200140 AS yahooid
  UNION ALL
  SELECT 'Tate Jensen' AS name, 'baseball' AS sport, 'OF' AS position, 'PHI' AS team, 141 AS `rank`, 1 AS active, 200141 AS yahooid
  UNION ALL
  SELECT 'Kyle Ingram' AS name, 'baseball' AS sport, 'SP' AS position, 'PIT' AS team, 142 AS `rank`, 1 AS active, 200142 AS yahooid
  UNION ALL
  SELECT 'Troy Watts' AS name, 'baseball' AS sport, '1B' AS position, 'SD' AS team, 143 AS `rank`, 1 AS active, 200143 AS yahooid
  UNION ALL
  SELECT 'Aiden Keller' AS name, 'baseball' AS sport, 'C' AS position, 'SF' AS team, 144 AS `rank`, 1 AS active, 200144 AS yahooid
  UNION ALL
  SELECT 'Shane Dunn' AS name, 'baseball' AS sport, 'OF' AS position, 'SEA' AS team, 145 AS `rank`, 1 AS active, 200145 AS yahooid
  UNION ALL
  SELECT 'York Pierce' AS name, 'baseball' AS sport, 'OF' AS position, 'STL' AS team, 146 AS `rank`, 1 AS active, 200146 AS yahooid
  UNION ALL
  SELECT 'Micah Shaw' AS name, 'baseball' AS sport, 'OF' AS position, 'TB' AS team, 147 AS `rank`, 1 AS active, 200147 AS yahooid
  UNION ALL
  SELECT 'Zach Ellis' AS name, 'baseball' AS sport, 'OF' AS position, 'TEX' AS team, 148 AS `rank`, 1 AS active, 200148 AS yahooid
  UNION ALL
  SELECT 'Leo Irwin' AS name, 'baseball' AS sport, 'OF' AS position, 'TOR' AS team, 149 AS `rank`, 1 AS active, 200149 AS yahooid
  UNION ALL
  SELECT 'Flynn Long' AS name, 'baseball' AS sport, 'SP' AS position, 'WAS' AS team, 150 AS `rank`, 1 AS active, 200150 AS yahooid
  UNION ALL
  SELECT 'Emery Lawson' AS name, 'baseball' AS sport, '1B' AS position, 'ARI' AS team, 151 AS `rank`, 1 AS active, 200151 AS yahooid
  UNION ALL
  SELECT 'Felix Miller' AS name, 'baseball' AS sport, '2B' AS position, 'ATL' AS team, 152 AS `rank`, 1 AS active, 200152 AS yahooid
  UNION ALL
  SELECT 'Vince W Nash' AS name, 'baseball' AS sport, 'OF' AS position, 'BAL' AS team, 153 AS `rank`, 1 AS active, 200153 AS yahooid
  UNION ALL
  SELECT 'Drew Foster' AS name, 'baseball' AS sport, 'SP' AS position, 'BOS' AS team, 154 AS `rank`, 1 AS active, 200154 AS yahooid
  UNION ALL
  SELECT 'Rowan Hayes' AS name, 'baseball' AS sport, '3B' AS position, 'CHC' AS team, 155 AS `rank`, 1 AS active, 200155 AS yahooid
  UNION ALL
  SELECT 'Miles Vega' AS name, 'baseball' AS sport, 'OF' AS position, 'CWS' AS team, 156 AS `rank`, 1 AS active, 200156 AS yahooid
  UNION ALL
  SELECT 'Xavi Holt' AS name, 'baseball' AS sport, 'SP' AS position, 'CIN' AS team, 157 AS `rank`, 1 AS active, 200157 AS yahooid
  UNION ALL
  SELECT 'Sawyer Gibbs' AS name, 'baseball' AS sport, 'SP' AS position, 'CLE' AS team, 158 AS `rank`, 1 AS active, 200158 AS yahooid
  UNION ALL
  SELECT 'Seth Drake' AS name, 'baseball' AS sport, '1B' AS position, 'COL' AS team, 159 AS `rank`, 1 AS active, 200159 AS yahooid
  UNION ALL
  SELECT 'Dylan Young' AS name, 'baseball' AS sport, 'RP' AS position, 'DET' AS team, 160 AS `rank`, 1 AS active, 200160 AS yahooid
  UNION ALL
  SELECT 'Vince Walker' AS name, 'baseball' AS sport, 'RP' AS position, 'HOU' AS team, 161 AS `rank`, 1 AS active, 200161 AS yahooid
  UNION ALL
  SELECT 'Kai Warner' AS name, 'baseball' AS sport, 'OF' AS position, 'KC' AS team, 162 AS `rank`, 1 AS active, 200162 AS yahooid
  UNION ALL
  SELECT 'York Watts' AS name, 'baseball' AS sport, 'SS' AS position, 'LAA' AS team, 163 AS `rank`, 1 AS active, 200163 AS yahooid
  UNION ALL
  SELECT 'Flynn Tate' AS name, 'baseball' AS sport, '3B' AS position, 'LAD' AS team, 164 AS `rank`, 1 AS active, 200164 AS yahooid
  UNION ALL
  SELECT 'Gavin Sutton' AS name, 'baseball' AS sport, 'DH' AS position, 'MIA' AS team, 165 AS `rank`, 1 AS active, 200165 AS yahooid
  UNION ALL
  SELECT 'Emery Nolan' AS name, 'baseball' AS sport, 'SP' AS position, 'MIL' AS team, 166 AS `rank`, 1 AS active, 200166 AS yahooid
  UNION ALL
  SELECT 'Hunter Marsh' AS name, 'baseball' AS sport, 'OF' AS position, 'MIN' AS team, 167 AS `rank`, 1 AS active, 200167 AS yahooid
  UNION ALL
  SELECT 'Hunter Baker' AS name, 'baseball' AS sport, 'C' AS position, 'NYM' AS team, 168 AS `rank`, 1 AS active, 200168 AS yahooid
  UNION ALL
  SELECT 'Jake Long' AS name, 'baseball' AS sport, 'C' AS position, 'NYY' AS team, 169 AS `rank`, 1 AS active, 200169 AS yahooid
  UNION ALL
  SELECT 'Zach Underwood' AS name, 'baseball' AS sport, 'RP' AS position, 'OAK' AS team, 170 AS `rank`, 1 AS active, 200170 AS yahooid
  UNION ALL
  SELECT 'Jace Kemp' AS name, 'baseball' AS sport, 'C' AS position, 'PHI' AS team, 171 AS `rank`, 1 AS active, 200171 AS yahooid
  UNION ALL
  SELECT 'Utah Page' AS name, 'baseball' AS sport, 'SP' AS position, 'PIT' AS team, 172 AS `rank`, 1 AS active, 200172 AS yahooid
  UNION ALL
  SELECT 'Nico Graham' AS name, 'baseball' AS sport, 'C' AS position, 'SD' AS team, 173 AS `rank`, 1 AS active, 200173 AS yahooid
  UNION ALL
  SELECT 'Nico R Abbott' AS name, 'baseball' AS sport, 'C' AS position, 'SF' AS team, 174 AS `rank`, 1 AS active, 200174 AS yahooid
  UNION ALL
  SELECT 'Zeke Rhodes' AS name, 'baseball' AS sport, '3B' AS position, 'SEA' AS team, 175 AS `rank`, 1 AS active, 200175 AS yahooid
  UNION ALL
  SELECT 'Noah Fleming' AS name, 'baseball' AS sport, 'SP' AS position, 'STL' AS team, 176 AS `rank`, 1 AS active, 200176 AS yahooid
  UNION ALL
  SELECT 'York Lowe' AS name, 'baseball' AS sport, '3B' AS position, 'TB' AS team, 177 AS `rank`, 1 AS active, 200177 AS yahooid
  UNION ALL
  SELECT 'Vaughn Lowe' AS name, 'baseball' AS sport, 'SP' AS position, 'TEX' AS team, 178 AS `rank`, 1 AS active, 200178 AS yahooid
  UNION ALL
  SELECT 'Miles Morris' AS name, 'baseball' AS sport, 'SP' AS position, 'TOR' AS team, 179 AS `rank`, 1 AS active, 200179 AS yahooid
  UNION ALL
  SELECT 'Casey Bennett' AS name, 'baseball' AS sport, 'C' AS position, 'WAS' AS team, 180 AS `rank`, 1 AS active, 200180 AS yahooid
  UNION ALL
  SELECT 'Knox Baker' AS name, 'baseball' AS sport, 'OF' AS position, 'ARI' AS team, 181 AS `rank`, 1 AS active, 200181 AS yahooid
  UNION ALL
  SELECT 'Dylan Griffin' AS name, 'baseball' AS sport, 'C' AS position, 'ATL' AS team, 182 AS `rank`, 1 AS active, 200182 AS yahooid
  UNION ALL
  SELECT 'Jett Tate' AS name, 'baseball' AS sport, '3B' AS position, 'BAL' AS team, 183 AS `rank`, 1 AS active, 200183 AS yahooid
  UNION ALL
  SELECT 'Lane Easton' AS name, 'baseball' AS sport, '3B' AS position, 'BOS' AS team, 184 AS `rank`, 1 AS active, 200184 AS yahooid
  UNION ALL
  SELECT 'Jett Vega' AS name, 'baseball' AS sport, '1B' AS position, 'CHC' AS team, 185 AS `rank`, 1 AS active, 200185 AS yahooid
  UNION ALL
  SELECT 'Dakota Zimmer' AS name, 'baseball' AS sport, 'OF' AS position, 'CWS' AS team, 186 AS `rank`, 1 AS active, 200186 AS yahooid
  UNION ALL
  SELECT 'Leo Harris' AS name, 'baseball' AS sport, 'DH' AS position, 'CIN' AS team, 187 AS `rank`, 1 AS active, 200187 AS yahooid
  UNION ALL
  SELECT 'Reed Miller' AS name, 'baseball' AS sport, 'OF' AS position, 'CLE' AS team, 188 AS `rank`, 1 AS active, 200188 AS yahooid
  UNION ALL
  SELECT 'Micah Foster' AS name, 'baseball' AS sport, 'OF' AS position, 'COL' AS team, 189 AS `rank`, 1 AS active, 200189 AS yahooid
  UNION ALL
  SELECT 'Orion Kemp' AS name, 'baseball' AS sport, 'SP' AS position, 'DET' AS team, 190 AS `rank`, 1 AS active, 200190 AS yahooid
  UNION ALL
  SELECT 'Evan Mann' AS name, 'baseball' AS sport, 'SP' AS position, 'HOU' AS team, 191 AS `rank`, 1 AS active, 200191 AS yahooid
  UNION ALL
  SELECT 'Wade Quincy' AS name, 'baseball' AS sport, 'OF' AS position, 'KC' AS team, 192 AS `rank`, 1 AS active, 200192 AS yahooid
  UNION ALL
  SELECT 'Logan Morris' AS name, 'baseball' AS sport, 'SS' AS position, 'LAA' AS team, 193 AS `rank`, 1 AS active, 200193 AS yahooid
  UNION ALL
  SELECT 'Rowan Ford' AS name, 'baseball' AS sport, 'RP' AS position, 'LAD' AS team, 194 AS `rank`, 1 AS active, 200194 AS yahooid
  UNION ALL
  SELECT 'Wyatt Abbott' AS name, 'baseball' AS sport, '3B' AS position, 'MIA' AS team, 195 AS `rank`, 1 AS active, 200195 AS yahooid
  UNION ALL
  SELECT 'Quinn Frost' AS name, 'baseball' AS sport, 'SP' AS position, 'MIL' AS team, 196 AS `rank`, 1 AS active, 200196 AS yahooid
  UNION ALL
  SELECT 'Wade Coleman' AS name, 'baseball' AS sport, 'RP' AS position, 'MIN' AS team, 197 AS `rank`, 1 AS active, 200197 AS yahooid
  UNION ALL
  SELECT 'Oscar Jacobs' AS name, 'baseball' AS sport, 'RP' AS position, 'NYM' AS team, 198 AS `rank`, 1 AS active, 200198 AS yahooid
  UNION ALL
  SELECT 'Vince Harris' AS name, 'baseball' AS sport, 'SP' AS position, 'NYY' AS team, 199 AS `rank`, 1 AS active, 200199 AS yahooid
  UNION ALL
  SELECT 'Liam Morris' AS name, 'baseball' AS sport, '3B' AS position, 'OAK' AS team, 200 AS `rank`, 1 AS active, 200200 AS yahooid
) AS seed
WHERE NOT EXISTS (SELECT 1 FROM players LIMIT 1);
