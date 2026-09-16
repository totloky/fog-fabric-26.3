# Fog Roleplay System Mod

## Setup

For setup instructions please see the [fabric wiki page](https://fabricmc.net/wiki/tutorial:setup) that relates to the IDE that you are using.

## Installation

### Prerequisites

- Minecraft Fabric 26.1.2
- Fabric Loader 0.18.6
- PostgreSQL database server

### Database Setup

The mod requires a PostgreSQL database with the following tables. Execute the SQL script below to create the necessary database schema:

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

### Mod Installation

1. Download the latest version of the mod (frs-{version}.jar)
2. Place the mod file in the `mods` folder of your Minecraft server
3. Ensure you have Fabric API installed as a dependency

### Database Configuration

After the first run, the mod will create a configuration file at:
```
config/frs_database.properties
```

Edit this file with your PostgreSQL database connection details:

```properties
# Database connection properties
url=jdbc:postgresql://localhost:5432/your_database_name
user=your_username
password=your_password
```

Replace the placeholder values with your actual PostgreSQL database credentials.

## License

This mod is available under the CC BY 4.0 license. You are free to use it in any project with attribution to the authors (totloky - code, RestOfTheBest - art).
