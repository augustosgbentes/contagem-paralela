package br.unifor.cpc;

import java.util.Arrays;

public record Stats(int n, double mean, double stdDev, double min, double max,
                    double median, double ci95Low, double ci95High) {
    private static final double[] T95 = {
        12.706, 4.303, 3.182, 2.776, 2.571, 2.447, 2.365, 2.306, 2.262, 2.228,
        2.201, 2.179, 2.160, 2.145, 2.131, 2.120, 2.110, 2.101, 2.093, 2.086,
        2.080, 2.074, 2.069, 2.064, 2.060, 2.056, 2.052, 2.048, 2.045, 2.042 };

    public static Stats of(double[] values) {
        int n = values.length;
        double[] v = values.clone();
        Arrays.sort(v);
        double sum = 0;
        for (double x : v) sum += x;
        double mean = sum / n;
        double sq = 0;
        for (double x : v) sq += (x - mean) * (x - mean);
        double sd = n > 1 ? Math.sqrt(sq / (n - 1)) : 0;
        double median = n % 2 == 1 ? v[n / 2] : (v[n / 2 - 1] + v[n / 2]) / 2;
        double t = n > 1 ? (n - 1 <= T95.length ? T95[n - 2] : 1.96) : 0;
        double half = n > 1 ? t * sd / Math.sqrt(n) : 0;
        return new Stats(n, mean, sd, v[0], v[n - 1], median, mean - half, mean + half);
    }

    public double cvPercent() {
        return mean == 0 ? 0 : 100 * stdDev / mean;
    }
}
