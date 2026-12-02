package br.unifor.cpc;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.DoubleUnaryOperator;

import javax.imageio.ImageIO;

public final class ChartGenerator {
    static final Color SURFACE = Color.WHITE;
    static final Color TEXT = new Color(0x191919);
    static final Color TEXT2 = new Color(0x666666);
    static final Color GRID = new Color(0xE6E6E6);
    static final Color AXIS = new Color(0xB3B3B3);
    static final Color[] SERIES = {
        new Color(0x257de0), new Color(0xf47230), new Color(0x00b894), new Color(0xf2a600),
        new Color(0xee7fac), new Color(0x008a17), new Color(0x6a4ce2), new Color(0xec4647) };

    static final String SERIAL = "SerialCPU", CPU = "ParallelCPU", GPU = "ParallelGPU";

    public interface Chart {
        String fileName();
        String title();
        void draw(Graphics2D g, int w, int h);
    }

    record Row(String dataset, long chars, String word, String method, int config, int n, int count,
               double mean, double sd, double ciLow, double ciHigh, double speedup,
               double inMs, double kernelMs, double outMs) { }

    record Raw(String dataset, String word, String method, int config, double ms) { }

    public static void main(String[] args) throws IOException {
        Path dir = Path.of(args.length > 0 ? args[0] : "resultados");
        generateAll(dir.resolve("resumo.csv"), dir);
        System.out.println("Gráficos gerados em " + dir.toAbsolutePath());
    }

