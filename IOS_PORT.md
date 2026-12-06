# iOS port status and plan

The repository contains an iOS JNI launcher/bridge prototype and source-level checks only. It does **not** currently contain a runnable iOS JVM, an `.app`, or a device-tested runtime. The existing GitHub Actions workflow syntax-checks the Objective-C++ bridge; it does not compile or link HotSpot.

## Execution modes and build variants

- The ordinary `server` JVM build includes HotSpot's interpreter and tiered C1/C2 JIT compilers. This remains the recommended desktop mode.
- `-Xjavau` selects HotSpot's mixed interpreter/JIT performance mode for one process. Use `-Xint` for interpreter-only execution. The server binary still contains the compiler implementation, so neither flag is a compiler-free mobile build or a compile-time security boundary.
- OpenJDK's `core` JVM variant is documented as interpreter-only with no compiler. It is a more appropriate starting point for a compiler-free port on platforms supported by the build system, but this repository has not built or validated an iOS `core` image. Linux/host support does not imply Darwin/iOS support.

## Work required for a real iOS runtime

1. Add and maintain a Darwin/arm64 iOS target in the OpenJDK and HotSpot build system, including an interpreter-only configuration that excludes compiler components at build time.
2. Build and statically link the VM and native launcher with an Apple SDK; audit executable-memory paths, dynamic library loading, Attach API, JVMTI agents, and unsupported desktop services.
3. Create a minimal runtime/module image and bundle application classes and resources in the app. Define the supported Java API profile explicitly.
4. Add CI that builds and links the actual VM for simulator and device targets, then run a simulator smoke test covering launch, arguments, output, errors, and shutdown.
5. Validate signing and execution on a physical device. Linux bridge syntax checks are not a substitute for these stages.

Until these milestones are complete, Javau should be treated as an OpenJDK 25 source fork with a desktop JIT mode and a runtime interpreter-only option—not as an iOS/mobile JVM.
