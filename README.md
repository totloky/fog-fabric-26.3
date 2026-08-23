# Fabric Example Mod

## Setup

For setup instructions please see the [fabric wiki page](https://fabricmc.net/wiki/tutorial:setup) that relates to the IDE that you are using.

```sql
CREATE TABLE players (
name VARCHAR(32) PRIMARY KEY,
current_hp REAL NOT NULL,
max_hp REAL NOT NULL,
max_weight REAL NOT NULL,
physique REAL NOT NULL,
flair REAL NOT NULL,
agility REAL NOT NULL,
constitution REAL NOT NULL,
mind REAL NOT NULL,
spirit REAL NOT NULL,
mana JSONB
);

CREATE TABLE abilities (
id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
name VARCHAR(32) NOT NULL,
ability_target VARCHAR(32) NOT NULL,
action_type VARCHAR(32) NOT NULL,
formula VARCHAR(128) NOT NULL,
range REAL NOT NULL,
cooldown REAL NOT NULL,
radius REAL NOT NULL,
type VARCHAR(32) NOT NULL,
cost_json JSONB NOT NULL
);


CREATE TABLE player_abilities (
player_name VARCHAR(32) NOT NULL,
ability_id UUID NOT NULL,
level INT DEFAULT 1,
PRIMARY KEY (player_name, ability_id),
FOREIGN KEY (player_name) REFERENCES players(name)
ON DELETE CASCADE
ON UPDATE CASCADE,
FOREIGN KEY (ability_id) REFERENCES abilities(id)
ON DELETE CASCADE
);
```

## License

This template is available under the CC0 license. Feel free to learn from it and incorporate it in your own projects.
