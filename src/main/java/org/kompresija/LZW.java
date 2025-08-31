package org.kompresija;

import java.io.*;
import java.util.*;

public class LZW {

    // maksimalan broj kodova, bez ovoga u vecim fajlovima ako dozvolimo da recnik raste u beskonacnost ne bi optimalno radio pogram. Stavili smo da je 2^12 max,
    // usustini radi se o trade-off-u. Po interenetu sam procitao da se 2^12 uobicajno koristi i da je optimalno
    private static final int MAX_CODES = 1 << 12;

    public static void compress(final String inputFile, final String outputFile) throws IOException {
        Map<String, Integer> dict = new HashMap<>();
        for (int i = 0; i < 256; i++) {
            dict.put(String.valueOf((char) i), i);
        }

        // prvo ubacimo kodove u listu, pa pisemo header + kodove
        List<Integer> codes = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(inputFile)) {
            String current = "";
            int nextCode = 256;

            int byteValue;
            while ((byteValue = fis.read()) != -1) {
                char c = (char) byteValue;
                String next = current + c;

                if (dict.containsKey(next)) {
                    // najduzi poznati niz se produzava
                    current = next;
                } else {
                    // najduzi poznati prefiks
                    codes.add(dict.get(current));

                    // novi niz ako imamo mesta u recniku
                    if (nextCode < MAX_CODES) {
                        dict.put(next, nextCode++);
                    }

                    // krecemo ponovo od trenutnog bajta
                    current = String.valueOf(c);
                }
            }

            // preostali prefiksi
            if (!current.isEmpty()) {
                codes.add(dict.get(current));
            }
        }

        // header i kodovi
        try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(outputFile))) {
            dos.writeInt(codes.size());

            for (int code : codes) {
                dos.writeInt(code);
            }
        }
    }

    public static void decompress(final String inputFile, final String outputFile) throws IOException {
        Map<Integer, String> dict = new HashMap<>();
        for (int i = 0; i < 256; i++) {
            dict.put(i, String.valueOf((char) i));
        }

        try (DataInputStream dis = new DataInputStream(new FileInputStream(inputFile));
             FileOutputStream fos = new FileOutputStream(outputFile)) {

            int numCodes = dis.readInt(); // koliko kodova sledi

            int nextCode = 256;
            int prevCode = -1;
            String prevString = "";

            for (int k = 0; k < numCodes; k++) {
                int code = dis.readInt();
                String entry;

                if (dict.containsKey(code)) {
                    entry = dict.get(code);
                } else if (code == nextCode) {
                    entry = prevString + prevString.charAt(0);
                } else {
                    throw new IOException("Invalid LZW code: " + code);
                }

                // dekodiran string
                for (int i = 0; i < entry.length(); i++) {
                    fos.write(entry.charAt(i));
                }

                if (prevCode != -1 && nextCode < MAX_CODES) {
                    dict.put(nextCode++, prevString + entry.charAt(0));
                }

                prevCode = code;
                prevString = entry;
            }
        }
    }
}
