package org.kompresija;

import org.kompresija.models.ByteCount;
import org.kompresija.models.Symbol;
import org.kompresija.utils.KompresijaUtils;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ShannonFano {

    public static void compress(final String inputFile, final String outputFile) throws IOException {
        ByteCount bc = KompresijaUtils.getCounts(inputFile);
        int[] counts = bc.counts();

        List<Symbol> symbols = new ArrayList<>();
        for (int v = 0; v < counts.length; v++) {
            if (counts[v] > 0) {
                symbols.add(new Symbol(v, counts[v]));
            }
        }

        // sort opadajuce po count-u
        symbols.sort((a, b) -> Integer.compare(b.getCount(), a.getCount()));

        // generisemo kodovem, rekurzija krece pa su start i end pocetak i kraj metode
        generateShannonFanoCodes(symbols, 0, symbols.size() - 1);

        // value -> code
        Map<Integer, String> codes = new HashMap<>(symbols.size());
        for (Symbol s : symbols) {
            codes.put(s.getValue(), s.getCode());
        }

        try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(outputFile));
             FileInputStream fis = new FileInputStream(inputFile)) {

            dos.writeInt(codes.size());

            // tabela simbola i vrednosti, trebace nam za dekompresovanje
            for (Map.Entry<Integer, String> entry : codes.entrySet()) {
                dos.writeByte(entry.getKey());
                dos.writeUTF(entry.getValue());
            }

            // svi bitovi, StringBuilder je efikasniji za koriscenje
            StringBuilder allBits = new StringBuilder();
            int byteValue;
            while ((byteValue = fis.read()) != -1) {
                String code = codes.get(byteValue & 0xFF);
                allBits.append(code);
            }

            // koliko ukupno bitova upisujemo (poslednji bajt moze biti delimicno popunjen)
            dos.writeInt(allBits.length());

            for (int i = 0; i < allBits.length(); i += 8) {
                int b = 0;
                // drugi if je ako na kraju nemamo tacno 8 bitova nego manje
                for (int j = 0; j < 8 && i + j < allBits.length(); j++) {
                    // ako je 0 onda nema potrebe ista da radimo, posto je na pocetku svuda nula th. b=0 je kao 00000000
                    if (allBits.charAt(i + j) == '1') {
                        // obacimo 1 na poziciju koja nam treba, da nema 7-j onda bi ubacivanje bilo suportno od onoga sto nam treba
                        b |= (1 << (7 - j));
                    }
                }
                dos.writeByte(b);
            }
        }
    }

    public static void decompress(final String inputFile, final String outputFile) throws IOException {
        try (DataInputStream dis = new DataInputStream(new FileInputStream(inputFile));
             FileOutputStream fos = new FileOutputStream(outputFile)) {

            // koliko ima simbola u tabeli
            int tableSize = dis.readInt();
            Map<String, Integer> codeToSymbol = new HashMap<>(tableSize);

            // kod -> value
            for (int i = 0; i < tableSize; i++) {
                int symbol = dis.readUnsignedByte();
                String code = dis.readUTF();
                codeToSymbol.put(code, symbol);
            }

            // ukupan broj validnih bitova koji slede
            int totalBits = dis.readInt();

            // dekodiramo u hodu, bez pravljenja allBits niza
            StringBuilder current = new StringBuilder();
            int bitsRead = 0;

            while (bitsRead < totalBits) {
                int oneByte = dis.readUnsignedByte();

                for (int j = 0; j < 8 && bitsRead < totalBits; j++) {
                    int bit = (oneByte >> (7 - j)) & 1;
                    current.append(bit == 1 ? '1' : '0');

                    Integer sym = codeToSymbol.get(current.toString());
                    if (sym != null) {
                        fos.write(sym);
                        current.setLength(0);
                    }

                    bitsRead++;
                }
            }
        }
    }

    private static void generateShannonFanoCodes(List<Symbol> symbols, int start, int end) {
        // 0 ili 1 element -> nema deljenja
        if (start >= end) {
            if (start == end && symbols.get(start).getCode().isEmpty()) {
                //jedini simbol dobija kod "0"
                symbols.get(start).setCode("0");
            }
            return;
        }

        // samo dva elementa, samo jedno moguce deljenje
        if (start + 1 == end) {
            symbols.get(start).setCode(symbols.get(start).getCode() + "0");
            symbols.get(end).setCode(symbols.get(end).getCode() + "1");
            return;
        }

        long total = 0;
        for (int i = start; i <= end; i++) {
            total += symbols.get(i).getCount();
        }

        // najbolje deljenje
        long leftSum = 0; // suma svih pojavljivanja na levoj strani
        int split = start; // na desnoj strani
        long bestDiff = Long.MAX_VALUE; // najmanja razlika, idealno 0, za pocetak se stavlja "beskonacno" odnosno u ovom slucaju ekvivalentno max long vrednosti

        for (int i = start; i < end; i++) {
            leftSum += symbols.get(i).getCount();
            long rightSum = total - leftSum;
            long diff = Math.abs(leftSum - rightSum);
            if (diff < bestDiff) {
                bestDiff = diff;
                split = i;
            }
        }

        // prefiksi, levoj strani ide nula desnoj jedan
        for (int i = start; i <= split; i++) {
            symbols.get(i).setCode(symbols.get(i).getCode() + "0");
        }
        for (int i = split + 1; i <= end; i++) {
            symbols.get(i).setCode(symbols.get(i).getCode() + "1");
        }

        // idemo dalje sa levom i desnom stranom, rekurzija prestane kada se ispuni neki od prva dva uslova
        generateShannonFanoCodes(symbols, start, split);
        generateShannonFanoCodes(symbols, split + 1, end);
    }
}
