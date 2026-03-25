# Hardcore Time Based Lives

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

A server-side focused hardcore mode mod where death results in a time-based ban instead of a permanent one. This mod brings a strategic and measured approach to hardcore play-throughs by implementing progressive penalties.

## Current Features

* **Time-Based Death Penalty:** Instead of a permanent ban, players are placed in spectator mode for a configurable duration after death.
* **Global & Personal Penalties:** Every death increases a global penalty timer for everyone on the server. Individual deaths or actions also escalate a player's personal penalty timer. The global penalty decreases slowly over real-time, forgiving past mistakes.
* **Time Splitting (`/splittime`):** A living player can make the ultimate sacrifice using `/splittime <player>`. This instantly kills the executor, but takes a dead friend's remaining death timer and splits it evenly between the two of them.
* **Time Reduction (`/reducetime`):** Players can use rare items like the **Heavy Core** to reduce a dead friend's timer. By holding a Heavy Core and running `/reducetime <player>`, the item is consumed and the target's timer is dramatically reduced by a configurable amount.
* **The "Hollowed" System:** A unique bounty and morality system:
  * **Becoming Hollowed:** If a player murders an innocent, they become "Hollowed" and receive a massive personal time penalty. Admins can also manually place a bounty on players (`/hardcore bounty set <player> <time> <unit>`).
  * **Hollowed Debuffs:** While Hollowed, a player is permanently afflicted with Glowing and Weakness, making them an easy target.
  * **Purging:** Killing a Hollowed player is considered a "purge." It resets their Hollowed status, broadcasts a server-wide message, and causes them to drop their player head as a trophy.
* **Optional Data Wiping:** Configure the mod to wipe player inventories, advancements, and bed spawn points upon death.
* **Server-Side Only:** Can be installed just on the server and works flawlessly, vanilla clients can join without installing it.

### Configuration
The mod generates a `hardcore-time-based-lives.json` in your config folder:
* `baseDeathTime`: Defines the initial ban time in seconds (default: 4 hours).
* `globalPenaltyAdd`: Amount of time added to the global penalty per death.
* `globalPenaltyDecay`: Amount of time decayed from the global penalty.
* `globalPenaltyDecayRate`: How often the global penalty decays.
* `assassinKillPenalty`: Specific penalty applied from assassin kills.
* `coreReductionValue`: Value reduced from using specific items.
* `wipeDataOnDeath`: Whether to wipe the player's items/stats upon death (default: false).

---
*Note: This project was developed with the assistance of an AI. Please report any bugs or unexpected behavior in the issues tab!*
