# LifeCiv

LifeCiv is a Paper 1.20.6 Java plugin foundation for a player-driven civilization server.
It includes persistent player identities, gold-based economy, influence, nations, cities,
businesses, religions, government types, world events, crime records, jail timers, and a
world-history timeline.

## Build

```bash
gradle build
```

The plugin jar is produced in `build/libs/`.

## Main command

Use `/civ` or `/civ gui` in-game to open the LifeCiv inventory menu, or `/civ help` for the command list.


## Gameplay mechanics

LifeCiv now includes basic playable loops for:

- Job income through `/civ economy work` with a cooldown and trait/job pay bonuses.
- Player payments with `/civ economy pay <player> <amount>`.
- Nation membership, treasury deposits, leader-set laws, and leader-set tax rates.
- Business payroll, funding, salaries, upgrades, employees, and company balances.
- Religion membership, donations, influence, and founder-created holy sites.
- Public bounties that attach a gold reward to targeted players.
