package org.kompresija;

import org.kompresija.models.ByteCount;
import org.kompresija.utils.KompresijaUtils;

import java.io.IOException;

public class Entropy {
    public static double getEntropy(final String filename) throws IOException {
        ByteCount byteCount = KompresijaUtils.getCounts(filename);

        double entropy = 0.0;
        for (int i = 0; i < 256; i++) {
            if (byteCount.counts()[i] > 0) {
                double p = (double) byteCount.counts()[i] / byteCount.total();
                entropy -= p * (Math.log(p) / Math.log(2));
            }
        }

        return entropy;
    }
}
