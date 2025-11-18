package org.example.sortingbenchmark.model;

import java.util.List;

public class StatisticalSummary {
    private final double mean;
    private final double median;
    private final double standardDeviation;
    private final double confidenceInterval;
    private final double min;
    private final double max;
    private final int sampleSize;
    private final double variance;
    private final double coefficientOfVariation;

    public StatisticalSummary(List<Long> data) {
        this.sampleSize = data.size();
        this.mean = calculateMean(data);
        this.median = calculateMedian(data);
        this.variance = calculateVariance(data, mean);
        this.standardDeviation = Math.sqrt(variance);
        this.confidenceInterval = calculateConfidenceInterval(standardDeviation, sampleSize);
        this.min = data.stream().mapToLong(Long::longValue).min().orElse(0);
        this.max = data.stream().mapToLong(Long::longValue).max().orElse(0);
        this.coefficientOfVariation = (mean != 0) ? (standardDeviation / mean) * 100 : 0;
    }

    private double calculateMean(List<Long> data) {
        return data.stream().mapToLong(Long::longValue).average().orElse(0);
    }

    private double calculateMedian(List<Long> data) {
        List<Long> sorted = data.stream().sorted().toList();
        int size = sorted.size();
        if (size % 2 == 0) {
            return (sorted.get(size / 2 - 1) + sorted.get(size / 2)) / 2.0;
        } else {
            return sorted.get(size / 2);
        }
    }

    private double calculateVariance(List<Long> data, double mean) {
        if (data.size() <= 1) return 0;
        return data.stream()
                .mapToDouble(val -> Math.pow(val - mean, 2))
                .sum() / (data.size() - 1);
    }

    private double calculateConfidenceInterval(double stdDev, int sampleSize) {
        // 95% confidence interval with z-score of 1.96
        if (sampleSize <= 1) return 0;
        return 1.96 * (stdDev / Math.sqrt(sampleSize));
    }

    // Getters
    public double getMean() { return mean; }
    public double getMedian() { return median; }
    public double getStandardDeviation() { return standardDeviation; }
    public double getConfidenceInterval() { return confidenceInterval; }
    public double getMin() { return min; }
    public double getMax() { return max; }
    public int getSampleSize() { return sampleSize; }
    public double getVariance() { return variance; }
    public double getCoefficientOfVariation() { return coefficientOfVariation; }

    // Additional utility methods for reporting
    public double getMeanMillis() {
        return mean / 1_000_000.0;
    }

    public double getStandardDeviationMillis() {
        return standardDeviation / 1_000_000.0;
    }

    public String getVariabilityDescription() {
        if (coefficientOfVariation < 5) return "Very Consistent";
        else if (coefficientOfVariation < 15) return "Consistent";
        else if (coefficientOfVariation < 30) return "Moderately Variable";
        else return "Highly Variable";
    }
}