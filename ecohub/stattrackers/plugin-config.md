---
title: "Plugin Config"
sidebar_position: 3
---

The global settings for StatTrackers live in `/plugins/StatTrackers/config.yml`. It controls the apply GUI and how stat lines are shown on items. Edit it, then run `/stattrackers reload` to apply your changes.

## Default config.yml

```yaml
gui:
  title: "Stats" # Title shown at the top of the GUI.

  mask: # The background material
    items:
      - black_stained_glass_pane
    pattern: # 1 for the first item, 2 for the second item, etc
      - "000000000"

  tracker-area: # The slots the held item's trackers are shown in
    top-left:
      row: 1
      column: 1
    bottom-right:
      row: 1
      column: 9

discover-recipes: true # Whether players auto-unlock tracker recipes in their recipe book.
display-at-top: false # Show tracker stats at the top of the item's lore instead of the bottom.
```

<hr/>

## Where to go next

- **Make a tracker:** [How to make a Stat Tracker](how-to-make-a-tracker) covers building individual trackers.
- **Commands:** [Commands and Permissions](commands-and-permissions) lists the reload and give commands.