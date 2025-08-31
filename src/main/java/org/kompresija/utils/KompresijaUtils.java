package org.kompresija.utils;

import org.kompresija.models.ByteCount;

import java.io.FileInputStream;
import java.io.IOException;

// Stvari koje nam cesto trebaju, da se ne ponavlja usti kod vise puta
public class KompresijaUtils {
    public static ByteCount getCounts(final String fileName) throws IOException {
        int[] counts = new int[256];
        int total = 0;

        try (FileInputStream fis = new FileInputStream(fileName)) {
            int bytesRead;
            while ((bytesRead = fis.read()) != -1) {
                counts[bytesRead & 0xFF]++;
                total++;
            }
        }

        return new ByteCount(counts, total);
    }
}
