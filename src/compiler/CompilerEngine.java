package compiler;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import compiler.ast.AST;

public class CompilerEngine {
    public static class CompilationResult {
        public final boolean success;
        public final List<String> errors;
        public final String astTree;
        public final List<String> irLines;
        public final List<String> targetCodeLines;

        public CompilationResult(boolean success, List<String> errors, String astTree, List<String> irLines, List<String> targetCodeLines) {
            this.success = success;
            this.errors = new ArrayList<>(errors);
            this.astTree = astTree;
            this.irLines = new ArrayList<>(irLines);
            this.targetCodeLines = new ArrayList<>(targetCodeLines);
        }

        public String getErrorText() {
            if (errors.isEmpty()) {
                return "No errors. Compilation succeeded.";
            }
            StringBuilder builder = new StringBuilder();
            for (String error : errors) {
                builder.append(error).append("\n");
            }
            return builder.toString();
        }
    }

    public CompilationResult compile(String source) {
        List<String> errors = new ArrayList<>();
        AST.Program program;
        try {
            Lexer lexer = new Lexer(source);
            List<Token> tokens = lexer.tokenize();
            Parser parser = new Parser(tokens);
            program = parser.parseProgram();
        } catch (Parser.ParserException ex) {
            errors.add(ex.getMessage());
            return new CompilationResult(false, errors, "", new ArrayList<>(), new ArrayList<>());
        }

        SemanticAnalyzer semanticAnalyzer = new SemanticAnalyzer();
        List<String> semanticErrors = semanticAnalyzer.analyze(program);
        errors.addAll(semanticErrors);

        List<String> irLines = generateIR(program);
        List<String> targetLines = generateTargetCode(irLines);
        String astTree = program.toTreeString();

        boolean success = semanticErrors.isEmpty();
        return new CompilationResult(success, errors, astTree, irLines, targetLines);
    }

    private List<String> generateIR(AST.Program program) {
        List<String> ir = new ArrayList<>();
        TempGenerator temps = new TempGenerator();

        for (AST.Statement statement : program.statements) {
            if (statement instanceof AST.Assignment) {
                AST.Assignment assignment = (AST.Assignment) statement;
                String rhs = lowerExpression(assignment.expression, ir, temps);
                ir.add(assignment.variable + " = " + rhs);
            } else if (statement instanceof AST.InputStatement) {
                AST.InputStatement inputStatement = (AST.InputStatement) statement;
                ir.add("INPUT " + inputStatement.variable);
            } else if (statement instanceof AST.WriteStatement) {
                AST.WriteStatement writeStatement = (AST.WriteStatement) statement;
                String value = lowerExpression(writeStatement.expression, ir, temps);
                ir.add("WRITE " + value);
            }
        }

        return ir;
    }

    private static class TempGenerator {
        private int counter = 1;

        public String nextTemp() {
            return "t" + counter++;
        }
    }

    private String lowerExpression(AST.Expression expression, List<String> ir, TempGenerator temps) {
        if (expression instanceof AST.IntegerExpression) {
            AST.IntegerExpression integerExpression = (AST.IntegerExpression) expression;
            return String.valueOf(integerExpression.value);
        }
        if (expression instanceof AST.VariableExpression) {
            AST.VariableExpression variableExpression = (AST.VariableExpression) expression;
            return variableExpression.name;
        }
        if (expression instanceof AST.BinaryExpression) {
            AST.BinaryExpression binaryExpression = (AST.BinaryExpression) expression;
            String left = lowerExpression(binaryExpression.left, ir, temps);
            String right = lowerExpression(binaryExpression.right, ir, temps);
            String tempName = temps.nextTemp();
            ir.add(tempName + " = " + left + " " + binaryExpression.operator + " " + right);
            return tempName;
        }
        throw new IllegalArgumentException("Unsupported expression node");
    }

    private List<String> generateTargetCode(List<String> irLines) {
        List<String> code = new ArrayList<>();
        code.add("; Target pseudo-assembly output");
        for (String irLine : irLines) {
            if (irLine.startsWith("INPUT ")) {
                String variable = irLine.substring("INPUT ".length());
                code.add("READ " + variable);
            } else if (irLine.startsWith("WRITE ")) {
                String expression = irLine.substring("WRITE ".length());
                code.add("PRINT " + expression);
            } else if (irLine.contains(" = ")) {
                String[] parts = irLine.split(" = ", 2);
                String lhs = parts[0].trim();
                String rhs = parts[1].trim();
                Matcher matcher = Pattern.compile("(\\w+)\\s*([+\-*/])\\s*(\\w+)").matcher(rhs);
                if (matcher.matches()) {
                    String left = matcher.group(1);
                    String operator = matcher.group(2);
                    String right = matcher.group(3);
                    code.add("LOAD " + left);
                    if ("+".equals(operator)) {
                        code.add("ADD " + right);
                    } else if ("-".equals(operator)) {
                        code.add("SUB " + right);
                    } else if ("*".equals(operator)) {
                        code.add("MUL " + right);
                    } else if ("/".equals(operator)) {
                        code.add("DIV " + right);
                    } else {
                        code.add("NOP");
                    }
                    code.add("STORE " + lhs);
                } else {
                    code.add("MOV " + lhs + ", " + rhs);
                }
            } else {
                code.add("; Unrecognized IR: " + irLine);
            }
        }
        return code;
    }
}
