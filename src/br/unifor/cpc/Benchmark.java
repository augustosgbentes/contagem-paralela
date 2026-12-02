package br.unifor.cpc;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class Benchmark {
    record Dataset(String name, char[] text) { }

    record Sample(String dataset, int chars, String word, String method, int config,
                  int run, int count, double ms, double inMs, double kernelMs, double outMs) { }

    public static void main(String[] args) throws Exception {
        Map<String, String> opt = parseArgs(args);
        int runs = Math.max(3, Integer.parseInt(opt.getOrDefault("runs", "10")));
        int warmup = Integer.parseInt(opt.getOrDefault("warmup", "3"));
        Path dir = Path.of(opt.getOrDefault("dir", "amostras"));
        Path out = Path.of(opt.getOrDefault("out", "resultados"));
        List<String> words = List.of(opt.getOrDefault("words", "the,que").split(","));
        int cores = Runtime.getRuntime().availableProcessors();

        TreeSet<Integer> threadSet = new TreeSet<>(ints(opt.getOrDefault("threads", "1,2,4,8,16")));
        threadSet.add(cores);
        List<Integer> threadList = new ArrayList<>(threadSet);
        List<Integer> scales = ints(opt.getOrDefault("scales", "4,16"));
        boolean useGpu = !opt.containsKey("no-gpu");

        Files.createDirectories(out);
        List<Dataset> datasets = loadDatasets(dir, scales);

        ParallelGPU gpu = null;
        List<Integer> localList = new ArrayList<>();
        if (useGpu) {
            try {
                gpu = new ParallelGPU();
                TreeSet<Integer> ls = new TreeSet<>();
                for (int l : ints(opt.getOrDefault("local", "32,64,128,256"))) {
                    ls.add(Integer.highestOneBit(Math.min(l, gpu.maxLocalSize())));
                }
                localList.addAll(ls);
            } catch (Throwable e) {
                System.out.println("!! GPU indisponível, seguindo só com CPU: " + e.getMessage());
            }
        }

        String env = environment(cores, gpu);
        System.out.println(env);
        Files.writeString(out.resolve("ambiente.txt"), env, StandardCharsets.UTF_8);

        List<Sample> samples = new ArrayList<>();
        Path rawCsv = out.resolve("resultados_brutos.csv");
        try (PrintWriter csv = new PrintWriter(Files.newBufferedWriter(rawCsv, StandardCharsets.UTF_8))) {
            csv.println("maquina,dataset,caracteres,palavra,metodo,config,amostra,ocorrencias,"
                + "tempo_ms,gpu_copia_ida_ms,gpu_kernel_ms,gpu_copia_volta_ms");
            String host = hostName();

            for (Dataset ds : datasets) {
                for (String w : words) {
                    char[] word = TextUtils.normalizeWord(w);
                    System.out.printf("%n== %s (%s chars) | palavra \"%s\"%n",
                        ds.name, TextUtils.humanSize(ds.text.length), w);

                    measure(samples, csv, host, ds, w, "SerialCPU", 1, runs, warmup, () -> {
                        long t = System.nanoTime();
                        int c = SerialCPU.count(ds.text, word);
                        return new double[] { c, (System.nanoTime() - t) / 1e6, 0, 0, 0 };
                    });

                    for (int th : threadList) {
                        try (ParallelCPU cpu = new ParallelCPU(th)) {
                            measure(samples, csv, host, ds, w, "ParallelCPU", th, runs, warmup, () -> {
                                long t = System.nanoTime();
                                int c = cpu.count(ds.text, word);
                                return new double[] { c, (System.nanoTime() - t) / 1e6, 0, 0, 0 };
                            });
                        }
                    }

                    if (gpu != null) {
                        final ParallelGPU g = gpu;
                        for (int local : localList) {
                            measure(samples, csv, host, ds, w, "ParallelGPU", local, runs, warmup, () -> {
                                ParallelGPU.Result r = g.count(ds.text, word, local);
                                return new double[] { r.count(), r.totalMs(), r.transferInMs(),
                                                      r.kernelMs(), r.transferOutMs() };
                            });
                        }
                    }
                }
            }
        } finally {
            if (gpu != null) gpu.close();
        }

        List<SummaryRow> summary = summarize(samples, cores);
        writeSummaryCsv(out.resolve("resumo.csv"), summary);
        writeSummaryMarkdown(out.resolve("resumo.md"), summary, cores);
        System.out.println("\nCSV: " + rawCsv + " e " + out.resolve("resumo.csv"));

        ChartGenerator.generateAll(out.resolve("resumo.csv"), out);
        System.out.println("Gráficos gerados em " + out.toAbsolutePath());
    }

    interface Task { double[] run() throws Exception; }

    private static void measure(List<Sample> samples, PrintWriter csv, String host, Dataset ds,
                                String word, String method, int config, int runs, int warmup,
                                Task task) throws Exception {
        for (int i = 0; i < warmup; i++) task.run();
        double[] times = new double[runs];
        int count = -1;
        for (int r = 1; r <= runs; r++) {
            double[] res = task.run();
            count = (int) res[0];
            times[r - 1] = res[1];
            Sample s = new Sample(ds.name, ds.text.length, word, method, config, r,
                (int) res[0], res[1], res[2], res[3], res[4]);
            samples.add(s);
            csv.printf(Locale.ROOT, "%s,%s,%d,%s,%s,%d,%d,%d,%.4f,%.4f,%.4f,%.4f%n",
                host, s.dataset, s.chars, s.word, s.method, s.config, s.run, s.count,
                s.ms, s.inMs, s.kernelMs, s.outMs);
        }
        csv.flush();
        Stats st = Stats.of(times);
        System.out.printf(Locale.ROOT, "  %-12s %-12s %8d ocorrências | média %9.3f ms  (dp %.3f, n=%d)%n",
            method, configLabel(method, config), count, st.mean(), st.stdDev(), st.n());
    }

    static String configLabel(String method, int config) {
        return switch (method) {
            case "SerialCPU" -> "1 thread";
            case "ParallelCPU" -> config + (config == 1 ? " thread" : " threads");
            default -> "local " + config;
        };
    }

    record SummaryRow(String dataset, int chars, String word, String method, int config,
                      int count, boolean countOk, Stats stats, double speedup, double efficiency,
                      double inMs, double kernelMs, double outMs) { }

    static List<SummaryRow> summarize(List<Sample> samples, int cores) {
        Map<String, List<Sample>> groups = samples.stream().collect(Collectors.groupingBy(
            s -> s.dataset + "|" + s.word + "|" + s.method + "|" + s.config,
            LinkedHashMap::new, Collectors.toList()));

        Map<String, Double> serialMean = new LinkedHashMap<>();
        Map<String, Integer> serialCount = new LinkedHashMap<>();
        for (List<Sample> g : groups.values()) {
            Sample f = g.get(0);
            if (f.method.equals("SerialCPU")) {
                serialMean.put(f.dataset + "|" + f.word,
                    Stats.of(g.stream().mapToDouble(Sample::ms).toArray()).mean());
                serialCount.put(f.dataset + "|" + f.word, f.count);
            }
        }

        List<SummaryRow> rows = new ArrayList<>();
        for (List<Sample> g : groups.values()) {
            Sample f = g.get(0);
            Stats st = Stats.of(g.stream().mapToDouble(Sample::ms).toArray());
            String key = f.dataset + "|" + f.word;
            double sp = serialMean.getOrDefault(key, Double.NaN) / st.mean();
            double eff = f.method.equals("ParallelCPU") ? sp / f.config : Double.NaN;
            boolean ok = g.stream().allMatch(s -> s.count == serialCount.getOrDefault(key, s.count));
            rows.add(new SummaryRow(f.dataset, f.chars, f.word, f.method, f.config, f.count, ok, st,
                sp, eff,
                g.stream().mapToDouble(Sample::inMs).average().orElse(0),
                g.stream().mapToDouble(Sample::kernelMs).average().orElse(0),
                g.stream().mapToDouble(Sample::outMs).average().orElse(0)));
        }
        return rows;
    }

    static void writeSummaryCsv(Path file, List<SummaryRow> rows) throws IOException {
        try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(file, StandardCharsets.UTF_8))) {
            pw.println("dataset,caracteres,palavra,metodo,config,amostras,ocorrencias,contagem_confere,"
                + "media_ms,desvio_ms,cv_pct,min_ms,mediana_ms,max_ms,ic95_inf_ms,ic95_sup_ms,"
                + "speedup,eficiencia,gpu_copia_ida_ms,gpu_kernel_ms,gpu_copia_volta_ms");
            for (SummaryRow r : rows) {
                Stats s = r.stats;
                pw.printf(Locale.ROOT, "%s,%d,%s,%s,%d,%d,%d,%s,%.4f,%.4f,%.2f,%.4f,%.4f,%.4f,%.4f,%.4f,"
                        + "%.4f,%s,%.4f,%.4f,%.4f%n",
                    r.dataset, r.chars, r.word, r.method, r.config, s.n(), r.count,
                    r.countOk ? "sim" : "NAO", s.mean(), s.stdDev(), s.cvPercent(), s.min(), s.median(),
                    s.max(), s.ci95Low(), s.ci95High(), r.speedup,
                    Double.isNaN(r.efficiency) ? "" : String.format(Locale.ROOT, "%.4f", r.efficiency),
                    r.inMs, r.kernelMs, r.outMs);
            }
        }
    }

    static void writeSummaryMarkdown(Path file, List<SummaryRow> rows, int cores) throws IOException {
        StringBuilder sb = new StringBuilder();
        String firstWord = rows.get(0).word;
        sb.append("## Tempo médio por método (palavra \"").append(firstWord).append("\")\n\n");
        sb.append("| Texto | Caracteres | Ocorrências | SerialCPU (ms) | ParallelCPU ")
          .append(cores).append(" threads (ms) | Melhor ParallelCPU (ms) | ParallelGPU (ms) | Speedup CPU | Speedup GPU |\n");
        sb.append("|---|---:|---:|---:|---:|---:|---:|---:|---:|\n");
        for (String ds : rows.stream().map(SummaryRow::dataset).distinct().toList()) {
            List<SummaryRow> r = rows.stream()
                .filter(x -> x.dataset.equals(ds) && x.word.equals(firstWord)).toList();
            SummaryRow serial = pick(r, "SerialCPU", -1);
            SummaryRow cpuN = pick(r, "ParallelCPU", cores);
            SummaryRow bestCpu = best(r, "ParallelCPU");
            SummaryRow bestGpu = best(r, "ParallelGPU");
            sb.append(String.format(Locale.ROOT, "| %s | %s | %d | %s | %s | %s | %s | %s | %s |%n",
                ds, TextUtils.humanSize(serial.chars), serial.count,
                fmt(serial), fmt(cpuN), bestCpu == null ? "-" : fmt(bestCpu) + " (" + bestCpu.config + "t)",
                bestGpu == null ? "-" : fmt(bestGpu),
                bestCpu == null ? "-" : String.format(Locale.ROOT, "%.2f×", bestCpu.speedup),
                bestGpu == null ? "-" : String.format(Locale.ROOT, "%.2f×", bestGpu.speedup)));
        }

        sb.append("\n## Todas as configurações\n\n");
        sb.append("| Texto | Palavra | Método | Config. | Ocorrências | Média (ms) | Desvio (ms) | CV (%) | IC 95% (ms) | Speedup |\n");
        sb.append("|---|---|---|---|---:|---:|---:|---:|---|---:|\n");
        for (SummaryRow r : rows) {
            Stats s = r.stats;
            sb.append(String.format(Locale.ROOT, "| %s | %s | %s | %s | %d%s | %.3f | %.3f | %.1f | %.3f – %.3f | %.2f× |%n",
                r.dataset, r.word, r.method, configLabel(r.method, r.config), r.count,
                r.countOk ? "" : " ⚠", s.mean(), s.stdDev(), s.cvPercent(), s.ci95Low(), s.ci95High(),
                r.speedup));
        }
        Files.writeString(file, sb.toString(), StandardCharsets.UTF_8);
    }

    private static String fmt(SummaryRow r) {
        return r == null ? "-" : String.format(Locale.ROOT, "%.2f ± %.2f", r.stats.mean(), r.stats.stdDev());
    }

    private static SummaryRow pick(List<SummaryRow> rows, String method, int config) {
        return rows.stream().filter(r -> r.method.equals(method) && (config < 0 || r.config == config))
            .findFirst().orElse(null);
    }

    private static SummaryRow best(List<SummaryRow> rows, String method) {
        return rows.stream().filter(r -> r.method.equals(method))
            .min((a, b) -> Double.compare(a.stats.mean(), b.stats.mean())).orElse(null);
    }

    static List<Dataset> loadDatasets(Path dir, List<Integer> scales) throws IOException {
        List<Path> files;
        try (Stream<Path> s = Files.list(dir)) {
            files = s.filter(p -> p.toString().toLowerCase(Locale.ROOT).endsWith(".txt"))
                .sorted((a, b) -> Long.compare(a.toFile().length(), b.toFile().length())).toList();
        }
        if (files.isEmpty()) throw new IOException("Nenhum .txt em " + dir.toAbsolutePath());

        List<Dataset> list = new ArrayList<>();
        List<char[]> texts = new ArrayList<>();
        for (Path f : files) {
            char[] t = TextUtils.loadText(f);
            String name = f.getFileName().toString().replaceFirst("(-\\d+)?\\.txt$", "");
            list.add(new Dataset(name, t));
            texts.add(t);
        }
        if (files.size() > 1 || !scales.isEmpty()) {
            char[] all = TextUtils.concat(texts.toArray(new char[0][]));
            for (int k : scales) list.add(new Dataset("Todos×" + k, TextUtils.replicate(all, k)));
        }
        return list;
    }

    private static String environment(int cores, ParallelGPU gpu) {
        StringBuilder sb = new StringBuilder();
        sb.append("Data: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append('\n');
        sb.append("Máquina: ").append(hostName()).append('\n');
        sb.append("SO: ").append(System.getProperty("os.name")).append(' ')
          .append(System.getProperty("os.version")).append(" (").append(System.getProperty("os.arch")).append(")\n");
        sb.append("Java: ").append(System.getProperty("java.version")).append(" - ")
          .append(System.getProperty("java.vm.name")).append('\n');
        sb.append("Núcleos lógicos (availableProcessors): ").append(cores).append('\n');
        sb.append("Memória máx. JVM: ").append(Runtime.getRuntime().maxMemory() / (1024 * 1024)).append(" MB\n");
        if (gpu != null) {
            sb.append("Dispositivo OpenCL: ").append(gpu.deviceName())
              .append(gpu.isRealGpu() ? "" : "  [não é GPU: OpenCL rodando na CPU]").append('\n');
            sb.append(String.format(Locale.ROOT, "Setup OpenCL (uma vez): %.1f ms%n", gpu.setupMillis()));
            sb.append("Work-group máximo do kernel: ").append(gpu.maxLocalSize()).append('\n');
        } else {
            sb.append("Dispositivo OpenCL: (nenhum)\n");
        }
        return sb.toString();
    }

    private static String hostName() {
        try {
            return InetAddress.getLocalHost().getHostName().replace(',', '_');
        } catch (Exception e) {
            return "desconhecida";
        }
    }

    private static List<Integer> ints(String csv) {
        List<Integer> l = new ArrayList<>();
        for (String s : csv.split(",")) if (!s.isBlank()) l.add(Integer.parseInt(s.trim()));
        return l;
    }

    private static Map<String, String> parseArgs(String[] args) {
        Map<String, String> m = new LinkedHashMap<>();
        for (int i = 0; i < args.length; i++) {
            if (!args[i].startsWith("--")) continue;
            String k = args[i].substring(2);
            if (i + 1 < args.length && !args[i + 1].startsWith("--")) m.put(k, args[++i]);
            else m.put(k, "true");
        }
        return m;
    }
}
