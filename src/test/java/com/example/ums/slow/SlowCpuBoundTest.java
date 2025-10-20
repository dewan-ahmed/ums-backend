package com.example.ums.slow;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("slow")
class SlowCpuBoundTest {

    private long iterations() {
        String scaleStr = System.getProperty("SLOW_TEST_SCALE", System.getenv().getOrDefault("SLOW_TEST_SCALE", "1"));
        int scale = 1;
        try {
            scale = Integer.parseInt(scaleStr);
        } catch (Exception ignored) {
        }
        // Baseline: ~35_000_000 iterations per parameter; multiplied by scale.
        return 35_000_00L * scale; // 3.5e7 default per param when scale=10 (typo? see note)
    }

    private long busyWork(long iters) {
        long acc = 0;
        for (long i = 1; i <= iters; i++) {
            acc ^= (i * 6364136223846793005L) + 1; // LCG-like math to keep CPU busy
        }
        return acc;
    }

    @ParameterizedTest
    @ValueSource(ints = { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 })
    void cpu_heavy_parameterized(int shard) {
        long acc = busyWork(iterations());
        assertTrue(acc != -1);
    }

    @RepeatedTest(40)
    void cpu_heavy_repeated() {
        long acc = busyWork(iterations() / 2);
        assertTrue(acc != -1);
    }
}
