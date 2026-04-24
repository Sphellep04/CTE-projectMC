import compiler.CompilerEngine;
import compiler.CompilerEngine.CompilationResult;
import compiler.CompilerUI;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class VLanguageCompiler {
    public static void main(String[] args) {
        if (args.length > 0 && "--cli".equals(args[0])) {
            runCli(args);
        } else {
            CompilerUI.showGui();
        }
    }

    private static void runCli(String[] args) {
        String source;
        if (args.length > 1) {
            Path filePath = Path.of(args[1]);
            try {
                source = Files.readString(filePath);
            } catch (IOException e) {
                System.err.println("Failed to read file: " + e.getMessage());
                return;
            }
        } else {
            source = readSourceFromPrompt();
        }

        CompilerEngine engine = new CompilerEngine();
        CompilationResult result = engine.compile(source);

        System.out.println("=== Compilation Output ===");
        System.out.println(result.getErrorText());
        if (!result.astTree.trim().isEmpty()) {
            System.out.println("\n--- AST ---\n" + result.astTree);
        }
        if (!result.irLines.isEmpty()) {
            System.out.println("--- Intermediate Representation ---");
            result.irLines.forEach(System.out::println);
        }
        if (!result.targetCodeLines.isEmpty()) {
            System.out.println("--- Target Code ---");
            result.targetCodeLines.forEach(System.out::println);
        }
    }

    private static String readSourceFromPrompt() {
        Scanner scanner = new Scanner(System.in);
        List<String> lines = new ArrayList<>();
        System.out.println("Enter source code. Type a single line with END to finish:");

        while (true) {
            String line = scanner.nextLine();
            lines.add(line);
            if (line.trim().equalsIgnoreCase("END")) {
                break;
            }
        }

        return String.join("\n", lines);
    }
}
