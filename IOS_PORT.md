# iOS port plan

This fork keeps Java/.class/JAR compatibility and uses an interpreter-first runtime on iOS. It does not generate executable code at runtime. The `-Xjavau` mode is shared by desktop and iOS and reuses HotSpot's existing interpreter-only path.

## iOS constraints and design

- No JIT or runtime-generated executable memory.
- Use the bytecode interpreter and bundle application classes/resources inside the app.
- Build a Darwin/arm64 native launcher and embedded VM runtime.
- Disable or replace Attach API, JVMTI agents, dynamic library loading, and other desktop-only facilities where unavailable.
- Keep JNI only for statically linked/native methods explicitly bundled with the app.
- Validate on Simulator and a physical device using an Apple SDK; the Linux sandbox cannot perform the final Apple link/sign step.

## Stages

1. `-Xjavau` interpreter-first mode on desktop (implemented in `arguments.cpp`).
2. Darwin/arm64 configuration and iOS launcher.
3. Compile-time exclusion of JIT/dynamic-code paths for the iOS image.
4. Minimal module image and class/resource bundle integration.
5. Simulator and device tests.
