# PayMod — Client-Side Fake Pay Command Mod for Minecraft

PayMod is a client-side Fabric mod for Minecraft 1.21.11 that adds a `//pay` command to your game, letting you simulate payments to any player name with a customizable currency. Every payment is recorded locally on your client, so you can browse a leaderboard of everyone you have "paid," sorted by total spent, complete with payment counts, the amount of the last payment, and grand totals. The currency letters (for example `$`, `EUR`, or `G`) can be changed to anything you like at any time via a command, and both your payment records and your settings are saved to files in your config folder so they survive game restarts. Because the mod is fully client-side, it works on any server without any server-side installation and does not send or modify any real payment or economy data.

## Install

1. Install Fabric Loader (version 0.19.3 or newer) for Minecraft 1.21.11 using the Fabric installer.
2. Install the Fabric API mod and place its jar in your `mods` folder.
3. Place the PayMod jar in the same `mods` folder.
4. Launch Minecraft with the Fabric profile.
5. Confirm the mod is loaded by opening chat and typing `//pay settings`.

## Use

- **`//pay <player> [amount]`** — Records a fake payment to the given player name. If you omit the amount, your configured default amount is used. Example: `//pay Steve 250`.
- **`//pay list [limit]`** — Shows all spending players sorted by total spent (highest first), including the number of payments and the last paid amount. The top spender is highlighted in gold. A limit can be given, otherwise the top 20 are shown, followed by the grand total.
- **`//pay currency <letters>`** — Sets the letters shown after every amount, for example `//pay currency $` or `//pay currency EUR`. The default is `G`. This is saved to your config file.
- **`//pay settings`** — Displays your current currency, default amount, and number of recorded players.
- **`//pay clear`** — Clears the local payment registry.

All data is stored client-side in `config/paymod/payments.json` (records) and `config/paymod/config.json` (currency and default amount).

## Requirements

- Minecraft 1.21.11
- Fabric Loader 0.19.3 or newer
- Fabric API
- Java 21

---

More Minecraft mod projects by EnderDevelopment: https://github.com/EnderDevelopment

Project page: https://dash.enderdevelopment.com/community/ccd4c313-3474-4d76-9889-e47ca653137b?utm_source=github&utm_medium=readme&utm_campaign=auto_publish&utm_content=ccd4c313-3474-4d76-9889-e47ca653137b
