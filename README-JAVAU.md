# Javau — OpenJDK fork

This repository is an OpenJDK 21.0.10-based fork. It keeps Java/.class/JAR compatibility and adds `-Xluau`, an interpreter-first mode intended for deterministic startup and a future iOS runtime.

```bash
java -Xluau MyProgram
```

The iOS port is interpreter-only: no JIT or runtime-generated executable code. See `IOS_PORT.md`.
