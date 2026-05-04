import java.io.*;
import java.util.*;

public class TwoPassAssembler {

    // ---------------- MACHINE INSTRUCTIONS ----------------
    static Set<String> instructions = new HashSet<>(Arrays.asList(
            "STOP","ADD","SUB","MULT","MOVER","MOVEM","COMP","BC","DIV","READ","PRINT","STORE"
    ));

    // ---------------- ASSEMBLER DIRECTIVES ----------------
    static Set<String> directives = new HashSet<>(Arrays.asList(
            "START","END","LTORG","ORIGIN","EQU","DS","DC"
    ));

    // ---------------- TABLES ----------------
    static Map<String, Integer> symtab = new LinkedHashMap<>(); // Symbol Table
    static List<String> littab = new ArrayList<>();             // Literal Table
    static List<Integer> litAddr = new ArrayList<>();           // Literal Addresses
    static List<Integer> pooltab = new ArrayList<>();           // Pool Table

    // ---------------- LOCATION COUNTER ----------------
    static int lc = 0;

    // ---------------- OPCODE TABLE ----------------
    static Map<String, String> optab = new HashMap<>();

    static {
        optab.put("STOP", "IS,0");
        optab.put("ADD", "IS,1");
        optab.put("SUB", "IS,2");
        optab.put("MULT", "IS,3");
        optab.put("MOVER", "IS,4");
        optab.put("MOVEM", "IS,5");
        optab.put("COMP", "IS,6");
        optab.put("BC", "IS,7");
        optab.put("DIV", "IS,8");
        optab.put("READ", "IS,9");
        optab.put("PRINT", "IS,10");
        optab.put("STORE", "IS,11");
    }

    public static void main(String[] args) throws Exception {

        List<String> code = new ArrayList<>();

        // Read input file
        BufferedReader br = new BufferedReader(new FileReader("input.txt"));
        String line;
        while ((line = br.readLine()) != null) {
            code.add(line);
        }
        br.close();

        System.out.println("===== PASS 1 =====");
        pass1(code);

        System.out.println("\n===== PASS 2 =====");
        pass2(code);
    }

    // =====================================================
    // ====================== PASS 1 ========================
    // =====================================================
    static void pass1(List<String> code) {

        pooltab.add(0); // Initialize first pool

        for (String line : code) {

            String[] parts = line.replace(",", "").split("\\s+");

            // START directive → initialize LC
            if (parts[0].equals("START")) {
                lc = Integer.parseInt(parts[1]);
                continue;
            }

            // LABEL HANDLING
            // If first token is not instruction/directive → it's a label
            if (!instructions.contains(parts[0]) && !directives.contains(parts[0])) {
                symtab.put(parts[0], lc);

                // Remove label from line
                parts = Arrays.copyOfRange(parts, 1, parts.length);
            }

            String inst = parts[0];

            // LITERAL DETECTION
            for (String p : parts) {
                if (p.startsWith("=")) {
                    if (!littab.contains(p)) {
                        littab.add(p);
                        litAddr.add(-1); // address not assigned yet
                    }
                }
            }

            // LTORG / END → assign literal addresses
            if (inst.equals("LTORG") || inst.equals("END")) {
                assignLiterals();

                if (inst.equals("END")) break;
                continue;
            }

            // DS → reserve memory
            if (inst.equals("DS")) {
                lc += Integer.parseInt(parts[1]);
                continue;
            }

            // Normal instruction → increment LC
            lc++;
        }

        // PRINT TABLES
        System.out.println("Symbol Table:");
        for (String s : symtab.keySet()) {
            System.out.println(s + " -> " + symtab.get(s));
        }

        System.out.println("\nLiteral Table:");
        for (int i = 0; i < littab.size(); i++) {
            System.out.println(littab.get(i) + " -> " + litAddr.get(i));
        }

        System.out.println("\nPool Table:");
        System.out.println(pooltab);
    }

    // Assign addresses to literals
    static void assignLiterals() {
        for (int i = 0; i < littab.size(); i++) {
            if (litAddr.get(i) == -1) {
                litAddr.set(i, lc++);
            }
        }
        pooltab.add(littab.size());
    }

    // =====================================================
    // ====================== PASS 2 ========================
    // =====================================================
    static void pass2(List<String> code) {

        for (String line : code) {

            String[] parts = line.replace(",", "").split("\\s+");

            // START
            if (parts[0].equals("START")) {
                System.out.println("(AD,1) (C," + parts[1] + ")");
                continue;
            }

            // END
            if (parts[0].equals("END")) {
                System.out.println("(AD,2)");
                break;
            }

            // Remove label if present
            if (!optab.containsKey(parts[0])) {
                parts = Arrays.copyOfRange(parts, 1, parts.length);
            }

            String inst = parts[0];

            if (optab.containsKey(inst)) {

                String ic = "(" + optab.get(inst) + ")";
                String operand = "";

                // Operand handling
                if (parts.length > 1) {

                    if (symtab.containsKey(parts[1])) {
                        int idx = new ArrayList<>(symtab.keySet()).indexOf(parts[1]) + 1;
                        operand = "(S," + idx + ")";
                    } else if (littab.contains(parts[1])) {
                        int idx = littab.indexOf(parts[1]) + 1;
                        operand = "(L," + idx + ")";
                    }
                }

                if (parts.length > 2) {

                    if (symtab.containsKey(parts[2])) {
                        int idx = new ArrayList<>(symtab.keySet()).indexOf(parts[2]) + 1;
                        operand = "(S," + idx + ")";
                    } else if (littab.contains(parts[2])) {
                        int idx = littab.indexOf(parts[2]) + 1;
                        operand = "(L," + idx + ")";
                    }
                }

                System.out.println(ic + " " + operand);
            }
        }
    }
}