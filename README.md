# CobbleTrain

A Cobblemon add-on for Minecraft 1.21.1 (Fabric and NeoForge).

## Training

1. Send out one of your Pokémon.
2. Select another healthy Pokémon in your party.
3. Aim at the Pokémon you sent out and press the normal battle/send-out key (R by default).

The battle is a native singles battle with the selected Pokémon on your side and the sent-out Pokémon controlled by Cobblemon's battle AI. Neither Pokémon can be on both teams. The HP of both Pokémon returns to its pre-battle value on battle end, including a defeat or early exit. Knocked-out Pokémon are recalled safely and can be sent out again immediately after training. On a player victory, the standard battle XP award is divided between the two Pokémon (the extra point for an odd award goes to the winner).

Install the mod on the client and server. Singleplayer also works with both sides running locally.

## Build

Java 21, Minecraft 1.21.1, Cobblemon 1.8.4, Fabric Loader 0.17.3, NeoForge 21.1.214.

`./gradlew :fabric:build :neoforge:build`

GitHub Actions builds each loader and uploads its distribution JAR as an artifact. No external publication is configured.

## License

LGPL-3.0-only. See [LICENSE](LICENSE) and [COPYING](COPYING).
