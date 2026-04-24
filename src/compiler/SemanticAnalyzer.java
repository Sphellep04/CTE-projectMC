package compiler;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import compiler.ast.AST;

public class SemanticAnalyzer {
    public List<String> analyze(AST.Program program) {
        List<String> errors = new ArrayList<>();
        Set<String> symbols = new HashSet<>();

        for (String declaration : program.declarations) {
            if (!symbols.add(declaration)) {
                errors.add("Semantic Error: Duplicate declaration for variable '" + declaration + "'");
            }
        }

        for (AST.Statement statement : program.statements) {
            if (statement instanceof AST.Assignment) {
                AST.Assignment assignment = (AST.Assignment) statement;
                if (!symbols.contains(assignment.variable)) {
                    errors.add("Semantic Error: Undeclared variable in assignment -> " + assignment.variable);
                }
                analyzeExpression(assignment.expression, symbols, errors);
            } else if (statement instanceof AST.InputStatement) {
                AST.InputStatement inputStatement = (AST.InputStatement) statement;
                if (!symbols.contains(inputStatement.variable)) {
                    errors.add("Semantic Error: Undeclared variable in input -> " + inputStatement.variable);
                }
            } else if (statement instanceof AST.WriteStatement) {
                AST.WriteStatement writeStatement = (AST.WriteStatement) statement;
                analyzeExpression(writeStatement.expression, symbols, errors);
            }
        }

        return errors;
    }

    private void analyzeExpression(AST.Expression expression, Set<String> symbols, List<String> errors) {
        if (expression instanceof AST.VariableExpression) {
            AST.VariableExpression variableExpression = (AST.VariableExpression) expression;
            if (!symbols.contains(variableExpression.name)) {
                errors.add("Semantic Error: Undeclared variable used -> " + variableExpression.name);
            }
        } else if (expression instanceof AST.BinaryExpression) {
            AST.BinaryExpression binaryExpression = (AST.BinaryExpression) expression;
            analyzeExpression(binaryExpression.left, symbols, errors);
            analyzeExpression(binaryExpression.right, symbols, errors);
        }
    }
}
