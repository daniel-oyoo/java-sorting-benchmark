package org.example.sortingbenchmark.model;

public class MemoryStats {
    private long usedMemory;
    private long freeMemory;
    private long totalMemory;
    private long maxMemory;

    public MemoryStats() {
        Runtime runtime = Runtime.getRuntime();
        runtime.gc(); // Suggest garbage collection

        this.usedMemory = runtime.totalMemory() - runtime.freeMemory();
        this.freeMemory = runtime.freeMemory();
        this.totalMemory = runtime.totalMemory();
        this.maxMemory = runtime.maxMemory();
    }

    public long getUsedMemory() { return usedMemory; }
    public long getFreeMemory() { return freeMemory; }
    public long getTotalMemory() { return totalMemory; }
    public long getMaxMemory() { return maxMemory; }

    public static long getMemoryUsage() {
        Runtime runtime = Runtime.getRuntime();
        runtime.gc();
        return runtime.totalMemory() - runtime.freeMemory();
    }
}