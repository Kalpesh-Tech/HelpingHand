import java.io.*;
import java.util.*;

public class Pass1 {

    // Set of machine instructions (used to identify opcodes)
    static Set<String> instructions = new HashSet<>(Arrays.asList(
            "STOP","ADD","SUB","MULT","MOVER","MOVEM","COMP","BC","DIV","READ","PRINT","STORE"
    ));

    // Set of assembler directives
    static Set<String> directives = new HashSet<>(Arrays.asList(
            "START","END","LTORG","ORIGIN","EQU","DS","DC"
    ));

    // Symbol Table → stores (symbol → address)
    static Map<String, Integer> symtab = new LinkedHashMap<>();

    // Literal Table → stores literals like ='5'
    static List<String> littab = new ArrayList<>();

    // Stores addresses of literals (parallel to littab)
    static List<Integer> litAddr = new ArrayList<>();

    // Pool Table → stores starting index of each literal pool
    static List<Integer> pooltab = new ArrayList<>();

    // Location Counter (LC)
    static int lc = 0;

    public static void main(String[] args) throws Exception {

        // Read assembly input file
        BufferedReader br = new BufferedReader(new FileReader("input.txt"));
        String line;

        // Initialize pool table with first pool starting index
        pooltab.add(0);

        // Read file line by line
        while ((line = br.readLine()) != null) {

            // Remove commas and split tokens
            String[] parts = line.replace(",", "").split("\\s+");

            // ---------------- START directive ----------------
            if (parts[0].equals("START")) {
                // Initialize LC with starting address
                lc = Integer.parseInt(parts[1]);
                continue;
            }

            // ---------------- LABEL HANDLING ----------------
            // If first token is NOT instruction or directive → it's a label
            if (!instructions.contains(parts[0]) && !directives.contains(parts[0])) {
                symtab.put(parts[0], lc); // store label with current LC

                // Remove label from parts so rest can be processed
                parts = Arrays.copyOfRange(parts, 1, parts.length);
            }

            // Current instruction/directive
            String inst = parts[0];

            // ---------------- LITERAL DETECTION ----------------
            // Check for literals like ='5'
            for (String p : parts) {
                if (p.startsWith("=")) {

                    // Add only if not already present
                    if (!littab.contains(p)) {
                        littab.add(p);     // store literal
                        litAddr.add(-1);   // address not assigned yet
                    }
                }
            }

            // ---------------- LTORG / END ----------------
            if (inst.equals("LTORG") || inst.equals("END")) {

                // Assign addresses to all pending literals
                assignLiterals();

                // If END → stop processing
                if (inst.equals("END")) break;

                continue;
            }

            // ---------------- DS (Define Storage) ----------------
            if (inst.equals("DS")) {
                // Reserve memory → increment LC by given size
                lc += Integer.parseInt(parts[1]);
                continue;
            }

            // ---------------- NORMAL INSTRUCTION ----------------
            // Increment LC by 1 for each instruction
            lc++;
        }

        br.close();

        // ---------------- WRITE TABLES TO FILE ----------------
        BufferedWriter bw = new BufferedWriter(new FileWriter("tables.txt"));

        // Write Symbol Table
        bw.write("SYMTAB\n");
        for (String s : symtab.keySet()) {
            bw.write(s + " " + symtab.get(s) + "\n");
        }

        // Write Literal Table
        bw.write("LITTAB\n");
        for (int i = 0; i < littab.size(); i++) {
            bw.write(littab.get(i) + " " + litAddr.get(i) + "\n");
        }

        // Write Pool Table
        bw.write("POOLTAB\n");
        for (int p : pooltab) {
            bw.write(p + "\n");
        }

        bw.close();

        System.out.println("Pass 1 Completed. Tables generated in tables.txt");
    }

    // ---------------- ASSIGN ADDRESSES TO LITERALS ----------------
    static void assignLiterals() {

        // Traverse literal table
        for (int i = 0; i < littab.size(); i++) {

            // If address not assigned yet
            if (litAddr.get(i) == -1) {

                // Assign current LC
                litAddr.set(i, lc);

                // Increment LC after assigning
                lc++;
            }
        }

        // Add new pool starting index
        pooltab.add(littab.size());
    }
}