    public static void generateAll(Path summaryCsv, Path outDir) throws IOException {
        for (Chart c : buildCharts(summaryCsv)) {
            int w = 900, h = 540, scale = 2;
            BufferedImage img = new BufferedImage(w * scale, h * scale, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = img.createGraphics();
            g.scale(scale, scale);
            c.draw(g, w, h);
            g.dispose();
            ImageIO.write(img, "png", outDir.resolve(c.fileName()).toFile());
        }
    }

    public static List<Chart> buildCharts(Path summaryCsv) throws IOException {
        List<Row> rows = new ArrayList<>();
        List<String> lines = Files.readAllLines(summaryCsv, StandardCharsets.UTF_8);
        for (String l : lines.subList(1, lines.size())) {
            String[] f = l.split(",", -1);
            rows.add(new Row(f[0], Long.parseLong(f[1]), f[2], f[3], Integer.parseInt(f[4]),
                Integer.parseInt(f[5]), Integer.parseInt(f[6]), d(f[8]), d(f[9]), d(f[14]), d(f[15]),
                d(f[16]), d(f[18]), d(f[19]), d(f[20])));
        }
        List<Raw> raws = new ArrayList<>();
        Path rawCsv = summaryCsv.resolveSibling("resultados_brutos.csv");
        if (Files.exists(rawCsv)) {
            List<String> rl = Files.readAllLines(rawCsv, StandardCharsets.UTF_8);
            for (String l : rl.subList(1, rl.size())) {
                String[] f = l.split(",", -1);
                raws.add(new Raw(f[1], f[3], f[4], Integer.parseInt(f[5]), d(f[8])));
            }
        }

        String word = rows.get(0).word;
        List<Row> w = rows.stream().filter(r -> r.word.equals(word)).toList();
        List<String> datasets = w.stream().map(Row::dataset).distinct().toList();
        int cores = w.stream().filter(r -> r.method.equals(CPU)).mapToInt(Row::config).max().orElse(1);

        List<Chart> charts = new ArrayList<>();
        charts.add(timeVsSize(w, datasets, word));
        charts.add(speedupBars(w, datasets, word));
        charts.add(speedupVsThreads(w, datasets, word));
        if (w.stream().anyMatch(r -> r.method.equals(GPU))) {
            charts.add(gpuStages(w, datasets, word));
            charts.add(gpuLocalSize(w, datasets, word));
        }
        if (!raws.isEmpty()) charts.add(samplesStrip(w, raws, datasets, word));
        return charts;
    }

    private static double d(String s) {
        return s == null || s.isBlank() ? Double.NaN : Double.parseDouble(s);
    }

    private static Row serial(List<Row> rows, String ds) {
        return rows.stream().filter(r -> r.dataset.equals(ds) && r.method.equals(SERIAL)).findFirst().orElse(null);
    }

    private static Row best(List<Row> rows, String ds, String method) {
        return rows.stream().filter(r -> r.dataset.equals(ds) && r.method.equals(method))
            .min((a, b) -> Double.compare(a.mean, b.mean)).orElse(null);
    }

    static Chart timeVsSize(List<Row> rows, List<String> datasets, String word) {
        List<String> ds = datasets.stream()
            .sorted((a, b) -> Long.compare(serial(rows, a).chars, serial(rows, b).chars)).toList();
        List<LineSeries> series = new ArrayList<>();
        String[] methods = { SERIAL, CPU, GPU };
        String[] names = { "SerialCPU", "ParallelCPU (melhor nº de threads)", "ParallelGPU (melhor work-group)" };
        for (int m = 0; m < methods.length; m++) {
            List<double[]> pts = new ArrayList<>();
            for (String d : ds) {
                Row r = methods[m].equals(SERIAL) ? serial(rows, d) : best(rows, d, methods[m]);
                if (r != null) pts.add(new double[] { r.chars, r.mean, r.ciLow, r.ciHigh });
            }
            if (!pts.isEmpty()) series.add(new LineSeries(names[m], SERIES[m], pts, false));
        }
        return new LineChart("01_tempo_vs_tamanho.png",
            "Tempo de contagem × tamanho do texto",
            "Média de cada configuração (palavra \"" + word + "\"), barras = IC 95%. Escalas logarítmicas.",
            "Tamanho do texto (caracteres)", "Tempo (ms)", series, true, true, null);
    }

    static Chart speedupBars(List<Row> rows, List<String> datasets, String word) {
        Map<String, double[]> vals = new LinkedHashMap<>();
        boolean hasGpu = rows.stream().anyMatch(r -> r.method.equals(GPU));
        List<String> names = new ArrayList<>(List.of("ParallelCPU (melhor)"));
        if (hasGpu) names.add("ParallelGPU (melhor)");
        for (String d : datasets) {
            Row c = best(rows, d, CPU), g = best(rows, d, GPU);
            vals.put(d, hasGpu ? new double[] { c.speedup, g == null ? 0 : g.speedup }
                               : new double[] { c.speedup });
        }
        return new BarChart("02_speedup_por_texto.png", "Speedup em relação ao SerialCPU",
            "Speedup = tempo médio serial ÷ tempo médio paralelo. Acima de 1× = mais rápido que o serial.",
            "Speedup (×)", names, new Color[] { SERIES[1], SERIES[2] }, vals, 1.0, "×");
    }

    static Chart speedupVsThreads(List<Row> rows, List<String> datasets, String word) {
        List<LineSeries> series = new ArrayList<>();
        int i = 0;
        int maxT = 1;
        for (String d : datasets) {
            List<double[]> pts = new ArrayList<>();
            for (Row r : rows) {
                if (r.dataset.equals(d) && r.method.equals(CPU)) {
                    pts.add(new double[] { r.config, r.speedup, Double.NaN, Double.NaN });
                    maxT = Math.max(maxT, r.config);
                }
            }
            series.add(new LineSeries(d, SERIES[i++ % SERIES.length], pts, false));
        }
        List<double[]> ideal = new ArrayList<>();
        for (int t = 1; t <= maxT; t *= 2) ideal.add(new double[] { t, t, Double.NaN, Double.NaN });
        series.add(new LineSeries("Ideal (linear)", TEXT2, ideal, true));
        return new LineChart("03_speedup_vs_threads.png", "ParallelCPU: speedup × número de threads",
            "Palavra \"" + word + "\". A linha tracejada é o speedup ideal (N threads = N× mais rápido).",
            "Threads no pool", "Speedup (×)", series, true, false, null);
    }

    static Chart gpuStages(List<Row> rows, List<String> datasets, String word) {
        Map<String, double[]> vals = new LinkedHashMap<>();
        for (String d : datasets) {
            Row g = best(rows, d, GPU);
            vals.put(d, new double[] { g.inMs, g.kernelMs, g.outMs });
        }
        return new StackedBarChart("04_gpu_etapas.png", "ParallelGPU: para onde vai o tempo",
            "Fração do tempo médio em cada etapa (melhor work-group, palavra \"" + word + "\").",
            List.of("Cópia CPU → GPU", "Execução do kernel", "Cópia GPU → CPU + soma"),
            new Color[] { SERIES[0], SERIES[1], SERIES[2] }, vals);
    }

    static Chart gpuLocalSize(List<Row> rows, List<String> datasets, String word) {
        List<LineSeries> series = new ArrayList<>();
        int i = 0;
        for (String d : datasets) {
            Row b = best(rows, d, GPU);
            List<double[]> pts = new ArrayList<>();
            for (Row r : rows) {
                if (r.dataset.equals(d) && r.method.equals(GPU)) {
                    pts.add(new double[] { r.config, r.mean / b.mean, Double.NaN, Double.NaN });
                }
            }
            series.add(new LineSeries(d, SERIES[i++ % SERIES.length], pts, false));
        }
        return new LineChart("05_gpu_work_group.png", "ParallelGPU: efeito do tamanho do work-group",
            "Tempo relativo ao melhor work-group de cada texto (1,0 = melhor). Palavra \"" + word + "\".",
            "Tamanho do work-group (local size)", "Tempo relativo", series, true, false, 1.0);
    }

    static Chart samplesStrip(List<Row> rows, List<Raw> raws, List<String> datasets, String word) {
        String biggest = datasets.stream()
            .max((a, b) -> Long.compare(serial(rows, a).chars, serial(rows, b).chars)).orElseThrow();
        Map<String, double[]> groups = new LinkedHashMap<>();
        List<Color> colors = new ArrayList<>();
        int[] cfgs = new int[3];
        String[] methods = { SERIAL, CPU, GPU };
        for (int m = 0; m < 3; m++) {
            Row b = methods[m].equals(SERIAL) ? serial(rows, biggest) : best(rows, biggest, methods[m]);
            if (b == null) continue;
            cfgs[m] = b.config;
            final int mm = m;
            double[] v = raws.stream().filter(r -> r.dataset.equals(biggest) && r.word.equals(word)
                    && r.method.equals(methods[mm]) && r.config == b.config)
                .mapToDouble(Raw::ms).toArray();
            groups.put(methods[m] + "\n" + Benchmark.configLabel(methods[m], b.config), v);
            colors.add(SERIES[m]);
        }
        return new StripChart("06_amostras_maior_texto.png",
            "Variação entre as amostras – " + biggest,
            "Cada ponto é uma execução medida; o traço é a média. Mostra a estabilidade das medições.",
            "Tempo (ms)", groups, colors.toArray(new Color[0]));
    }

    record LineSeries(String name, Color color, List<double[]> pts, boolean dashed) { }

    abstract static class Base implements Chart {
        final String file, title, subtitle;

        double px, py, pw, ph;

        Base(String file, String title, String subtitle) {
            this.file = file; this.title = title; this.subtitle = subtitle;
        }
        public String fileName() { return file; }
        public String title() { return title; }

        Font font(int style, float size) { return new Font(Font.SANS_SERIF, style, 1).deriveFont(size); }

        void frame(Graphics2D g, int w, int h, int legendRows) {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g.setColor(SURFACE);
            g.fillRect(0, 0, w, h);
            g.setColor(TEXT);
            g.setFont(font(Font.BOLD, 18f));
            g.drawString(title, 28, 36);
            g.setColor(TEXT2);
            g.setFont(font(Font.PLAIN, 12.5f));
            g.drawString(subtitle, 28, 57);
            double top = 78 + legendRows * 22 + 10;
            px = 78; py = top; pw = w - px - 32; ph = h - top - 62;
        }

        void legend(Graphics2D g, List<String> names, List<Color> colors, List<Boolean> dashed, double w) {
            g.setFont(font(Font.PLAIN, 12.5f));
            FontMetrics fm = g.getFontMetrics();
            double x = 28, y = 84;
            for (int i = 0; i < names.size(); i++) {
                double itemW = 26 + fm.stringWidth(names.get(i)) + 22;
                if (x + itemW > w - 20) { x = 28; y += 22; }
                g.setColor(colors.get(i));
                if (dashed != null && dashed.get(i)) {
                    g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[] { 5, 4 }, 0));
                    g.draw(new Line2D.Double(x, y - 4, x + 18, y - 4));
                } else {
                    g.fill(new RoundRectangle2D.Double(x, y - 10, 14, 12, 4, 4));
                }
                g.setColor(TEXT);
                g.drawString(names.get(i), (float) (x + 22), (float) y);
                x += itemW;
            }
        }

