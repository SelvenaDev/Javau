# Javau — OpenJDK 25 fork

This branch is based on the OpenJDK 25.0.5.1 update source. It preserves the regular HotSpot runtime and adds `-Xjavau`, an interpreter-only mode that disables compilation and background compilation.

```bash
java -Xjavau MyProgram
```

The normal Java launcher mode remains available when `-Xjavau` is omitted. This is source code, not a ready-to-install Minecraft runtime; no Minecraft compatibility testing or prebuilt desktop binary is currently provided. Minecraft performance with `-Xjavau` is expected to be poor because the JIT compiler is disabled.

The iOS port is experimental and interpreter-only. See [`IOS_PORT.md`](IOS_PORT.md) for its current scope.
