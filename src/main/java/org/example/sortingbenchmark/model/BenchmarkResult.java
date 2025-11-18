package org.example.sortingbenchmark.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "benchmark_results")
public class BenchmarkResult {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String algorithm;
    private String dataType;
    private int arraySize;
    private long timeNanos;
    private long memoryUsed;
    private int iterations;
    private double mean;
    private double standardDeviation;
    private double confidenceInterval;
    private LocalDateTime timestamp;

    // New fields for enhanced reporting
    private double timeMemoryRatio;
    private String performanceCategory;
    private boolean isSortedCorrectly;
    private double growthRate;

    // Constructors
    public BenchmarkResult() {
        this.timestamp = LocalDateTime.now();
    }

    public BenchmarkResult(String algorithm, String dataType, int arraySize,
                           long timeNanos, long memoryUsed, int iterations,
                           double mean, double standardDeviation, double confidenceInterval) {
        this();
        this.algorithm = algorithm;
        this.dataType = dataType;
        this.arraySize = arraySize;
        this.timeNanos = timeNanos;
        this.memoryUsed = memoryUsed;
        this.iterations = iterations;
        this.mean = mean;
        this.standardDeviation = standardDeviation;
        this.confidenceInterval = confidenceInterval;
        this.timeMemoryRatio = (memoryUsed > 0) ? (double) timeNanos / memoryUsed : 0;
        this.performanceCategory = calculatePerformanceCategory(timeNanos);
        this.isSortedCorrectly = true; // Default, should be verified
    }

    private String calculatePerformanceCategory(long timeNanos) {
        if (timeNanos < 1_000_000) return "EXCELLENT";
        else if (timeNanos < 10_000_000) return "GOOD";
        else if (timeNanos < 100_000_000) return "AVERAGE";
        else return "SLOW";
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getAlgorithm() { return algorithm; }
    public void setAlgorithm(String algorithm) { this.algorithm = algorithm; }

    public String getDataType() { return dataType; }
    public void setDataType(String dataType) { this.dataType = dataType; }

    public int getArraySize() { return arraySize; }
    public void setArraySize(int arraySize) { this.arraySize = arraySize; }

    public double getTimeNanos() { return timeNanos; }
    public void setTimeNanos(long timeNanos) { this.timeNanos = timeNanos; }

    public long getMemoryUsed() { return memoryUsed; }
    public void setMemoryUsed(long memoryUsed) { this.memoryUsed = memoryUsed; }

    public int getIterations() { return iterations; }
    public void setIterations(int iterations) { this.iterations = iterations; }

    public double getMean() { return mean; }
    public void setMean(double mean) { this.mean = mean; }

    public double getStandardDeviation() { return standardDeviation; }
    public void setStandardDeviation(double standardDeviation) { this.standardDeviation = standardDeviation; }

    public double getConfidenceInterval() { return confidenceInterval; }
    public void setConfidenceInterval(double confidenceInterval) { this.confidenceInterval = confidenceInterval; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public double getTimeMemoryRatio() { return timeMemoryRatio; }
    public void setTimeMemoryRatio(double timeMemoryRatio) { this.timeMemoryRatio = timeMemoryRatio; }

    public String getPerformanceCategory() { return performanceCategory; }
    public void setPerformanceCategory(String performanceCategory) { this.performanceCategory = performanceCategory; }

    public boolean isSortedCorrectly() { return isSortedCorrectly; }
    public void setSortedCorrectly(boolean sortedCorrectly) { isSortedCorrectly = sortedCorrectly; }

    public double getGrowthRate() { return growthRate; }
    public void setGrowthRate(double growthRate) { this.growthRate = growthRate; }

    // Utility methods for DTO conversion and reporting
    public double getTimeMillis() {
        return timeNanos / 1_000_000.0;
    }

    public double getMemoryKB() {
        return memoryUsed / 1024.0;
    }

    public double getEfficiencyScore() {
        double timeScore = Math.max(0, 100 - (getTimeMillis() / 100));
        double memoryScore = Math.max(0, 100 - (getMemoryKB() / 1024));
        double consistencyScore = Math.max(0, 100 - (standardDeviation / mean * 100));
        return (timeScore * 0.5 + memoryScore * 0.3 + consistencyScore * 0.2);
    }

    public String getVariabilityDescription() {
        if (mean == 0) return "N/A";
        double coefficientOfVariation = (standardDeviation / mean) * 100;
        if (coefficientOfVariation < 5) return "Very Consistent";
        else if (coefficientOfVariation < 15) return "Consistent";
        else if (coefficientOfVariation < 30) return "Moderately Variable";
        else return "Highly Variable";
    }

    // Convert to DTO
    public org.example.sortingbenchmark.web.ResultDTO toDTO() {
        return org.example.sortingbenchmark.web.ResultDTO.fromBenchmarkResult(this);
    }

    @Override
    public String toString() {
        return String.format("BenchmarkResult{algorithm='%s', dataType='%s', size=%d, time=%.2fms, memory=%.2fKB, efficiency=%.1f}",
                algorithm, dataType, arraySize, getTimeMillis(), getMemoryKB(), getEfficiencyScore());
    }
}