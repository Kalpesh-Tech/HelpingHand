import java.util.*;  // Import utilities like List, Stack, Map, Scanner

public class five1 {

    static int tempCount = 1;  // Counter to generate temporary variables (t1, t2, ...)

    static String newTemp() {
        return "t" + (tempCount++);  // Returns new temp variable and increments counter
    }

    static void generateTAC(String expr) {
        expr = expr.replaceAll(" ", "");  // Remove all spaces from input

        String lhs = null, rhs;  // lhs = left-hand side, rhs = right-hand side

        if (expr.contains("=")) {
            String[] parts = expr.split("=");  // Split expression into LHS and RHS
            lhs = parts[0];  // Variable to assign result
            rhs = parts[1];  // Expression to evaluate
        } else {
            rhs = expr;  // If no assignment, treat whole expression as RHS
        }

        // ================= TOKENIZATION =================
        // Convert expression string into tokens (operands and operators)
        List<String> tokens = new ArrayList<>();
        StringBuilder temp = new StringBuilder();  // Temporary builder for operands

        for (char c : rhs.toCharArray()) {  // Traverse each character
            if (Character.isLetterOrDigit(c)) {
                temp.append(c);  // Build operand (variable or number)
            } else {
                if (temp.length() > 0) {
                    tokens.add(temp.toString());  // Add completed operand
                    temp.setLength(0);  // Reset temp
                }
                tokens.add(String.valueOf(c));  // Add operator as separate token
            }
        }
        if (temp.length() > 0) tokens.add(temp.toString());  // Add last operand if exists

        // ================= PRECEDENCE =================
        // Define operator precedence
        Map<String, Integer> prec = new HashMap<>();
        prec.put("+", 1);  // Low priority
        prec.put("-", 1);
        prec.put("*", 2);  // High priority
        prec.put("/", 2);

        // ================= STACKS =================
        Stack<String> val = new Stack<>();  // Value stack (operands and temp results)
        Stack<String> op = new Stack<>();   // Operator stack

        // ================= CORE LOGIC =================
        for (String token : tokens) {

            if (token.matches("[A-Za-z0-9]+")) {
                val.push(token);  // If operand → push to value stack
            }

            else if (token.equals("(")) {
                op.push(token);  // Push opening bracket to operator stack
            }

            else if (token.equals(")")) {
                // Process until matching '(' is found
                while (!op.peek().equals("(")) {
                    process(val, op);
                }
                op.pop();  // Remove '('
            }

            else { // operator (+, -, *, /)

                // Process operators with higher or equal precedence first
                while (!op.isEmpty() && !op.peek().equals("(") &&
                        prec.get(op.peek()) >= prec.get(token)) {
                    process(val, op);
                }

                op.push(token);  // Push current operator
            }
        }

        // Process remaining operators
        while (!op.isEmpty()) {
            process(val, op);
        }

        String result = val.pop();  // Final result stored in value stack

        // Print final assignment
        if (lhs != null) {
            System.out.println(lhs + " = " + result);
        } else {
            System.out.println(result);
        }
    }

    // ================= PROCESS FUNCTION =================
    // Generates TAC for one operation
    static void process(Stack<String> val, Stack<String> op) {
        String b = val.pop();  // Second operand
        String a = val.pop();  // First operand
        String operator = op.pop();  // Operator

        String t = newTemp();  // Generate new temporary variable

        // Print TAC instruction
        System.out.println(t + " = " + a + " " + operator + " " + b);

        val.push(t);  // Push result back to value stack
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);  // Input scanner

        System.out.print("Enter expression: ");
        String expr = sc.nextLine();  // Read input expression

        generateTAC(expr);  // Generate Three Address Code
    }
}


//Input : a = b + c * d