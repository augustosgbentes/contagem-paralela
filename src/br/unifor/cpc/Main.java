package br.unifor.cpc;

import java.nio.file.Path;
import java.util.Locale;

public final class Main {
    public static void main(String[] args) throws Exception {
        if (args.length == 1 && args[0].equals("--dispositivos")) {
            ParallelGPU.listDevices().forEach(System.out::println);
            return;
        }
        if (args.length < 2) {
            System.out.println("Uso: Main <arquivo.txt> <palavra> [threads]");
            System.out.println("Ex.: Main amostras/Dracula-165307.txt the 8");
            return;
        }
        Path file = Path.of(args[0]);
        char[] word = TextUtils.normalizeWord(args[1]);
        int threads = args.length >= 3 ? Integer.parseInt(args[2])
                                       : Runtime.getRuntime().availableProcessors();

        char[] text = TextUtils.loadText(file);
        System.out.printf("Arquivo: %s (%s caracteres) | palavra: \"%s\" | threads: %d%n%n",
            file.getFileName(), TextUtils.humanSize(text.length), new String(word), threads);

        long t0 = System.nanoTime();
        int serial = SerialCPU.count(text, word);
        double serialMs = (System.nanoTime() - t0) / 1e6;
        print("SerialCPU", serial, serialMs);

        try (ParallelCPU cpu = new ParallelCPU(threads)) {
            t0 = System.nanoTime();
            int par = cpu.count(text, word);
            double parMs = (System.nanoTime() - t0) / 1e6;
            print("ParallelCPU", par, parMs);
        }

        try (ParallelGPU gpu = new ParallelGPU()) {
            ParallelGPU.Result r = gpu.count(text, word);
            print("ParallelGPU", r.count(), r.totalMs());
            System.out.printf(Locale.ROOT,
                "%n  dispositivo OpenCL: %s%s%n  setup OpenCL (contexto + compilação do kernel, 1x): %.1f ms%n"
                + "  GPU por etapa: cópia p/ GPU %.2f ms | kernel %.2f ms | cópia de volta + soma %.2f ms%n",
                gpu.deviceName(), gpu.isRealGpu() ? "" : "  [ATENÇÃO: não é GPU]",
                gpu.setupMillis(), r.transferInMs(), r.kernelMs(), r.transferOutMs());
        } catch (Throwable e) {
            System.out.println("ParallelGPU: não executado - " + e.getMessage());
        }

        System.out.println();
        System.out.println("Obs.: uma execução isolada sofre efeito de aquecimento da JVM (JIT).");
        System.out.println("      Para medições confiáveis use o Benchmark (várias amostras).");
    }

    private static void print(String name, int count, double ms) {
        System.out.printf("%s: %d ocorrências em %.2f ms%n", name, count, ms);
    }
}
