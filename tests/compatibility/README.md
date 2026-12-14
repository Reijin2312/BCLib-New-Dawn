# Ascendant Arcana and the anvil screen

Launch a fresh Minecraft 1.21.1 instance with the BCLib JAR under test, Ascendant Arcana `0.14-SNAPSHOT-10`, and their dependencies. Set the JVM option `-Dmixin.debug.export=true`, then wait for the title screen.

Run `python tests/compatibility/check-ascendant-arcana.py /path/to/instance --loader fabric` or use `--loader neoforge` on NeoForge. The checker verifies that the client loaded and that the transformed anvil screen contains the Ascendant Arcana hook.
