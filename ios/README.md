# XJavau on iOS

This experimental bridge targets the OpenJDK 25.0.5.1-based Javau source tree. `XJavauRuntime` is an Objective-C++ bridge for embedding the interpreter-only Javau runtime in an iOS app. It uses the JNI Invocation API and passes `-Xint` before launching a Java `main(String[])` method.

## App integration

1. Build the OpenJDK fork for Darwin/arm64 with an Apple SDK on macOS.
2. Link the resulting interpreter-only VM and JNI headers into the app. Do not use `dlopen`.
3. Add `XJavauRuntime.mm` and `XJavauRuntime.h` to the Xcode target.
4. Add the application JAR/classes to **Copy Bundle Resources**.
5. Start the Java entry point:

```objc
[XJavauRuntime startMainClass:@"com.example.Main"
                     classpath:[[NSBundle mainBundle] pathForResource:@"app" ofType:@"jar"]
                     arguments:@[]
                         error:&error];
```

## Restrictions

- JIT and runtime-generated executable code are not used; `-Xint` is enforced by the bridge.
- The runtime is statically embedded; there is no dynamic JVM loading.
- Desktop-only services such as Attach/JVMTI agents must be disabled for the iOS image.
- The final build and code signing require macOS, Xcode, and an Apple SDK. Linux cannot produce a signed iOS app.

The wrapper is the integration layer; the actual iOS OpenJDK target still requires a Darwin/arm64 port of the OpenJDK native build and must be validated on Apple's toolchain.
