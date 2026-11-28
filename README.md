# Second Chance Trader

Lost your stuff after a death? The wandering trader found it and sells it back to you.

Second Chance Trader remembers the items you dropped when you died that were then lost: left on the ground until they despawned, burned in lava or fire, destroyed by a cactus or an explosion, or fallen into the void. The next time you trade with a wandering trader, it offers your newest lost items for emeralds, at the end of its normal trades. Only you see your own items, and each one can be bought once.

The mod runs on the server only. Players join with a plain vanilla client and buy their items back in the normal trading screen.

Available for NeoForge, Forge and Fabric.

## Features

- **Lost death drops are remembered.** Items from your inventory, armor and offhand that you dropped on death are recorded when they are lost, with every detail: count, enchantments, name, durability and all other data, including the contents of shulker boxes and bundles.
- **Bought back from the wandering trader.** Every wandering trader offers your 3 newest lost items, after all of its own trades.
- **Only for the owner.** Nobody else sees your trades or can buy your items, not even at the same trader right after you.
- **One trade per item.** Each lost stack is one trade that works once. After you buy it, it is gone from your list.
- **Fair prices.** The price depends on the item's rarity and enchantments, from 1 to 64 emeralds.
- **Server config.** Choose which causes count, how many trades a trader offers, how many items are remembered and how expensive they are.

## How it works

- **What is recorded.** Only the items you drop when you die: your inventory, armor and offhand. Items you throw away yourself are never recorded. Items with the Curse of Vanishing are destroyed on death and never drop, so they are not recorded either.
- **When an item counts as lost.** A death drop is recorded when it despawns after lying on the ground for 5 minutes, is destroyed by lava, fire, a cactus or an explosion, or falls into the void. Each cause can be turned off in the config. An item that is picked up, by you, another player, a hopper or a mob, is not lost and is not recorded.
- **Stacks keep their owner.** Your death drops still merge with each other on the ground, as in vanilla, but never with other players' death drops or with other items, so every stack keeps its owner. Death drops stay marked when the chunk unloads and when they go through a portal.
- **Shulker boxes and bundles.** A shulker box or bundle that despawns or falls into the void is recorded with everything inside it. When one is destroyed by lava, fire, a cactus or an explosion, vanilla first spills its contents onto the ground; the empty container is recorded, and the spilled items are your death drops too, so they are recorded on their own if they are lost as well.
- **Buying an item back.** When you start trading with a wandering trader, your newest lost items (3 by default) are added after its normal trades, newest first. Each trade sells one lost stack, exactly as it was, and can be used once. When you buy it, it leaves your list; the others stay for the next trader. The trades exist only while you trade: they disappear when you close the screen and are never saved with the trader.
- **Only the owner can buy.** A wandering trader trades with one player at a time. Another player who opens the same trader afterwards sees only the normal trades and their own lost items. The server also checks every purchase, so a lost item can only be taken by its owner and only while it is still on their list.
- **Prices.** Each item has a base price from its rarity: 1 emerald for common items, 4 for uncommon, 8 for rare and 16 for epic. Every level of its enchantments adds 1 emerald, including the enchantments stored in an enchanted book. The total is multiplied by `priceMultiplier`, rounded, and kept between 1 and 64 emeralds. For example, a diamond sword with Sharpness V, Unbreaking III and Mending costs 1 + 5 + 3 + 1 = 10 emeralds. One price covers the whole stack.
- **The list is limited.** Each player has up to 27 remembered items by default. When a new item is lost and the list is full, the oldest one is forgotten.
- **Wandering traders stay vanilla.** When and where wandering traders appear does not change, and neither do their normal trades.

## Requirements

| | NeoForge | Forge | Fabric |
|---|---|---|---|
| Minecraft | 1.21.1 | 1.21.1 | 1.21.1 |
| Loader | NeoForge 21.1.1 or newer | Forge 52.0.0 or newer | Fabric Loader 0.15.11 or newer |
| Other | | | Fabric API 0.102.0 or newer |
| Jar | `secondchancetrader-neoforge-1.21.1-<version>.jar` | `secondchancetrader-forge-1.21.1-<version>.jar` | `secondchancetrader-fabric-1.21.1-<version>.jar` |

On Minecraft 1.21.1, NeoForge and Forge are separate loaders that do not run each other's mods, so each has its own jar. Pick the jar that matches your server's loader.

