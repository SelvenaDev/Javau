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

import java.lang.management.ManagementFactory;

/**
 * A dependency-free hot-loop benchmark for comparing the normal HotSpot mode
 * with Javau's interpreter-only -Xjavau mode. This is not a game benchmark.
 */
public final class JavauModeBenchmark {
    private static final int OPERATIONS_PER_BATCH = 1024;
    private static volatile long blackhole;

    private JavauModeBenchmark() { }

    public static void main(String... args) {
        long warmupMillis = args.length > 0 ? Long.parseLong(args[0]) : 1_000;
        long measurementMillis = args.length > 1 ? Long.parseLong(args[1]) : 2_000;
        if (warmupMillis < 0 || measurementMillis <= 0) {
            throw new IllegalArgumentException("warmup must be non-negative and measurement positive");
        }

        System.out.println("java.version=" + System.getProperty("java.version"));
        System.out.println("java.vm.name=" + System.getProperty("java.vm.name"));
        System.out.println("os=" + System.getProperty("os.name") + " "
                + System.getProperty("os.arch"));
        System.out.println("availableProcessors="
                + Runtime.getRuntime().availableProcessors());
        System.out.println("vmArgs=" + ManagementFactory.getRuntimeMXBean().getInputArguments());
        System.out.println("warmupMillis=" + warmupMillis
                + " measurementMillis=" + measurementMillis);

        runForMillis(warmupMillis);
        long start = System.nanoTime();
        long operations = runForMillis(measurementMillis);
        long elapsed = System.nanoTime() - start;
        double operationsPerSecond = operations * 1_000_000_000.0 / elapsed;
        System.out.printf("operations=%d elapsedMillis=%.3f opsPerSecond=%.2f checksum=%d%n",
                operations, elapsed / 1_000_000.0, operationsPerSecond, blackhole);
    }

    private static long runForMillis(long millis) {
        long deadline = System.nanoTime() + millis * 1_000_000L;
        long operations = 0;
        long value = blackhole + 0x9E3779B97F4A7C15L;
        while (System.nanoTime() < deadline) {
            for (int i = 0; i < OPERATIONS_PER_BATCH; i++) {
                value = step(value + i);
            }
            operations += OPERATIONS_PER_BATCH;
        }
        blackhole = value;
        return operations;
    }

    private static long step(long value) {
        value ^= value >>> 30;
        value *= 0xBF58476D1CE4E5B9L;
        value ^= value >>> 27;
        value *= 0x94D049BB133111EBL;
        return value ^ (value >>> 31);
    }
}
