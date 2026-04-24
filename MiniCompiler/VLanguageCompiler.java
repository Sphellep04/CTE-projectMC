import java.util.*;
import java.util.regex.*;

public class VLanguageCompiler {
    // Language components
    static Set<String> keywords = Set.of("BEGIN", "INTEGER", "LET", "INPUT", "WRITE", "END");
    static Set<String> operators = Set.of("+", "-", "*", "/");
    static Set<String> invalidSymbols = Set.of("%", "$", "&", "<", ">", ";");
    static Set<String> validSymbols = Set.of("=");
    static Set<String> declaredVariables = new HashSet<>();
    static Map<String, Integer> registers = new HashMap<>();
    static boolean programStarted = false;
    static boolean programEnded = false;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== Mini Compiler ===");
        System.out.println("Enter program lines (type 'RUN' to compile or 'EXIT' to quit):");

        List<String> programLines = new ArrayList<>();
        while (true) {
            System.out.print("> ");
            String line = scanner.nextLine().trim();

            if (line.equalsIgnoreCase("EXIT")) {
                break;
            }

            if (line.equalsIgnoreCase("RUN")) {
                compileProgram(programLines);
                programLines.clear();
                continue;
            }

            programLines.add(line);
        }
        scanner.close();
    }

    static void compileProgram(List<String> programLines) {
        System.out.println("\n=== Compilation Process ===");

        // Reset state for new compilation
        declaredVariables.clear();
        registers.clear();
        programStarted = false;
        programEnded = false;

        // First pass for declarations
        for (String line : programLines) {
            if (line.startsWith("INTEGER")) {
                String[] vars = line.replace("INTEGER", "").split(",");
                for (String var : vars)
                    declaredVariables.add(var.trim());
            }
        }

        // Second pass for compilation
        for (String line : programLines) {
            if (!isValid(line)) {
                System.out.println("\nError in line: " + line);
                continue;
            }

            if (line.startsWith("BEGIN")) {
                programStarted = true;
                continue;
            }

            if (line.startsWith("END")) {
                programEnded = true;
                continue;
            }

            if (programStarted && !programEnded) {
                if (line.startsWith("LET") || line.matches("[A-Za-z]+\\s*=.*")) {
                    runCompilerStages(line);
                } else if (line.startsWith("INPUT") || line.startsWith("WRITE")) {
                    System.out.println("\nProcessing: " + line);
                    lexicalAnalysis(line);
                    syntaxAnalysis(line);
                    semanticAnalysis(line);
                }
            }
        }

        if (!programStarted) {
            System.out.println("Error: Program must start with BEGIN");
        }
        if (!programEnded) {
            System.out.println("Warning: Program missing END statement");
        }
    }

    // Validation with detailed error reporting
    static boolean isValid(String line) {
        List<String> errors = new ArrayList<>();

        // Check for BEGIN/END placement
        if (line.startsWith("BEGIN") && programStarted) {
            errors.add("Syntax Error: Duplicate BEGIN statement");
        }
        if (line.startsWith("END") && programEnded) {
            errors.add("Syntax Error: Duplicate END statement");
        }

        // Lexical checks
        for (String word : line.split("[ =,+\\-*/()]+")) {
            if (!word.isEmpty() && Character.isLetter(word.charAt(0))) {
                if (!keywords.contains(word.toUpperCase()) && !word.matches("[a-zA-Z]+")) {
                    errors.add("Lexical Error: Invalid token -> " + word);
                }

            }
        }

        // Semantic checks for variables
        if (line.startsWith("LET") || line.matches("[A-Za-z]+\\s*=.*")) {
            String var = line.split("=")[0].replace("LET", "").trim();
            if (!declaredVariables.contains(var) && !keywords.contains(var)) {
                errors.add("Semantic Error: Undeclared variable -> " + var);
            }
        }

        // Syntax checks
        if (line.matches(".*[0-9]+[a-zA-Z]+.*") || line.matches(".*[a-zA-Z]+[0-9]+.*")) {
            errors.add("Syntax Error: Invalid identifier naming");
        }

        if (line.matches(".*[+\\-*/]{2,}.*")) {
            errors.add("Syntax Error: Invalid operator combination");
        }

        // Invalid symbol check
        for (char ch : line.toCharArray()) {
            if (invalidSymbols.contains(String.valueOf(ch))) {
                errors.add("Semantic Error: Invalid symbol -> " + ch);
            }
        }

        if (!errors.isEmpty()) {
            System.out.println("\nErrors in line: " + line);
            errors.forEach(System.out::println);
            return false;
        }
        return true;
    }

    // Compilation stages
    static void runCompilerStages(String line) {
        System.out.println("\nProcessing: " + line);
        lexicalAnalysis(line);
        syntaxAnalysis(line);
        semanticAnalysis(line);
        line = applyConstantFolding(line);
        intermediateCode(line);
        codeGeneration(line);
        codeOptimization(line);
        targetMachineCode(line);
    }

    // Stage 1: Lexical analysis
    static void lexicalAnalysis(String line) {
        System.out.println("[1] Lexical Analysis:");
        System.out.println("    Tokens: " + Arrays.toString(line.split("\\s+|(?<=[=+\\-*/])|(?=[=+\\-*/])")));
    }

    // Stage 2: Syntax analysis
    static void syntaxAnalysis(String line) {
        System.out.println("[2] Syntax Analysis:");
        if (line.matches("LET\\s+[a-zA-Z]+\\s*=\\s*([a-zA-Z]+|\\d+)(\\s*[+\\-*/]\\s*([a-zA-Z]+|\\d+))*")) {
            System.out.println("    Valid assignment statement");
        } else if (line.matches("[a-zA-Z]+\\s*=\\s*([a-zA-Z]+|\\d+)(\\s*[+\\-*/]\\s*([a-zA-Z]+|\\d+))*")) {
            System.out.println("    Valid assignment statement");
        } else {
            System.out.println("    Syntax error detected");
        }
    }

    // Stage 3: Semantic analysis
    static void semanticAnalysis(String line) {
        System.out.println("[3] Semantic Analysis:");
        String[] parts = line.split("=");
        if (parts.length == 2) {
            String lhs = parts[0].replace("LET", "").trim();
            String rhs = parts[1].trim();

            if (!declaredVariables.contains(lhs)) {
                System.out.println("    Warning: Variable '" + lhs + "' not declared");
            }

            for (String var : rhs.split("[+\\-*/]")) {
                var = var.trim();
                if (var.matches("[a-zA-Z]+") && !declaredVariables.contains(var)) {
                    System.out.println("    Warning: Variable '" + var + "' not declared");
                }
            }
        }
    }

    // Optimization: Constant folding
    static String applyConstantFolding(String line) {
        System.out.println("[Optimization] Constant folding:");
        String original = line;
        boolean changed;
        do {
            changed = false;
            Matcher matcher = Pattern.compile("(\\d+)\\s*([+\\-*/])\\s*(\\d+)").matcher(line);
            if (matcher.find()) {
                int left = Integer.parseInt(matcher.group(1));
                int right = Integer.parseInt(matcher.group(3));
                int result = switch (matcher.group(2)) {
                    case "+" -> left + right;
                    case "-" -> left - right;
                    case "*" -> left * right;
                    case "/" -> right != 0 ? left / right : 0;
                    default -> 0;
                };
                line = line.replaceFirst(Pattern.quote(matcher.group(0)), String.valueOf(result));
                changed = true;
            }
        } while (changed);

        if (!line.equals(original)) {
            System.out.println("    Optimized: " + original + " -> " + line);
        } else {
            System.out.println("    No optimization possible");
        }
        return line;
    }

    // Stage 4: Intermediate code generation
    static void intermediateCode(String line) {
        System.out.println("[4] Intermediate Code Representation:");
        String[] parts = line.split("=");
        if (parts.length == 2) {
            String lhs = parts[0].replace("LET", "").trim();
            String rhs = parts[1].trim();
            System.out.println("    3-address code:");
            System.out.println("    t1 = " + rhs);
            System.out.println("    " + lhs + " = t1");
        }
    }

    // Stage 5: Code generation
    static void codeGeneration(String line) {
        System.out.println("[5] Code Generation:");
        String[] parts = line.split("=");
        if (parts.length == 2) {
            String lhs = parts[0].replace("LET", "").trim();
            String rhs = parts[1].trim();

            if (!registers.containsKey(lhs)) {
                registers.put(lhs, registers.size());
            }

            System.out.println("    MOV R" + registers.get(lhs) + ", " + rhs);
        }
    }

    // Stage 6: Code optimization
    static void codeOptimization(String line) {
        System.out.println("[6] Code Optimization:");
        System.out.println("    No additional optimizations applied");
    }

    // Stage 7: Target code
    static void targetMachineCode(String line) {
        System.out.println("[7] Target Machine Code:");
        System.out.println("    MOV EAX, " + line.split("=")[1].trim());
        System.out.println("    MOV [EBP-" + (registers.size() * 4) + "], EAX");
    }
}