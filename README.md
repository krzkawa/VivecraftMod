# Test builds of Vivecraft for QuestCraft

These are unofficial builds that the test app of [krzkawa/Pojlib](https://github.com/krzkawa/Pojlib/tree/mojolauncher-migration) downloads.
They aren't made or supported by the Vivecraft or QuestCraft teams.

| File | Source | SHA-256 |
| --- | --- | --- |
| `26.2/vivecraft-26.2-1.3.15-fabric.jar` | branch [OpenXR-26.2](https://github.com/krzkawa/VivecraftMod/tree/OpenXR-26.2), commit f9a4edbd, unchanged | 68fa6f8a96e9be751c7b4fe1852165cb134429043af7e36ae9b3c0a4bf60674c |

Built with `./gradlew :fabric:assemble` on Java 25, with Forge and NeoForge turned off in `local.properties`.

`26.2/vivecraft-26.2-1.3.15-mojo.1-fabric.jar`: branch `mojolauncher-26.2`, commit f529d0eb, sha256 650e6c16df6c58790bccfcbfe43f0141b67818515fadb2525989fc46652775f5. Fixes a crash with Sodium when a world opens.

`26.2/vivecraft-26.2-1.3.15-mojo.2-fabric.jar`: branch `mojolauncher-26.2`, commit cc510662, sha256 2ed3da281d653bbeb54668ac2a326d7f47c3fb9a49cacfc451296ac6a0acdac8. Uses multiview in worlds.

`26.2/vivecraft-26.2-1.3.15-mojo.3-fabric.jar`: branch `mojolauncher-26.2`, commit b7325bd6, sha256 85d58ff0fccaaff6ad1d48742b6e07bdf08361e3fc410519ce0ff4d58cf6836e. Pauses instead of closing when the headset pauses VR, and exits cleanly.

`26.2/vivecraft-26.2-1.3.15-mojo.4-fabric.jar`: branch `mojolauncher-26.2`, commit cc53afa5, sha256 9637acf16b08c6c30c54f529a2e825645dbb3b2e25a7d897a7eac3e1e106a896. Uses the controller layout of QuestCraft for 1.21.11 and fixes the controller input.

`26.2/vivecraft-26.2-1.3.15-mojo.5-fabric.jar`: branch `mojolauncher-26.2`, commit 455246a2, sha256 5927d41fc697f5d58a73873d0e17eec911882e2b9647b12bbe1f007c8e689388. Sprints when the left thumbstick is clicked.

`26.3/vivecraft-26.3-1.3.19-mojo.1-fabric.jar`: branch `mojolauncher-26.3`, commit da68790e, sha256 a7e0caeb77153e79ce6e8cda4e7ddb04f3c40d4183afbc29d6cdda48d34d73a1. Everything above for Minecraft 26.3. Only tested on a PC so far.

`26.4/vivecraft-26.4-1.3.19-a1-mojo.1-fabric.jar`: branch `mojolauncher-26.4`, commit 2184d5a9, sha256 59a9ae611dc7aa2da858895d54ded217cc2cb989fe8bc083389384db3cdf3f2f. The same for Minecraft 26.4 and 26.4.1, based on an alpha of Vivecraft. Only tested on a PC so far.

`26.1/vivecraft-26.1.2-1.3.19-mojo.1-fabric.jar`: branch `mojolauncher-26.1`, commit 9f3890a9, sha256 e8a08c5a246dafcac7988ec934be299eeb39ebbe0e9168568b4834e8f96a014b. The same for Minecraft 26.1.2. Only tested on a PC so far.
