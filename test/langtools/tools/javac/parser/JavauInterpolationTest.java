/*
 * Copyright (c) 2026, Javau contributors. All rights reserved.
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.
 *
 * This code is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 * version 2 for more details (a copy is included in the LICENSE file that
 * accompanied this code).
 *
 * You should have received a copy of the GNU General Public License version
 * 2 along with this work; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin St, Fifth Floor, Boston, MA 02110-1301 USA.
 */

/*
 * @test
 * @summary Test Javau's simple-identifier interpolated strings
 * @modules jdk.compiler
 * @run main JavauInterpolationTest
 */

import java.io.IOException;
import java.net.URI;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;

public class JavauInterpolationTest {
    public static void main(String... args) throws Exception {
        Path work = Files.createTempDirectory("javau-interpolation-test");
        try {
            Path classes = Files.createDirectory(work.resolve("classes"));
            String validSource = """
                    public class InterpolationSubject {
                        public static String render(String name, int count) {
                            return f\"Hello {name}: {count}! {{literal}}\";
                        }
                        public static String ordinary(String f) {
                            return f + \"x\";
                        }
                    }
                    """;
            compile("InterpolationSubject", validSource, classes, true);
            try (URLClassLoader loader = new URLClassLoader(
                    new java.net.URL[] { classes.toUri().toURL() })) {
                Class<?> subject = loader.loadClass("InterpolationSubject");
                String rendered = (String) subject.getDeclaredMethod(
                        "render", String.class, int.class).invoke(null, "Ada", 7);
                if (!rendered.equals("Hello Ada: 7! {literal}")) {
                    throw new AssertionError("Unexpected interpolation result: " + rendered);
                }
                String ordinary = (String) subject.getDeclaredMethod(
                        "ordinary", String.class).invoke(null, "plain");
                if (!ordinary.equals("plainx")) {
                    throw new AssertionError("Ordinary Java concatenation changed: " + ordinary);
                }
            }

            assertFailure(work, "InvalidHole", """
                    public class InvalidHole {
                        String value(String name) { return f\"{name.length()}\"; }
                    }
                    """, "simple identifier");
            assertFailure(work, "MissingClose", """
                    public class MissingClose {
                        String value(String name) { return f\"hello {name\"; }
                    }
                    """, "expected }");
            assertFailure(work, "UnmatchedBrace", """
                    public class UnmatchedBrace {
                        String value() { return f\"hello }\"; }
                    }
                    """, "literal brace");
        } finally {
            try (var paths = Files.walk(work)) {
                paths.sorted(Comparator.reverseOrder()).forEach(path -> {
                    try {
                        Files.deleteIfExists(path);
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    }
                });
            }
        }
    }

    private static void assertFailure(Path work, String className, String source,
                                      String expectedMessage) throws IOException {
        Path output = Files.createDirectory(work.resolve(className));
        String diagnostics = compile(className, source, output, false);
        if (!diagnostics.contains(expectedMessage)) {
            throw new AssertionError("Expected diagnostic containing '" + expectedMessage
                    + "', got:\n" + diagnostics);
        }
    }

    private static String compile(String className, String source, Path output,
                                  boolean expectedSuccess)
            throws IOException {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            throw new AssertionError("No system Java compiler available");
        }
        DiagnosticCollector<JavaFileObject> collector = new DiagnosticCollector<>();
        JavaFileObject sourceFile = new SimpleJavaFileObject(
                URI.create("string:///" + className + ".java"), JavaFileObject.Kind.SOURCE) {
            @Override
            public CharSequence getCharContent(boolean ignoreEncodingErrors) {
                return source;
            }
        };
        boolean success;
        try (StandardJavaFileManager fileManager = compiler.getStandardFileManager(
                collector, Locale.ENGLISH, null)) {
            success = Boolean.TRUE.equals(compiler.getTask(null, fileManager, collector,
                    List.of("-proc:none", "-d", output.toString()), null,
                    List.of(sourceFile)).call());
        }
        StringBuilder messages = new StringBuilder();
        for (Diagnostic<? extends JavaFileObject> diagnostic : collector.getDiagnostics()) {
            messages.append(diagnostic.getMessage(Locale.ENGLISH)).append('\n');
        }
        if (success != expectedSuccess) {
            throw new AssertionError("Compilation success was " + success + ", expected "
                    + expectedSuccess + ":\n" + messages);
        }
        return messages.toString();
    }
}
