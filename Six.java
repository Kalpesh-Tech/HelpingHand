import java.util.*;            // For List, Map, Set, Scanner
import java.util.regex.*;     // For Pattern & Matcher (used in dead code elimination)

public class Six{

    // Check if expression is constant (like 2+3*4)
    static boolean isConstant(String expr) {
        // Regex checks: only numbers (+ optional decimals) with operators
        // Example:
        // "2+3*4"  -> true
        // "t1+3"   -> false
        return expr.matches("\\d+(\\.\\d+)?([+\\-*/]\\d+(\\.\\d+)?)*");
    }

    // Evaluate constant expression
    static String evaluate(String expr) {
        try {
            // Uses JavaScript engine to evaluate expression
            // Example:
            // "2*3" -> "6"
            // "10+5" -> "15"
            return String.valueOf((int) new javax.script.ScriptEngineManager()
                    .getEngineByName("JavaScript")
                    .eval(expr));
        } catch (Exception e) {
            // If evaluation fails, return original expression
            return expr;
        }
    }

    // Algebraic simplification
    static String simplify(String expr) {

        // -------- MULTIPLICATION RULES --------
        if (expr.contains("*")) {
            String[] parts = expr.split("\\*"); // Split into operands

            // Example:
            // "1*x" -> ["1","x"]
            // "x*1" -> ["x","1"]

            if (parts.length == 2) {
                if (parts[0].equals("1")) return parts[1]; // 1*x -> x
                if (parts[1].equals("1")) return parts[0]; // x*1 -> x
            }
        }

        // -------- ADDITION RULES --------
        if (expr.contains("+")) {
            String[] parts = expr.split("\\+");

            // Example:
            // "0+x" -> ["0","x"]
            // "x+0" -> ["x","0"]

            if (parts.length == 2) {
                if (parts[0].equals("0")) return parts[1]; // 0+x -> x
                if (parts[1].equals("0")) return parts[0]; // x+0 -> x
            }
        }

        // If no rule applies → return original
        // Example: "5*3" stays "5*3"
        return expr;
    }

    // =========================
    // OPTIMIZATION
    // =========================
    static List<String> optimizeTAC(List<String> tac) {

        Map<String, String> values = new HashMap<>(); // Stores known values
        // Example: { t1 -> 6, t2 -> 6 }

        List<String> optimized = new ArrayList<>();   // Stores optimized TAC

        for (String line : tac) {

            // If line is not assignment → keep as it is
            if (!line.contains("=")) {
                optimized.add(line);
                continue;
            }

            // Split into LHS and RHS
            String[] parts = line.split("=");
            String left = parts[0].trim();              // Example: "t1"
            String right = parts[1].trim().replace(" ", ""); // Example: "2*3"

            // -------- COPY PROPAGATION --------
            // Replace variables with known values
            for (String var : values.keySet()) {
                if (right.contains(var)) {
                    right = right.replace(var, values.get(var));
                }
            }

            // Example:
            // t2 = t1 + 0  → t2 = 6 + 0 (if t1 = 6)

            // -------- SIMPLIFICATION --------
            right = simplify(right);

            // Example:
            // 6+0 → 6
            // 6*1 → 6

            // -------- CONSTANT FOLDING --------
            if (isConstant(right)) {
                right = evaluate(right);
            }

            // Example:
            // 2*3 → 6

            // Store computed value for future use
            values.put(left, right);

            // Example:
            // values = { t1->6, t2->6 }

            // Add optimized instruction
            optimized.add(left + " = " + right);
        }

        return optimized;
    }

    // =========================
    // DEAD CODE ELIMINATION
    // =========================
    static List<String> deadCodeElimination(List<String> tac) {

        Set<String> used = new HashSet<>();   // Variables that are needed
        List<String> result = new ArrayList<>(); // Final optimized TAC

        // Step 1: Start from last line (final output variable)
        if (!tac.isEmpty()) {
            String last = tac.get(tac.size() - 1);

            if (last.contains("=")) {
                used.add(last.split("=")[0].trim());
            }
        }

        // Example:
        // Last line: a = 6
        // used = { a }

        // Step 2: Traverse BACKWARD
        for (int i = tac.size() - 1; i >= 0; i--) {
            String line = tac.get(i);

            // If not assignment → keep
            if (!line.contains("=")) {
                result.add(line);
                continue;
            }

            String[] parts = line.split("=");
            String left = parts[0].trim();   // Variable
            String right = parts[1].trim();  // Expression

            // Step 3: Check if variable is used
            if (used.contains(left)) {
                result.add(line); // Keep this line

                // Step 4: Extract variables from RHS
                Matcher m = Pattern.compile("[a-zA-Z]\\w*").matcher(right);

                while (m.find()) {
                    used.add(m.group()); // Add dependencies
                }
            }

            // Example:
            // a = t3 → used = {a, t3}
            // t3 = t2*4 → used = {a, t3, t2}
        }

        // Reverse because we processed backward
        Collections.reverse(result);

        return result;
    }

    // =========================
    // MAIN
    // =========================
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        List<String> tac = new ArrayList<>();

        System.out.println("Enter TAC (empty line to stop):");

        // Read multiple TAC lines
        while (true) {
            String line = sc.nextLine();
            if (line.isEmpty()) break; // Stop when empty line
            tac.add(line);
        }

        // Step 1: Optimize TAC
        List<String> opt = optimizeTAC(tac);

        // Step 2: Remove dead code
        List<String> finalTac = deadCodeElimination(opt);

        System.out.println("\nOptimized TAC:");

        // Print final result
        for (String line : finalTac) {
            System.out.println(line);
        }
    }
}

// 
// -------------------------------------------------------------------
// Input For This: t1 = 2 * 3
// t2 = t1 + 0
// t3 = t2 * 1
// a = t3
// _______________________________________________________________
// 