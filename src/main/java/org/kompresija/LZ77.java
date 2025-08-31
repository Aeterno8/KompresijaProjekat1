package org.kompresija;

import org.kompresija.models.Token;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class LZ77 {

    // prozor unazad i look-ahead
    private static final int WINDOW_SIZE = 255;
    private static final int LOOK_AHEAD_SIZE = 15;

    public static void compress(final String inputFile, final String outputFile) throws IOException {
        try (FileInputStream fis = new FileInputStream(inputFile);
             DataOutputStream dos = new DataOutputStream(new FileOutputStream(outputFile))) {

            byte[] input = fis.readAllBytes();
            List<Token> tokens = new ArrayList<>();

            int pos = 0;
            while (pos < input.length) {
                Token t = findLongestMatch(input, pos);
                tokens.add(t);
                // pomeramo se za duzinu poklapanja + 1 simbol
                pos += t.getLength() + 1;
            }

            // broj tokena
            dos.writeInt(tokens.size());

            // svaki token u 3 bajta: offset, length, simbol
            for (Token t : tokens) {
                dos.writeByte(t.getOffset() & 0xFF);
                dos.writeByte(t.getLength() & 0xFF);
                dos.writeByte(t.getSymbol() & 0xFF);
            }
        }
    }

    public static void decompress(final String inputFile, final String outputFile) throws IOException {
        try (DataInputStream dis = new DataInputStream(new FileInputStream(inputFile));
             FileOutputStream fos = new FileOutputStream(outputFile)) {

            int numTokens = dis.readInt();
            List<Byte> out = new ArrayList<>();

            for (int i = 0; i < numTokens; i++) {
                int offset  = dis.readUnsignedByte();
                int length  = dis.readUnsignedByte();
                int symbol = dis.readUnsignedByte();

                // kopiramo length bajtova unazad, ako je offset veci od nule
                for (int j = 0; j < length; j++) {
                    if (offset > 0 && out.size() >= offset) {
                        byte b = out.get(out.size() - offset);
                        out.add(b);
                        fos.write(b & 0xFF);
                    }
                }

                // symbol
                out.add((byte) (symbol & 0xFF));
                fos.write(symbol & 0xFF);
            }
        }
    }

    private static Token findLongestMatch(final byte[] input, final int pos) {
        int bestLength = 0;
        int bestOffset = 0;

        // pocetak prozora, ne moze ispod 0
        int searchStart = Math.max(0, pos - WINDOW_SIZE);
        // maksimalna duzina poklapanja, ali ograničena look-ahead konstantom i time da mora ostati 1 bajt za simbol
        int maxLength = Math.min(LOOK_AHEAD_SIZE, input.length - pos - 1);

        // ako smo na poslednjem bajtu, nema poklapanja
        if (pos == input.length - 1) {
            int last = input[pos] & 0xFF;
            return new Token(0, 0, last);
        }

        // gledamo prozor unazad
        for (int i = searchStart; i < pos; i++) {
            int length = 0;

            while (length < maxLength &&
                    (pos + length) < (input.length - 1) && // mesto za simbol
                    input[i + length] == input[pos + length]) {
                length++;
            }

            if (length > bestLength) {
                bestLength = length;
                bestOffset = pos - i; // idemo unazad
                if (bestLength == maxLength) break; // dosli smo do maksimuma
            }
        }

        // Simbol je bajt odmah iza poklapanja, ako nema poklapanja - trenutni + 0
        int symbolIndex = pos + bestLength;
        int symbol = (symbolIndex < input.length) ? (input[symbolIndex] & 0xFF) : 0;

        // ogranicavamo se sa jednim bajtom jer zapisujemo writeByte
        if (bestOffset > 255) bestOffset = 255;
        if (bestLength > 255) bestLength = 255;

        return new Token(bestOffset, bestLength, symbol);
    }
}