        int legendRowsNeeded(Graphics2D g, List<String> names, double w) {
            g.setFont(font(Font.PLAIN, 12.5f));
            FontMetrics fm = g.getFontMetrics();
            double x = 28; int rows = 1;
            for (String n : names) {
                double itemW = 26 + fm.stringWidth(n) + 22;
                if (x + itemW > w - 20) { x = 28; rows++; }
                x += itemW;
            }
            return rows;
        }

        void yAxis(Graphics2D g, Axis ay, String label) {
            g.setFont(font(Font.PLAIN, 11.5f));
            FontMetrics fm = g.getFontMetrics();
            for (double t : ay.ticks) {
                double y = ay.map(t);
                g.setColor(GRID);
                g.setStroke(new BasicStroke(1f));
                g.draw(new Line2D.Double(px, y, px + pw, y));
                g.setColor(TEXT2);
                String s = ay.label(t);
                g.drawString(s, (float) (px - 8 - fm.stringWidth(s)), (float) (y + 4));
            }
            g.setFont(font(Font.PLAIN, 12.5f));
            Graphics2D r = (Graphics2D) g.create();
            r.translate(20, py + ph / 2);
            r.rotate(-Math.PI / 2);
            r.setColor(TEXT2);
            r.drawString(label, -r.getFontMetrics().stringWidth(label) / 2f, 0);
            r.dispose();
        }

