package id.nev.optiflow;

import net.minecraft.client.Minecraft;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Passive diagnostics. Values are sampled only; no GC or heap settings are changed.
 */
final class ClientDiagnostics {
    private static final int WINDOW_SIZE = 100;
    private static final int SAMPLE_INTERVAL_TICKS = 20;
    private static final long SLOW_TICK_NS = 50_000_000L;
    private static final long SEVERE_TICK_NS = 100_000_000L;

    private final Deque<Long> tickSamples = new ArrayDeque<>();
    private long tickStartedAt;
    private int ticksSinceMemorySample;

    private long lastTickNs;
    private double averageTickMs;
    private double p95TickMs;
    private long slowTicks;
    private long severeTicks;

    private long heapUsedBytes;
    private long heapCommittedBytes;
    private long heapMaxBytes;
    private long gcCount;
    private long gcTimeMs;

    void onTickStart(Minecraft client) {
        tickStartedAt = System.nanoTime();
    }

    void onTickEnd(Minecraft client) {
        if (tickStartedAt == 0L) {
            return;
        }

        long duration = Math.max(0L, System.nanoTime() - tickStartedAt);
        lastTickNs = duration;
        tickSamples.addLast(duration);

        if (duration >= SLOW_TICK_NS) {
            slowTicks++;
        }
        if (duration >= SEVERE_TICK_NS) {
            severeTicks++;
        }

        while (tickSamples.size() > WINDOW_SIZE) {
            tickSamples.removeFirst();
        }

        updateTickStatistics();

        if (++ticksSinceMemorySample >= SAMPLE_INTERVAL_TICKS) {
            ticksSinceMemorySample = 0;
            sampleJvmMemory();
        }
    }

    private void updateTickStatistics() {
        if (tickSamples.isEmpty()) {
            averageTickMs = 0.0;
            p95TickMs = 0.0;
            return;
        }

        long total = 0L;
        long[] sorted = new long[tickSamples.size()];
        int index = 0;

        for (long sample : tickSamples) {
            total += sample;
            sorted[index++] = sample;
        }

        java.util.Arrays.sort(sorted);
        averageTickMs = (total / (double) sorted.length) / 1_000_000.0;
        int p95Index = Math.min(sorted.length - 1,
                (int) Math.ceil(sorted.length * 0.95) - 1);
        p95TickMs = sorted[p95Index] / 1_000_000.0;
    }

    private void sampleJvmMemory() {
        Runtime runtime = Runtime.getRuntime();
        heapUsedBytes = runtime.totalMemory() - runtime.freeMemory();
        heapCommittedBytes = runtime.totalMemory();
        heapMaxBytes = runtime.maxMemory();

        long count = 0L;
        long time = 0L;
        for (GarbageCollectorMXBean bean : ManagementFactory.getGarbageCollectorMXBeans()) {
            if (bean.getCollectionCount() > 0L) {
                count += bean.getCollectionCount();
            }
            if (bean.getCollectionTime() > 0L) {
                time += bean.getCollectionTime();
            }
        }
        gcCount = count;
        gcTimeMs = time;
    }

    // Package-private accessors are used by the upcoming HUD implementation.
    long lastTickNs() { return lastTickNs; }
    double averageTickMs() { return averageTickMs; }
    double p95TickMs() { return p95TickMs; }
    long slowTicks() { return slowTicks; }
    long severeTicks() { return severeTicks; }
    long heapUsedBytes() { return heapUsedBytes; }
    long heapCommittedBytes() { return heapCommittedBytes; }
    long heapMaxBytes() { return heapMaxBytes; }
    long gcCount() { return gcCount; }
    long gcTimeMs() { return gcTimeMs; }
}
