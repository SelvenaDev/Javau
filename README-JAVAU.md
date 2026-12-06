# Javau — OpenJDK 25 fork

Javau is based on OpenJDK 25.0.5.1. The default desktop/server mode keeps HotSpot's normal tiered JIT enabled. `-Xjavau` is an optional interpreter-only **runtime mode**; it disables compilation for that invocation, but does not remove compiler code from a server VM binary.

```bash
# Normal desktop mode: HotSpot JIT is enabled by default
java MyProgram

# Interpreter-only mode (for testing or constrained experiments)
java -Xjavau MyProgram
```

## Javau string interpolation

Javau adds a small `f"..."` syntax. Braces accept one simple Java identifier, and doubled braces produce literal braces:

```java
String greeting = f"Hello, {name}!";
String example = f"Map: {{key}}; value: {value}";
```

The parser lowers this to ordinary Java string concatenation, so normal Java conversion and evaluation rules apply in both JIT and interpreter modes. The initial implementation intentionally does not support arbitrary expressions such as `{user.name}`, format specifiers, or interpolated text blocks. The `f` must be immediately adjacent to the string literal.

## Measuring execution modes

A dependency-free microbenchmark compares a warmed arithmetic/method-call loop in the normal JIT mode and `-Xjavau`. It runs seven fresh processes per mode by default, uses a fixed heap, and reports the median and range; it also prints the VM, OS, CPU count, and JVM arguments. Run it with the same build under test:

```bash
JAVA="$PWD/build/linux-aarch64/jdk/bin/java" \
JAVAC="$PWD/build/linux-aarch64/jdk/bin/javac" \
./benchmark/javau/run.sh
```

This is a mode comparison, not a game benchmark or proof that Javau is faster than another JDK. No speedup over standard OpenJDK is promised; representative application benchmarks and measurement on target hardware are required before making such a claim.

## Mobile status

The iOS files currently contain a JNI bridge prototype and a port plan, not a runnable or distributable JVM. The iOS workflow syntax-checks the bridge; it does not compile or link HotSpot, produce an app, or validate execution on an Apple device. `-Xjavau` is not a compile-time JIT exclusion or a completed mobile runtime. See [`IOS_PORT.md`](IOS_PORT.md) for the remaining work.

This is source code, not a ready-to-install Minecraft runtime. Minecraft compatibility has not been tested, and no released desktop or mobile binaries are provided.
