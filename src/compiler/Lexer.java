package compiler;

import java.util.ArrayList;
import java.util.List;

public class Lexer {
    private final String input;
    private final List<Token> tokens = new ArrayList<>();
    private int pos;
    private int line = 1;
    private int column = 1;

    public Lexer(String input) {
        this.input = input;
    }

    public List<Token> tokenize() {
        while (!isAtEnd()) {
            skipWhitespace();
            if (isAtEnd()) {
                break;
            }
            int startColumn = column;
            char current = peek();

            switch (current) {
                case '+': addToken(TokenType.PLUS, "+"); advance(); break;
                case '-': addToken(TokenType.MINUS, "-"); advance(); break;
                case '*': addToken(TokenType.STAR, "*"); advance(); break;
                case '/': addToken(TokenType.SLASH, "/"); advance(); break;
                case '=': addToken(TokenType.EQUAL, "="); advance(); break;
                case ',': addToken(TokenType.COMMA, ","); advance(); break;
                default:
                    if (Character.isLetter(current)) {
                        lexIdentifierOrKeyword(startColumn);
                    } else if (Character.isDigit(current)) {
                        lexNumber(startColumn);
                    } else {
                        advance();
                    }
                    break;
            }
        }

        tokens.add(new Token(TokenType.EOF, "", line, column));
        return tokens;
    }

    private void lexIdentifierOrKeyword(int startColumn) {
        int start = pos;
        while (!isAtEnd() && (Character.isLetterOrDigit(peek()))) {
            advance();
        }
        String text = input.substring(start, pos).toUpperCase();
        TokenType type;

        switch (text) {
            case "BEGIN": type = TokenType.BEGIN; break;
            case "END": type = TokenType.END; break;
            case "INTEGER": type = TokenType.INTEGER; break;
            case "LET": type = TokenType.LET; break;
            case "INPUT": type = TokenType.INPUT; break;
            case "WRITE": type = TokenType.WRITE; break;
            default: type = TokenType.IDENTIFIER; break;
        }

        String lexeme = input.substring(start, pos);
        addToken(type, lexeme, line, startColumn);
    }

    private void lexNumber(int startColumn) {
        int start = pos;
        while (!isAtEnd() && Character.isDigit(peek())) {
            advance();
        }
        String lexeme = input.substring(start, pos);
        addToken(TokenType.NUMBER, lexeme, line, startColumn);
    }

    private void skipWhitespace() {
        while (!isAtEnd()) {
            char current = peek();
            if (current == ' ' || current == '\t' || current == '\r') {
                advance();
            } else if (current == '\n') {
                advance();
                line++;
                column = 1;
            } else {
                break;
            }
        }
    }

    private char peek() {
        return input.charAt(pos);
    }

    private void advance() {
        pos++;
        column++;
    }

    private boolean isAtEnd() {
        return pos >= input.length();
    }

    private void addToken(TokenType type, String text) {
        addToken(type, text, line, column);
    }

    private void addToken(TokenType type, String text, int line, int column) {
        tokens.add(new Token(type, text, line, column));
    }
}
