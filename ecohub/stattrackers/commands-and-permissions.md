---
title: "Commands and Permissions"
sidebar_position: 2
---

Every command StatTrackers adds, along with the permission node that controls it. Players have `/stattrackers` and `/stattrackers stats` by default; every other command defaults to operators.

| Command | Description | Permission |
| --- | --- | --- |
| `/stattrackers` | Opens the StatTrackers apply GUI | `stattrackers.command.stattrackers` |
| `/stattrackers stats [player]` | Views the tracked stats and values on the main hand item of the player (or yourself) | `stattrackers.command.stats` |
| `/stattrackers give <player> <tracker_id>` | Gives a player a tracker item | `stattrackers.command.give` |
| `/stattrackers set [player] <stat> <amount>` | Sets a tracked stat's value on the main hand item | `stattrackers.command.set` |
| `/stattrackers add [player] <stat> <amount>` | Adds to a tracked stat's value on the main hand item | `stattrackers.command.add` |
| `/stattrackers subtract [player] <stat> <amount>` | Subtracts from a tracked stat's value on the main hand item | `stattrackers.command.subtract` |
| `/stattrackers reload` | Reloads the plugin | `stattrackers.command.reload` |

The commands always act on the target's main hand item. Leave out `[player]` to use your own. `set`, `add` and `subtract` only work on a stat the item already tracks, and never take a value below 0.

<hr/>

## Where to go next

- **Make a tracker:** [How to make a Stat Tracker](how-to-make-a-tracker) shows how to build the trackers these commands hand out.
- **Plugin config:** [Plugin Config](plugin-config) covers the global options.