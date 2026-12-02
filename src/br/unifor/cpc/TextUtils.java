package br.unifor.cpc;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public final class TextUtils {
    private TextUtils() { }

    public static boolean isWordChar(char c) {
        return (c >= 'a' && c <= 'z')
            || (c >= 'A' && c <= 'Z')
            || (c >= '0' && c <= '9')
            || (c >= 0x00C0 && c <= 0x024F && c != 0x00D7 && c != 0x00F7);
    }

    public static char[] loadText(Path file) throws IOException {
        String text = Files.readString(file, StandardCharsets.UTF_8);
        return text.toLowerCase(Locale.ROOT).toCharArray();
    }

    public static char[] replicate(char[] text, int times) {
        char[] out = new char[Math.multiplyExact(text.length, times)];
        for (int i = 0; i < times; i++) {
            System.arraycopy(text, 0, out, i * text.length, text.length);
        }
        return out;
    }

    public static char[] concat(char[]... parts) {
        int total = 0;
        for (char[] p : parts) total += p.length + 1;
        char[] out = new char[total];
        int pos = 0;
        for (char[] p : parts) {
            System.arraycopy(p, 0, out, pos, p.length);
            pos += p.length;
            out[pos++] = '\n';
        }
        return out;
    }

    public static char[] normalizeWord(String word) {
        if (word == null || word.isBlank()) {
            throw new IllegalArgumentException("Informe uma palavra para buscar.");
        }
        char[] w = word.trim().toLowerCase(Locale.ROOT).toCharArray();
        for (char c : w) {
            if (!isWordChar(c)) {
                throw new IllegalArgumentException(
                    "A busca é por UMA palavra (letras/números). Caractere inválido: '" + c + "'");
            }
        }
        return w;
    }

    public static String humanSize(long chars) {
        if (chars >= 1_000_000) return String.format(Locale.ROOT, "%.1f M", chars / 1e6);
        if (chars >= 1_000) return String.format(Locale.ROOT, "%.0f K", chars / 1e3);
        return chars + "";
    }
}