        void baseline(Graphics2D g) {
            g.setColor(AXIS);
            g.setStroke(new BasicStroke(1f));
            g.draw(new Line2D.Double(px, py + ph, px + pw, py + ph));
        }

        void xLabel(Graphics2D g, String label, int h) {
            g.setFont(font(Font.PLAIN, 12.5f));
            g.setColor(TEXT2);
            g.drawString(label, (float) (px + pw / 2 - g.getFontMetrics().stringWidth(label) / 2.0), h - 16);
        }
    }

    static final class Axis {
        final double min, max; final boolean log; final double a, b; final List<Double> ticks = new ArrayList<>();
        final String suffix;

        Axis(double lo, double hi, boolean log, double pixLo, double pixHi, boolean zero, String suffix) {
            this.log = log; this.suffix = suffix;
            if (log) {
                double l = Math.pow(10, Math.floor(Math.log10(lo)));
                double h = Math.pow(10, Math.ceil(Math.log10(hi)));
                min = l; max = h;
                for (double p = l; p <= h * 1.0001; p *= 10) {
                    for (double m : new double[] { 1, 2, 5 }) {
                        double v = p * m;
                        if (v >= lo / 1.5 && v <= hi * 1.5 && v <= h) ticks.add(v);
                    }
                }
            } else {
                double l = zero ? Math.min(0, lo) : lo, h = hi;
                if (h == l) h = l + 1;
                double step = niceStep((h - l) / 5);
                min = Math.floor(l / step) * step;
                max = Math.ceil(h * 1.02 / step) * step;
                for (double v = min; v <= max + step / 2; v += step) ticks.add(v);
            }

            double fmin = log ? lo / 1.6 : min;
            double fmax = log ? hi * 1.35 : max;
            if (log) ticks.removeIf(t -> t < fmin || t > fmax);
            double t0 = log ? Math.log10(fmin) : fmin, t1 = log ? Math.log10(fmax) : fmax;
            a = (pixHi - pixLo) / (t1 - t0);
            b = pixLo - a * t0;
        }

        static double niceStep(double raw) {
            double p = Math.pow(10, Math.floor(Math.log10(raw)));
            double f = raw / p;
            return (f < 1.5 ? 1 : f < 3 ? 2 : f < 7 ? 5 : 10) * p;
        }

        double map(double v) { return a * (log ? Math.log10(v) : v) + b; }

        String label(double v) { return compact(v) + suffix; }

        static String compact(double v) {
            String s;
            if (Math.abs(v) >= 1e6) s = sig(v / 1e6) + " M";
            else if (Math.abs(v) >= 1e4) s = sig(v / 1e3) + " K";
            else if (Math.abs(v) >= 100) s = String.format(Locale.ROOT, "%.0f", v);
            else s = trim(v);
            return s;
        }

        static String sig(double v) {
            return v >= 100 ? String.format(Locale.ROOT, "%.0f", v) : v >= 10 ? trim(Math.round(v * 10) / 10.0) : trim(v);
        }

        static String trim(double v) {
            String s = String.format(Locale.ROOT, "%.2f", v);
            s = s.replaceAll("0+$", "").replaceAll("\\.$", "");
            return s.replace('.', ',');
        }
    }

    static final class LineChart extends Base {
        final String xl, yl; final List<LineSeries> series; final boolean xLog, yLog; final Double refY;

        LineChart(String file, String title, String sub, String xl, String yl, List<LineSeries> series,
                  boolean xLog, boolean yLog, Double refY) {
            super(file, title, sub);
            this.xl = xl; this.yl = yl; this.series = series; this.xLog = xLog; this.yLog = yLog; this.refY = refY;
        }

        public void draw(Graphics2D g, int w, int h) {
            List<String> names = series.stream().map(LineSeries::name).toList();
            frame(g, w, h, legendRowsNeeded(g, names, w));
            legend(g, names, series.stream().map(LineSeries::color).toList(),
                series.stream().map(LineSeries::dashed).toList(), w);

            double xmin = Double.MAX_VALUE, xmax = -Double.MAX_VALUE, ymin = Double.MAX_VALUE, ymax = -Double.MAX_VALUE;
            for (LineSeries s : series) for (double[] p : s.pts) {
                xmin = Math.min(xmin, p[0]); xmax = Math.max(xmax, p[0]);
                if (s.dashed) continue;
                ymin = Math.min(ymin, yLog ? p[1] : finite(p[2], p[1]));
                ymax = Math.max(ymax, yLog ? p[1] : finite(p[3], p[1]));
            }
            if (!yLog) ymax *= 1.15;
            if (refY != null) { ymin = Math.min(ymin, refY) * 0.9; ymax = Math.max(ymax, refY); }
            Axis ay = new Axis(ymin, ymax, yLog, py + ph, py, !yLog && refY == null, yl.contains("×") ? "×" : "");

            double xa0 = xLog ? Math.log10(xmin) : xmin, xa1 = xLog ? Math.log10(xmax) : xmax;
            double pad = (xa1 - xa0) * 0.05 + 1e-9;
            DoubleUnaryOperator mx = v -> px + ((xLog ? Math.log10(v) : v) - (xa0 - pad)) / ((xa1 + pad) - (xa0 - pad)) * pw;

            yAxis(g, ay, yl);
            baseline(g);
            if (refY != null) {
                g.setColor(AXIS);
                g.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1f, new float[] { 4, 4 }, 0));
                g.draw(new Line2D.Double(px, ay.map(refY), px + pw, ay.map(refY)));
            }

            java.util.TreeSet<Double> xs = new java.util.TreeSet<>();
            for (LineSeries s : series) if (!s.dashed || series.size() == 1) for (double[] p : s.pts) xs.add(p[0]);
            g.setFont(font(Font.PLAIN, 11.5f));
            FontMetrics fm = g.getFontMetrics();
            double lastRight = -1e9;
            for (double x : xs) {
                String s = Axis.compact(x);
                double cx = mx.applyAsDouble(x);
                g.setColor(AXIS);
                g.draw(new Line2D.Double(cx, py + ph, cx, py + ph + 4));
                double left = cx - fm.stringWidth(s) / 2.0;
                if (left > lastRight + 6) {
                    g.setColor(TEXT2);
                    g.drawString(s, (float) left, (float) (py + ph + 18));
                    lastRight = left + fm.stringWidth(s);
                }
            }
            xLabel(g, xl, h);

            Shape oldClip = g.getClip();
            g.clip(new java.awt.geom.Rectangle2D.Double(px - 8, py - 8, pw + 16, ph + 8));
            for (LineSeries s : series) {
                g.setColor(s.color);
                g.setStroke(new BasicStroke(1.2f));
                for (double[] p : s.pts) {
                    if (Double.isNaN(p[2])) continue;
                    double cx = mx.applyAsDouble(p[0]);
                    double lo = yLog ? Math.max(p[2], p[1] / 3) : p[2];
                    g.draw(new Line2D.Double(cx, ay.map(lo), cx, ay.map(p[3])));
                    g.draw(new Line2D.Double(cx - 4, ay.map(lo), cx + 4, ay.map(lo)));
                    g.draw(new Line2D.Double(cx - 4, ay.map(p[3]), cx + 4, ay.map(p[3])));
                }
                Path2D path = new Path2D.Double();
                boolean first = true;
                for (double[] p : s.pts) {
                    double cx = mx.applyAsDouble(p[0]), cy = ay.map(p[1]);
                    if (first) path.moveTo(cx, cy); else path.lineTo(cx, cy);
                    first = false;
                }
                g.setStroke(s.dashed
                    ? new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[] { 6, 5 }, 0)
                    : new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(path);
                if (!s.dashed) {
                    for (double[] p : s.pts) {
                        Shape dot = new Ellipse2D.Double(mx.applyAsDouble(p[0]) - 5, ay.map(p[1]) - 5, 10, 10);
                        g.setColor(SURFACE); g.setStroke(new BasicStroke(2f)); g.draw(dot);
                        g.setColor(s.color); g.fill(dot);
                    }
                }
            }
            g.setClip(oldClip);
        }

        private static double finite(double v, double fallback) { return Double.isNaN(v) ? fallback : v; }
    }

    static final class BarChart extends Base {
        final String yl; final List<String> names; final Color[] colors; final Map<String, double[]> vals;
        final Double ref; final String suffix;

        BarChart(String file, String title, String sub, String yl, List<String> names, Color[] colors,
                 Map<String, double[]> vals, Double ref, String suffix) {
            super(file, title, sub);
            this.yl = yl; this.names = names; this.colors = colors; this.vals = vals; this.ref = ref; this.suffix = suffix;
        }

        public void draw(Graphics2D g, int w, int h) {
            frame(g, w, h, legendRowsNeeded(g, names, w));
            legend(g, names, List.of(colors).subList(0, names.size()), null, w);
            double max = ref == null ? 0 : ref;
            for (double[] v : vals.values()) for (double x : v) max = Math.max(max, x);
            Axis ay = new Axis(0, max * 1.08, false, py + ph, py, true, suffix);
            yAxis(g, ay, yl);

            int nCat = vals.size(), nSer = names.size();
            double slot = pw / nCat, gap = 2, barW = Math.min(46, (slot * 0.7 - gap * (nSer - 1)) / nSer);
            double groupW = barW * nSer + gap * (nSer - 1);
            int c = 0;
            g.setFont(font(Font.PLAIN, 11.5f));
            for (Map.Entry<String, double[]> e : vals.entrySet()) {
                double gx = px + slot * c + (slot - groupW) / 2;
                for (int s = 0; s < nSer; s++) {
                    double v = e.getValue()[s];
                    double x = gx + s * (barW + gap), y0 = ay.map(0), y1 = ay.map(v);
                    g.setColor(colors[s]);
                    g.fill(topRounded(x, y1, barW, y0 - y1, 4));
                    g.setColor(TEXT);
                    String lab = String.format(Locale.ROOT, "%.2f", v).replace('.', ',') + suffix;
                    g.drawString(lab, (float) (x + barW / 2 - g.getFontMetrics().stringWidth(lab) / 2.0), (float) (y1 - 5));
                }
                g.setColor(TEXT2);
                String cat = e.getKey();
                g.drawString(cat, (float) (px + slot * c + slot / 2 - g.getFontMetrics().stringWidth(cat) / 2.0),
                    (float) (py + ph + 18));
                c++;
            }
            baseline(g);
            if (ref != null) {
                g.setColor(TEXT2);
                g.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1f, new float[] { 4, 4 }, 0));
                double y = ay.map(ref);
                g.draw(new Line2D.Double(px, y, px + pw, y));
                g.setFont(font(Font.PLAIN, 11f));
                g.drawString("serial = 1×", (float) (px + pw - 62), (float) (y - 5));
            }
            xLabel(g, "Texto de entrada", h);
        }
    }

    static final class StackedBarChart extends Base {
        final List<String> names; final Color[] colors; final Map<String, double[]> vals;

        StackedBarChart(String file, String title, String sub, List<String> names, Color[] colors, Map<String, double[]> vals) {
            super(file, title, sub);
            this.names = names; this.colors = colors; this.vals = vals;
        }

        public void draw(Graphics2D g, int w, int h) {
            frame(g, w, h, legendRowsNeeded(g, names, w));
            legend(g, names, List.of(colors), null, w);
            g.setFont(font(Font.PLAIN, 12f));
            FontMetrics fm = g.getFontMetrics();
            double labelW = 0;
            for (String k : vals.keySet()) labelW = Math.max(labelW, fm.stringWidth(k));
            double x0 = 28 + labelW + 14, x1 = w - 40, rowH = Math.min(72, ph / vals.size());
            double barH = rowH * 0.62;

            g.setFont(font(Font.PLAIN, 11.5f));
            for (int p = 0; p <= 100; p += 25) {
                double x = x0 + (x1 - x0) * p / 100.0;
                g.setColor(GRID);
                g.draw(new Line2D.Double(x, py, x, py + rowH * vals.size()));
                g.setColor(TEXT2);
                String s = p + "%";
                g.drawString(s, (float) (x - g.getFontMetrics().stringWidth(s) / 2.0), (float) (py + rowH * vals.size() + 18));
            }
            int r = 0;
            for (Map.Entry<String, double[]> e : vals.entrySet()) {
                double total = 0;
                for (double v : e.getValue()) total += v;
                double y = py + r * rowH + (rowH - barH) / 2, x = x0;
                g.setColor(TEXT);
                g.setFont(font(Font.PLAIN, 12f));
                g.drawString(e.getKey(), 28f, (float) (y + barH / 2 + 4));
                for (int s = 0; s < e.getValue().length; s++) {
                    double wSeg = (x1 - x0) * e.getValue()[s] / total;
                    g.setColor(colors[s]);
                    g.fill(new RoundRectangle2D.Double(x, y, Math.max(0, wSeg - 2), barH, 4, 4));
                    double pct = 100 * e.getValue()[s] / total;
                    String lab = String.format(Locale.ROOT, "%.0f%%", pct);
                    g.setFont(font(Font.BOLD, 11.5f));
                    if (g.getFontMetrics().stringWidth(lab) + 8 < wSeg) {
                        g.setColor(Color.WHITE);
                        g.drawString(lab, (float) (x + wSeg / 2 - g.getFontMetrics().stringWidth(lab) / 2.0),
                            (float) (y + barH / 2 + 4));
                    }
                    x += wSeg;
                }
                r++;
            }
            xLabel(g, "Fração do tempo total da contagem na GPU", h);
        }
    }

    static final class StripChart extends Base {
        final String yl; final Map<String, double[]> groups; final Color[] colors;

        StripChart(String file, String title, String sub, String yl, Map<String, double[]> groups, Color[] colors) {
            super(file, title, sub);
            this.yl = yl; this.groups = groups; this.colors = colors;
        }

        public void draw(Graphics2D g, int w, int h) {
            frame(g, w, h, 0);
            double max = 0;
            for (double[] v : groups.values()) for (double x : v) max = Math.max(max, x);
            Axis ay = new Axis(0, max * 1.05, false, py + ph, py, true, "");
            yAxis(g, ay, yl);
            baseline(g);
            int n = groups.size(), c = 0;
            double slot = pw / n;
            for (Map.Entry<String, double[]> e : groups.entrySet()) {
                double cx = px + slot * c + slot / 2;
                double[] v = e.getValue();
                double mean = 0;
                for (int i = 0; i < v.length; i++) {
                    mean += v[i];
                    double jitter = ((i * 37) % 11 - 5) * 4.0;
                    Shape dot = new Ellipse2D.Double(cx + jitter - 5, ay.map(v[i]) - 5, 10, 10);
                    g.setColor(colors[c]); g.fill(dot);
                    g.setColor(SURFACE); g.setStroke(new BasicStroke(1.5f)); g.draw(dot);
                }
                mean /= v.length;
                g.setColor(TEXT);
                g.setStroke(new BasicStroke(2.2f));
                g.draw(new Line2D.Double(cx - 34, ay.map(mean), cx + 34, ay.map(mean)));
                g.setFont(font(Font.PLAIN, 11.5f));
                String m = "média " + String.format(Locale.ROOT, "%.2f ms", mean).replace('.', ',');
                g.drawString(m, (float) (cx + 40), (float) (ay.map(mean) + 4));
                String[] lab = e.getKey().split("\n");
                g.setFont(font(Font.BOLD, 12f));
                g.drawString(lab[0], (float) (cx - g.getFontMetrics().stringWidth(lab[0]) / 2.0), (float) (py + ph + 18));
                g.setFont(font(Font.PLAIN, 11.5f));
                g.setColor(TEXT2);
                g.drawString(lab[1], (float) (cx - g.getFontMetrics().stringWidth(lab[1]) / 2.0), (float) (py + ph + 33));
                c++;
            }
        }
    }

    static Shape topRounded(double x, double y, double w, double h, double r) {
        Path2D p = new Path2D.Double();
        r = Math.min(r, Math.min(w / 2, h));
        p.moveTo(x, y + h);
        p.lineTo(x, y + r);
        p.quadTo(x, y, x + r, y);
        p.lineTo(x + w - r, y);
        p.quadTo(x + w, y, x + w, y + r);
        p.lineTo(x + w, y + h);
        p.closePath();
        return p;
    }
}
