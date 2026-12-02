package br.unifor.cpc;

import static br.unifor.cpc.TextUtils.isWordChar;

public final class SerialCPU {
    private SerialCPU() { }

    public static int count(char[] text, char[] word) {
        return countRange(text, 0, text.length, word);
    }

    public static int countRange(char[] text, int from, int to, char[] word) {
        int count = 0;
        int i = from;
        final int wLen = word.length;

        while (i < to) {
            while (i < to && !isWordChar(text[i])) i++;
            if (i >= to) break;

            int start = i;
            while (i < text.length && isWordChar(text[i])) i++;

            if (i - start == wLen && sameChars(text, start, word)) {
                count++;
            }
        }
        return count;
    }

    private static boolean sameChars(char[] text, int start, char[] word) {
        for (int k = 0; k < word.length; k++) {
            if (text[start + k] != word[k]) return false;
        }
        return true;
    }
}
