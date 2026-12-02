package br.unifor.cpc;

import static br.unifor.cpc.TextUtils.isWordChar;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public final class ParallelCPU implements AutoCloseable {
    private final int threads;
    private final ExecutorService pool;

    public ParallelCPU(int threads) {
        if (threads < 1) throw new IllegalArgumentException("threads deve ser >= 1");
        this.threads = threads;
        this.pool = Executors.newFixedThreadPool(threads, r -> {
            Thread t = new Thread(r, "contador");
            t.setDaemon(true);
            return t;
        });
    }

    public int threads() {
        return threads;
    }

    public int count(char[] text, char[] word) throws InterruptedException {
        int[] bounds = splitPoints(text, threads);

        List<Future<Integer>> parts = new ArrayList<>(threads);
        for (int t = 0; t < threads; t++) {
            final int from = bounds[t];
            final int to = bounds[t + 1];
            parts.add(pool.submit(() -> SerialCPU.countRange(text, from, to, word)));
        }

        int total = 0;
        try {
            for (Future<Integer> f : parts) total += f.get();
        } catch (ExecutionException e) {
            throw new IllegalStateException("Falha em uma das threads", e.getCause());
        }
        return total;
    }

    static int[] splitPoints(char[] text, int parts) {
        int n = text.length;
        int[] b = new int[parts + 1];
        b[0] = 0;
        b[parts] = n;
        for (int i = 1; i < parts; i++) {
            int cut = (int) ((long) n * i / parts);
            cut = Math.max(cut, b[i - 1]);
            while (cut > 0 && cut < n && isWordChar(text[cut]) && isWordChar(text[cut - 1])) {
                cut++;
            }
            b[i] = cut;
        }
        return b;
    }

    @Override
    public void close() {
        pool.shutdownNow();
    }
}
