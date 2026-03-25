# Hardcore Time Based Lives

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

A server-side focused hardcore mode mod where death results in a time-based ban instead of a permanent one. This mod brings a strategic and measured approach to hardcore play-throughs by implementing progressive penalties.

## Current Features

* **Time-Based Death Penalty:** Instead of a permanent ban, players are placed in spectator mode for a configurable duration after death.
* **Global Server Penalty:** Every death increases the penalty timer for everyone on the server, ensuring collective responsibility.
* **Personal Penalty:** Individual deaths escalate the player's personal penalty timer.
* **Penalty Decay:** The global penalty decreases slowly over real-time, forgiving past mistakes.
* **Hollowed State Mechanics:** Special interactions and balancing around the Hollowed state.
* **Optional Data Wiping:** Configure the mod to wipe player inventories, advancements, and bed spawn points upon death.
* **Server-Side Only:** Can be installed just on the server and works flawlessly, vanilla clients can join without installing it.

## How to Use

Simply drop the mod into your server's `mods` folder! No client installation required.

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
