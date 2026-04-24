package compiler;

import java.util.ArrayList;
import java.util.List;

import compiler.ast.AST;

public class Parser {
    private final List<Token> tokens;
    private int position;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    public AST.Program parseProgram() {
        expect(TokenType.BEGIN, "Program must start with BEGIN");
        List<String> declarations = new ArrayList<>();

        while (match(TokenType.INTEGER)) {
            declarations.addAll(parseDeclarationList());
        }

        List<AST.Statement> statements = new ArrayList<>();
        while (!check(TokenType.END) && !check(TokenType.EOF)) {
            statements.add(parseStatement());
        }

        expect(TokenType.END, "Program must end with END");
        return new AST.Program(declarations, statements);
    }

    private List<String> parseDeclarationList() {
        List<String> names = new ArrayList<>();
        names.add(expect(TokenType.IDENTIFIER, "Expected variable name after INTEGER").text);
        while (match(TokenType.COMMA)) {
            names.add(expect(TokenType.IDENTIFIER, "Expected variable name after comma").text);
        }
        return names;
    }

    private AST.Statement parseStatement() {
        if (match(TokenType.LET)) {
            String variable = expect(TokenType.IDENTIFIER, "Expected variable name after LET").text;
            expect(TokenType.EQUAL, "Expected '=' after variable");
            AST.Expression expression = parseExpression();
            return new AST.Assignment(variable, expression);
        }

        if (match(TokenType.INPUT)) {
            String variable = expect(TokenType.IDENTIFIER, "Expected variable name after INPUT").text;
            return new AST.InputStatement(variable);
        }

        if (match(TokenType.WRITE)) {
            AST.Expression expression = parseExpression();
            return new AST.WriteStatement(expression);
        }

        if (check(TokenType.IDENTIFIER) && lookAhead(1).type == TokenType.EQUAL) {
            String variable = advance().text;
            advance(); // consume '='
            AST.Expression expression = parseExpression();
            return new AST.Assignment(variable, expression);
        }

        throw error(peek(), "Unrecognized statement");
    }

    private AST.Expression parseExpression() {
        AST.Expression expression = parseTerm();
        while (match(TokenType.PLUS, TokenType.MINUS)) {
            String operator = previous().text;
            AST.Expression right = parseTerm();
            expression = new AST.BinaryExpression(expression, operator, right);
        }
        return expression;
    }

    private AST.Expression parseTerm() {
        AST.Expression expression = parseFactor();
        while (match(TokenType.STAR, TokenType.SLASH)) {
            String operator = previous().text;
            AST.Expression right = parseFactor();
            expression = new AST.BinaryExpression(expression, operator, right);
        }
        return expression;
    }

    private AST.Expression parseFactor() {
        if (match(TokenType.NUMBER)) {
            return new AST.IntegerExpression(Integer.parseInt(previous().text));
        }

        if (match(TokenType.IDENTIFIER)) {
            return new AST.VariableExpression(previous().text);
        }

        throw error(peek(), "Expected number or identifier in expression");
    }

    private Token lookAhead(int offset) {
        int target = position + offset;
        if (target >= tokens.size()) {
            return tokens.get(tokens.size() - 1);
        }
        return tokens.get(target);
    }

    private boolean match(TokenType... types) {
        for (TokenType type : types) {
            if (check(type)) {
                advance();
                return true;
            }
        }
        return false;
    }

    private Token expect(TokenType type, String message) {
        if (check(type)) {
            return advance();
        }
        throw error(peek(), message);
    }

    private boolean check(TokenType type) {
        if (isAtEnd()) {
            return false;
        }
        return peek().type == type;
    }

    private Token advance() {
        if (!isAtEnd()) {
            position++;
        }
        return previous();
    }

    private boolean isAtEnd() {
        return peek().type == TokenType.EOF;
    }

    private Token peek() {
        return tokens.get(position);
    }

    private Token previous() {
        return tokens.get(position - 1);
    }

    private ParserException error(Token token, String message) {
        return new ParserException("Parse error at " + token.line + ":" + token.column + " - " + message + " ('" + token.text + "')");
    }

    public static class ParserException extends RuntimeException {
        public ParserException(String message) {
            super(message);
        }
    }
}
