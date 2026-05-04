import java.io.*;
import java.util.*;

public class MacroProcessor {

    // -------- MNT Entry Structure --------
    // This class represents one entry in Macro Name Table
    static class MNTEntry {
        int index;        // Serial number of macro
        String name;      // Macro name
        int mdtIndex;     // Starting index of macro in MDT
        String params;    // Parameters (A,B)

        MNTEntry(int index, String name, int mdtIndex, String params) {
            this.index = index;
            this.name = name;
            this.mdtIndex = mdtIndex;
            this.params = params;
        }
    }

    // MDT (Macro Definition Table)
    // Stores actual macro body line by line
    static List<String> MDT = new ArrayList<>();

    // MNT (Macro Name Table)
    // Stores macro details (name, index, parameters)
    static List<MNTEntry> MNT = new ArrayList<>();

    public static void main(String[] args) throws Exception {

        // -------- STEP 1: READ INPUT FILE --------
        List<String> code = new ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader("macro.txt"));
        String line;

        // Read each line from file and store in list
        while ((line = br.readLine()) != null) {
            code.add(line.trim());
        }
        br.close();

        // -------- PASS 1: BUILD MNT & MDT --------
        // Pass 1 scans macro definitions and stores them

        int i = 0;

        while (i < code.size()) {

            // Check if line starts macro definition
            if (code.get(i).equals("MACRO")) {

                i++;

                // Next line contains macro name + parameters
                String[] parts = code.get(i).split(" ");
                String name = parts[0];

                // Collect parameters (A B → A,B)
                String params = "";
                for (int k = 1; k < parts.length; k++) {
                    params += parts[k];
                    if (k != parts.length - 1) params += ",";
                }

                // Create entry in MNT
                // index = macro number
                // MDT index = current size of MDT (starting position)
                MNT.add(new MNTEntry(MNT.size() + 1, name, MDT.size(), params));

                i++;

                // Store macro body into MDT until MEND
                while (!code.get(i).equals("MEND")) {
                    MDT.add(code.get(i));
                    i++;
                }

                // Add MEND also to MDT
                MDT.add("MEND");
            }

            i++;
        }

        // -------- PASS 2: EXPAND MACROS --------
        // Replace macro calls with actual expanded code

        System.out.println("Expanded Code:\n");

        i = 0;

        while (i < code.size()) {

            String curr = code.get(i);

            // Skip macro definition part
            if (curr.equals("MACRO")) {
                while (!code.get(i).equals("MEND")) {
                    i++;
                }
            }
            else {

                // Split line into tokens
                String[] parts = curr.split(" ");

                // Check if current line is a macro call
                MNTEntry entry = null;

                for (MNTEntry e : MNT) {
                    if (e.name.equals(parts[0])) {
                        entry = e;
                        break;
                    }
                }

                // If macro found → expand it
                if (entry != null) {

                    int j = entry.mdtIndex;

                    // Traverse MDT from starting index
                    while (!MDT.get(j).equals("MEND")) {

                        String temp = MDT.get(j);

                        // -------- PARAMETER REPLACEMENT --------
                        // Replace formal parameters (A, B)
                        // with actual arguments from macro call

                        if (parts.length > 1)
                            temp = temp.replace("A", parts[1]);

                        if (parts.length > 2)
                            temp = temp.replace("B", parts[2]);

                        // Print expanded line
                        System.out.println(temp);

                        j++;
                    }

                } else {
                    // If not a macro call → print line as it is
                    System.out.println(curr);
                }
            }

            i++;
        }

        // -------- PRINT MNT --------
        System.out.println("\nMNT:");
        System.out.println("Index\tName\tMDT Index\tParameters");

        for (MNTEntry e : MNT) {
            System.out.println(e.index + "\t" + e.name + "\t" + e.mdtIndex + "\t\t" + e.params);
        }

        // -------- PRINT MDT --------
        System.out.println("\nMDT:");
        System.out.println("Index\tDefinition");

        for (int k = 0; k < MDT.size(); k++) {
            System.out.println(k + "\t" + MDT.get(k));
        }
    }
}