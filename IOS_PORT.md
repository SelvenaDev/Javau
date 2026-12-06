# iOS port plan

This fork is based on OpenJDK 25.0.5.1 and keeps Java/.class/JAR compatibility. Its `-Xjavau` mode uses HotSpot's interpreter-only path; it does not generate executable code at runtime.

## iOS constraints and design

- No JIT or runtime-generated executable memory.
- Use the bytecode interpreter and bundle application classes/resources inside the app.
- Build a Darwin/arm64 native launcher and embedded VM runtime.
- Disable or replace Attach API, JVMTI agents, dynamic library loading, and other desktop-only facilities where unavailable.
- Keep JNI only for statically linked/native methods explicitly bundled with the app.
- Validate on Simulator and a physical device using an Apple SDK; a Linux build cannot perform the final Apple link/sign step.

## Stages

1. `-Xjavau` interpreter-first mode on desktop (implemented in `src/hotspot/share/runtime/arguments.cpp`).
2. Darwin/arm64 configuration and iOS launcher.
3. Compile-time exclusion of JIT/dynamic-code paths for the iOS image.
4. Minimal module image and class/resource bundle integration.
5. Simulator and device tests.
