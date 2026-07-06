# CustomDespawn

A high-performance, completely silent administrative optimization utility for modern Minecraft server software. Engineered explicitly to override vanilla ground-item lifecycles via granular configuration profiles, reducing entity-tick lag and optimizing server MSPT without breaking core gameplay mechanics.

[![Modrinth](https://img.shields.io/badge/Modrinth-00AF5C?style=for-the-badge&logo=modrinth&logoColor=white)](https://modrinth.com/plugin/customdespawn)
[![BuyMeACoffee](https://img.shields.io/badge/Buy_Me_A_Coffee-FFDD00?style=for-the-badge&logo=buy-me-a-coffee&logoColor=black)](https://buymeacoffee.com/muffdogsupreme)

---

## 🛠️ Feature Architecture

* **Deterministic Despawn Scheduling (`ItemSpawnListener.java`):** Disables vanilla age-based despawn on spawn via Paper's `Item#setUnlimitedLifetime(true)` and schedules the item's removal directly, rather than reverse-engineering vanilla age values. This bypasses the vanilla 5-minute hard limit entirely — despawn times longer than 5 minutes, or fully unlimited lifetimes, work correctly regardless of server-specific despawn-rate settings.
* **Granular Profile Matching Matrix:** Evaluates ground item materials against customizable configuration layers (`config.yml`) using an O(1) material lookup table built at load/reload time. Rules are matched in the order they're declared in the config — the first rule listing a material wins — allowing separate lifespans for low-value trash items (e.g., 15s for cobblestone, netherrack, or dirt) while safely protecting high-value assets.
* **Persistent Death Drop Retention:** Automatically tracks player equipment drops during death events using strict metadata assignment loops, re-dropping them with a dedicated despawn override (defaulting to a generous 5-minute or longer buffer) so players can retrieve lost items without risking aggressive floor wipes or being double-processed by the default despawn rule.
* **Custom-Named Item Protection:** Optionally leaves anvil-renamed or plugin-tagged items on vanilla despawn behavior entirely, so hand-crafted or quest items are never silently swept away (`ignore-custom-named-items` in `config.yml`).
* **Unlimited Lifetime Support:** Any despawn time field (`default-despawn-time`, `death-drop-despawn-time`, or a custom rule's `time`) accepts `never`/`none`/`unlimited`/`-1` to disable despawning entirely for matching items.
* **Flexible Duration Parsing (`TimeParser.java`):** Converts human-friendly duration syntax — seconds (`s`), minutes (`m`), hours (`h`), or raw ticks (`t`, or no suffix) — into tick counts on the fly, with fallback validation that throws a clean `IllegalArgumentException` on malformed input to protect boot chains from crashing on load.
* **Delayed Operator Welcome Feed (`PlayerJoinListener.java`):** Identifies incoming server operators (`player.isOp()`) and, if `notify-ops-on-join` is enabled, dispatches an optimization notification 3 seconds (60 ticks) after login so the notice is clearly visible in the chat feed without getting buried during world loading.
* **Zero-Permission Background Execution:** The despawn engine itself runs entirely via listeners with no permission checks or command overhead on the hot path — the `/customdespawn` command suite is purely an opt-in admin utility layered on top.

---

## ⚙️ Environment Specs

### Compatible Loaders
* **PaperMC (1.21+)** — *Strictly required for native, un-clamped item entity despawn rate manipulation API access.*

### Core Command Matrix
* `/customdespawn reload` (Alias: `/cdespawn reload`) — *Reloads configuration rules dynamically without requiring a server reboot.*
* `/customdespawn info` (Alias: `/cdespawn info`) — *Prints a quick summary of the currently loaded configuration.*
* **Permission:** `customdespawn.reload` (Defaults strictly to server operators; also required for `info`).

---

## 📦 Default Configuration (`config.yml`)

```yaml
default-despawn-time: "1m"
honor-player-death-drops: true
death-drop-despawn-time: "5m"
ignore-custom-named-items: false
notify-ops-on-join: true
blacklisted-worlds:
  - "creative_world"
  - "test_sandbox"
custom-rules:
  trash-items:
    time: "15s"
    materials: [COBBLESTONE, NETHERRACK, DIRT, SAND, ROTTEN_FLESH, KELP]
  valuable-items:
    time: "8m"
    materials: [DIAMOND, NETHERITE_INGOT, ENCHANTED_GOLDEN_APPLE]
```

### Duration format
Every time field accepts a number plus a unit suffix: `s` (seconds), `m` (minutes), `h` (hours), or `t`/no suffix (raw ticks). Use `never`, `none`, `unlimited`, or `-1` for items that should never despawn.
