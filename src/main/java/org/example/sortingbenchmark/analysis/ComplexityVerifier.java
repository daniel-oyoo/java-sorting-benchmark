package org.example.sortingbenchmark.analysis;

import org.apache.commons.math3.stat.regression.SimpleRegression;

import java.util.List;

public class ComplexityVerifier {

    public static ComplexityResult verifyTimeComplexity(List<Integer> sizes, List<Double> times,
                                                        String expectedComplexity) {
        SimpleRegression regression = new SimpleRegression();

        // Transform data based on expected complexity
        for (int i = 0; i < sizes.size(); i++) {
            double x = transformX(sizes.get(i), expectedComplexity);
            double y = Math.log(times.get(i)); // Log time for linear relationship
            regression.addData(x, y);
        }

        double rSquared = regression.getRSquare();
        double slope = regression.getSlope();

        String verifiedComplexity = determineComplexity(rSquared, slope, expectedComplexity);
        double confidence = rSquared * 100;

        return new ComplexityResult(expectedComplexity, verifiedComplexity, confidence, rSquared);
    }

    private static double transformX(int size, String complexity) {
        return switch (complexity) {
            case "O(n)" -> size;
            case "O(n log n)" -> size * Math.log(size);
            case "O(n²)" -> size * size;
            case "O(log n)" -> Math.log(size);
            default -> size;
        };
    }

    private static String determineComplexity(double rSquared, double slope, String expected) {
        if (rSquared > 0.95) {
            return expected; // Strong correlation with expected complexity
        } else if (rSquared > 0.85) {
            return expected + " (moderate fit)";
        } else {
            return "Uncertain - poor fit with expected complexity";
        }
    }

    public static class ComplexityResult {
        public final String expected;
        public final String verified;
        public final double confidence;
        public final double rSquared;

        public ComplexityResult(String expected, String verified, double confidence, double rSquared) {
            this.expected = expected;
            this.verified = verified;
            this.confidence = confidence;
            this.rSquared = rSquared;
        }
    }
}