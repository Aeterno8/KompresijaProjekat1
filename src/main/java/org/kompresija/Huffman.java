package org.kompresija;

import org.kompresija.models.ByteCount;
import org.kompresija.models.Node;
import org.kompresija.utils.KompresijaUtils;

import java.io.*;
import java.util.*;

public class Huffman {

    public static void compress(final String inputFile, final String outputFile) throws IOException {
        Node root = generateHuffmanTree(inputFile);
        Map<Integer, String> codes = new HashMap<>();
        generateCodes(root, "", codes);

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

            int tableSize = dis.readInt(); // koliko ima simbola u tabeli
            Map<String, Integer> codeToSymbol = new HashMap<>(tableSize);

            for (int i = 0; i < tableSize; i++) {
                int symbol = dis.readUnsignedByte();
                String code = dis.readUTF();
                codeToSymbol.put(code, symbol);
            }

            int totalBits = dis.readInt();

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

    public static Node generateHuffmanTree(String fileName) throws IOException {
        ByteCount byteCount = KompresijaUtils.getCounts(fileName);
        int[] counts = byteCount.counts();

        List<Node> nodes = new ArrayList<>();
        for (int i = 0; i < counts.length; i++) {
            if (counts[i] > 0) {
                nodes.add(new Node(i, counts[i]));
            }
        }

        // ako je fajl prazan
        if (nodes.isEmpty()) {
            return null;
        }

        // Spajamo dok ne ostane samo jedan
        while (nodes.size() > 1) {
            // sortiranje po broju pojavljivanja
            nodes.sort(Comparator.comparingDouble(Node::getCounts));

            Node left = nodes.removeFirst();
            Node right = nodes.removeFirst();

            nodes.add(new Node(left, right));
        }

        return nodes.getFirst();
    }

    private static void generateCodes(Node node, String code, Map<Integer, String> codes) {
        if (node.isLeaf()) {
            // Ako postoji samo jedan element u stablu, njegov kod je 0
            codes.put(node.getValue(), code.isEmpty() ? "0" : code);
        } else {
            // ovde pratimo algoritam, levo nula desno jedan
            generateCodes(node.getLeft(), code + "0", codes);
            generateCodes(node.getRight(), code + "1", codes);
        }
    }
}