The Fabric jar bundles [NightConfig](https://github.com/TheElectronWill/night-config) (core and toml, LGPL-3.0) to read the TOML config. NeoForge and Forge already ship it.

### Client and server

Install the mod on the server only, on every loader. It adds no items, blocks, entities, network messages or registries, so the server has nothing a client needs to know about:

- **NeoForge:** vanilla clients and NeoForge clients without the mod can join.
- **Forge:** vanilla clients and Forge clients without the mod can join. The mod is marked as server-only, so a Forge client without it still shows the server as compatible in the server list.
- **Fabric:** vanilla clients and Fabric clients without the mod can join.

Installing it on a client as well does no harm.

In singleplayer, install it in your own game; the built-in server runs it.

## Configuration

### Server: `config/secondchancetrader-server.toml`

The file is created with comments on the first server start, or in singleplayer the first time a world is opened. It is read every time a server or world starts; restart the server or reopen the world after changing it. The file is never sent to clients. The options and their defaults:

```toml
# What makes an item a player dropped on death count as lost:
# "despawn" (left on the ground until it vanished), "lava", "fire", "cactus",
# "explosion" and "void" (fell out of the world).
# Remove a cause to stop recording items lost that way; [] records nothing.
lossCauses = ["despawn", "lava", "fire", "cactus", "explosion", "void"]

# The most lost items a wandering trader offers to their owner, newest first.
# A whole number from 1 to 10.
maxOffersPerTrader = 3

# The most lost items remembered per player, a whole number from 1 to 100.
# When a new item is recorded and the list is full, the oldest one is forgotten.
maxStoredPerPlayer = 27

# Multiplies every price, a number from 0.1 to 10.0.
# Prices are rounded and always stay between 1 and 64 emeralds.
priceMultiplier = 1.0
```

- `lossCauses`: the causes that are recorded. `"despawn"`: the item lay on the ground until it vanished. `"lava"`: burned in lava. `"fire"`: burned in fire or while on fire. `"cactus"`: destroyed by a cactus. `"explosion"`: destroyed by an explosion, such as a creeper, TNT or a fireball. `"void"`: fell out of the world. Items already on a player's list stay there when a cause is removed.
- `maxOffersPerTrader`: how many lost items a wandering trader offers to their owner, newest first, from 1 to 10.
- `maxStoredPerPlayer`: how many lost items are remembered per player, from 1 to 100. When a player loses another item and the list is full, the oldest items are forgotten until the list fits; after lowering the value, a list that is too long shrinks the next time that player loses an item.
- `priceMultiplier`: multiplies every price, from 0.1 to 10.0. With `0.5`, a 10 emerald item costs 5. The price is rounded and stays between 1 and 64 emeralds.

Your own values and comments are never rewritten. An invalid value falls back to the default of that option with a warning in the log. A file that cannot be read as TOML is left untouched; the defaults are used and the log says what is wrong.

## Saved data

The lists of lost items are saved with the world in `data/secondchancetrader.dat` in the world folder, by player UUID, and survive restarts. Each item is saved in full, together with the Minecraft data version, so the items are upgraded the same way vanilla upgrades items when the world is opened in a newer Minecraft version.

A death drop that is still on the ground carries its owner's UUID under its own key, `secondchancetrader:owner`.

## Removing the mod

The world opens normally. `data/secondchancetrader.dat` is no longer read and can be deleted; the lost items on it can no longer be bought. Death drops still on the ground behave like any other item, and vanilla ignores the owner key on them. Wandering traders keep only their normal trades, since the lost item trades are never saved with them.

## Compatibility

- **Worthwhile Wandering Trader:** works as is, in both of its modes. The lost item trades are added after the trades Worthwhile Wandering Trader gives the trader.
- **keepInventory:** with the `keepInventory` game rule on, nothing drops on death, so nothing is ever lost or recorded.
- **Grave and corpse mods:** items that a grave or corpse mod keeps safe never lie on the ground, so they are never lost or recorded.

## Building from source

```
./gradlew build
```

The jars are written to `neoforge/build/libs/`, `forge/build/libs/` and `fabric/build/libs/`.

## License

MIT. See [LICENSE](LICENSE). The Fabric jar includes NightConfig, which is licensed under the LGPL-3.0.
