package compiler.ast;

import java.util.ArrayList;
import java.util.List;

public class AST {
    public static class Program {
        public final List<String> declarations;
        public final List<Statement> statements;

        public Program(List<String> declarations, List<Statement> statements) {
            this.declarations = new ArrayList<>(declarations);
            this.statements = new ArrayList<>(statements);
        }

        public String toTreeString() {
            StringBuilder builder = new StringBuilder();
            builder.append("Program\n");
            if (!declarations.isEmpty()) {
                builder.append("  Declarations:\n");
                for (String name : declarations) {
                    builder.append("    - ").append(name).append("\n");
                }
            }
            builder.append("  Statements:\n");
            for (Statement statement : statements) {
                builder.append(statement.toTreeString("    "));
            }
            return builder.toString();
        }
    }

    public abstract static class Statement {
        public abstract String toTreeString(String indent);
    }

    public static class Assignment extends Statement {
        public final String variable;
        public final Expression expression;

        public Assignment(String variable, Expression expression) {
            this.variable = variable;
            this.expression = expression;
        }

        @Override
        public String toTreeString(String indent) {
            return indent + "Assignment(" + variable + ")\n" + expression.toTreeString(indent + "  ");
        }
    }

    public static class InputStatement extends Statement {
        public final String variable;

        public InputStatement(String variable) {
            this.variable = variable;
        }

        @Override
        public String toTreeString(String indent) {
            return indent + "Input(" + variable + ")\n";
        }
    }

    public static class WriteStatement extends Statement {
        public final Expression expression;

        public WriteStatement(Expression expression) {
            this.expression = expression;
        }

        @Override
        public String toTreeString(String indent) {
            return indent + "Write\n" + expression.toTreeString(indent + "  ");
        }
    }

    public abstract static class Expression {
        public abstract String toTreeString(String indent);
    }

    public static class BinaryExpression extends Expression {
        public final Expression left;
        public final String operator;
        public final Expression right;

        public BinaryExpression(Expression left, String operator, Expression right) {
            this.left = left;
            this.operator = operator;
            this.right = right;
        }

        @Override
        public String toTreeString(String indent) {
            return indent + "BinaryExpression(" + operator + ")\n"
                    + left.toTreeString(indent + "  ")
                    + right.toTreeString(indent + "  ");
        }
    }

    public static class VariableExpression extends Expression {
        public final String name;

        public VariableExpression(String name) {
            this.name = name;
        }

        @Override
        public String toTreeString(String indent) {
            return indent + "Variable(" + name + ")\n";
        }
    }

    public static class IntegerExpression extends Expression {
        public final int value;

        public IntegerExpression(int value) {
            this.value = value;
        }

        @Override
        public String toTreeString(String indent) {
            return indent + "Integer(" + value + ")\n";
        }
    }
}
