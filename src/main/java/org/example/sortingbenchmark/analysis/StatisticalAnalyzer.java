package org.example.sortingbenchmark.analysis;

import org.example.sortingbenchmark.model.StatisticalSummary;
import org.apache.commons.math3.stat.regression.SimpleRegression;

import java.util.List;

public class StatisticalAnalyzer {

    public static double calculateCorrelation(List<Double> x, List<Double> y) {
        if (x.size() != y.size() || x.size() < 2) {
            return 0;
        }

        SimpleRegression regression = new SimpleRegression();
        for (int i = 0; i < x.size(); i++) {
            regression.addData(x.get(i), y.get(i));
        }

        return regression.getR();
    }

    public static boolean isStatisticallySignificant(StatisticalSummary control,
                                                     StatisticalSummary treatment,
                                                     double alpha) {
        // Simplified t-test calculation
        double se = Math.sqrt(
                Math.pow(control.getStandardDeviation(), 2) / control.getSampleSize() +
                        Math.pow(treatment.getStandardDeviation(), 2) / treatment.getSampleSize()
        );

        if (se == 0) return false;

        double tStat = Math.abs(control.getMean() - treatment.getMean()) / se;
        double criticalValue = 1.96; // For large samples and alpha=0.05

        return tStat > criticalValue;
    }

    public static double calculateEffectSize(StatisticalSummary control,
                                             StatisticalSummary treatment) {
        double pooledStd = Math.sqrt(
                (Math.pow(control.getStandardDeviation(), 2) +
                        Math.pow(treatment.getStandardDeviation(), 2)) / 2
        );

        return Math.abs(control.getMean() - treatment.getMean()) / pooledStd;
    }
}