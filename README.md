# Player Highlight

A client-side **Fabric** mod for **Minecraft 1.21.11** that tints chosen players so you can spot them quickly.

| List   | Color | Opacity |
|--------|-------|---------|
| Enemy  | Red   | 85%     |
| Friend | Gray  | 75%     |

- Menu (GUI) with **Add Enemy** / **Add Friend**, name box, both lists and remove buttons
- Mod **ON/OFF** toggle
- Rebindable key (default `H`) in *Options → Controls → Key Binds*
- Commands, plus a JSON config for colors and opacity
- Client-side only: nothing needs to be installed on the server

> The whole player is tinted: skin, armor, elytra and cape. Armor/elytra/cape take the color but stay solid
> (opacity applies to the skin only).
>
> The mod only tints the player model. It does **not** render players through walls.
> Some servers restrict client mods, so check the rules of the server you play on.

## Requirements

- Minecraft 1.21.11
- [Fabric Loader](https://fabricmc.net/use/) 0.18.4 or newer
- [Fabric API](https://modrinth.com/mod/fabric-api)
- Java 21

## Install

1. Install Fabric Loader for 1.21.11.
2. Put Fabric API and `playerhighlight-<version>.jar` in your `.minecraft/mods` folder.
3. Start the game.

## Usage

Press **H** (or type `/hl`) to open the menu.

### Commands

```
/hl                     open the menu
/hl toggle | on | off | status
/hl enemy  add <name> | remove <name> | list | clear
/hl friend add <name> | remove <name> | list | clear
```

A player can only be in one list at a time: adding someone as an enemy removes them from friends, and the other way round.

### Config

`.minecraft/config/playerhighlight.json`

```json
{
  "enabled": true,
  "enemyColor": "#FF2020",
  "enemyOpacity": 85,
  "friendColor": "#808080",
  "friendOpacity": 75,
  "enemies": [],
  "friends": []
}
```

Use `"#202020"` as `friendColor` if you prefer black. Opacity is 0 to 100.

## Build from source

You need JDK 21 and Gradle 9.2+ (or IntelliJ IDEA, which sets Gradle up for you).

```bash
gradle wrapper        # one time, creates ./gradlew
./gradlew runClient   # start Minecraft with the mod
./gradlew build       # jar ends up in build/libs/
```

After running `gradle wrapper`, commit the generated `gradlew`, `gradlew.bat` and `gradle/wrapper/` files.

## Releases

Pushing a tag like `v1.0.0` builds the mod on GitHub Actions and attaches the jar to a GitHub release.

```bash
git tag v1.0.0
git push origin v1.0.0
```

## License

[MIT](LICENSE)
