import java.io.*;
import java.util.*;

public class Pass2 {

    // Symbol Table → loaded from Pass 1 (symbol → address)
    static Map<String, Integer> symtab = new LinkedHashMap<>();

    // Literal Table → loaded from Pass 1 (literal → address)
    static Map<String, Integer> littab = new LinkedHashMap<>();

    // Opcode Table → maps instruction → (Type, Opcode)
    // IS = Imperative Statement
    // AD = Assembler Directive
    static Map<String, String> optab = new HashMap<>();

    // Static block to initialize opcode table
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

        // Load Symbol Table and Literal Table from Pass 1 output file
        loadTables();

        // Read assembly input again
        BufferedReader br = new BufferedReader(new FileReader("input.txt"));
        String line;

        System.out.println("\nIntermediate Code:\n");

        // Process each line
        while ((line = br.readLine()) != null) {

            // Remove commas and split into tokens
            String[] parts = line.replace(",", "").split("\\s+");

            // ---------------- START ----------------
            if (parts[0].equals("START")) {
                // AD → Assembler Directive
                // (AD,1) → START opcode
                // (C,value) → constant value
                System.out.println("(AD,1) (C," + parts[1] + ")");
                continue;
            }

            // ---------------- END ----------------
            if (parts[0].equals("END")) {
                System.out.println("(AD,2)");
                break;
            }

            // ---------------- LABEL HANDLING ----------------
            // If first token is not instruction → it's a label
            // Remove it before processing instruction
            if (!optab.containsKey(parts[0])) {
                parts = Arrays.copyOfRange(parts, 1, parts.length);
            }

            // Current instruction
            String inst = parts[0];

            // ---------------- GENERATE IC ----------------
            if (optab.containsKey(inst)) {

                // Get opcode representation (e.g., IS,1)
                String ic = "(" + optab.get(inst) + ")";

                String operand = "";

                // ---------------- OPERAND 1 ----------------
                if (parts.length > 1) {

                    // If operand is symbol → (S,index)
                    if (symtab.containsKey(parts[1])) {
                        int idx = new ArrayList<>(symtab.keySet()).indexOf(parts[1]) + 1;
                        operand = "(S," + idx + ")";
                    }

                    // If operand is literal → (L,index)
                    else if (littab.containsKey(parts[1])) {
                        int idx = new ArrayList<>(littab.keySet()).indexOf(parts[1]) + 1;
                        operand = "(L," + idx + ")";
                    }
                }

                // ---------------- OPERAND 2 ----------------
                if (parts.length > 2) {

                    // Check symbol
                    if (symtab.containsKey(parts[2])) {
                        int idx = new ArrayList<>(symtab.keySet()).indexOf(parts[2]) + 1;
                        operand = "(S," + idx + ")";
                    }

                    // Check literal
                    else if (littab.containsKey(parts[2])) {
                        int idx = new ArrayList<>(littab.keySet()).indexOf(parts[2]) + 1;
                        operand = "(L," + idx + ")";
                    }
                }

                // Print Intermediate Code
                System.out.println(ic + " " + operand);
            }
        }

        br.close();
    }

    // ---------------- LOAD TABLES FROM FILE ----------------
    static void loadTables() throws Exception {

        BufferedReader br = new BufferedReader(new FileReader("tables.txt"));
        String line;

        // Mode tells which table we are reading
        String mode = "";

        while ((line = br.readLine()) != null) {

            // Detect table type
            if (line.equals("SYMTAB")) {
                mode = "S";
                continue;
            } else if (line.equals("LITTAB")) {
                mode = "L";
                continue;
            } else if (line.equals("POOLTAB")) {
                mode = "P";
                continue;
            }

            // Split line into symbol/literal and address
            String[] parts = line.split(" ");

            // ---------------- SYMBOL TABLE ----------------
            if (mode.equals("S")) {
                symtab.put(parts[0], Integer.parseInt(parts[1]));
            }

            // ---------------- LITERAL TABLE ----------------
            else if (mode.equals("L")) {
                littab.put(parts[0], Integer.parseInt(parts[1]));
            }

            // POOLTAB not used in IC generation here
        }

        br.close();
    }
}