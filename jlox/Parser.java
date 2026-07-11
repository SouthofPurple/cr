package craftinginterpreters.jlox;

import java.util.List; 

import static craftinginterpreters.jlox.TokenType.*;


class Parser {

    /*
    This subclass allows us to deal with syntax errors found while parsing the Lox source file.
    We want to avoid ending parsing immediately after discovering an error so that our user can implement several
    fixes before checking for errors again. In this file, we create a system to find the next "proper" syntax in the file
    through synchronization. There we can continue to parse the file to look for more potential syntax errors.
    */
    private static class ParseError extends RuntimeException {

    }

    private final List<Token> tokens;
    private int current = 0;


    // Constructor for the Lox parser. Parameters: lexed List of tokens from Lox source file.
    Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    // Method that begins parsing the source file
    Expr parse() {
        try {
            return expression();
        } catch (ParseError error) {
            return null;
        }
    }

    /*
    Below are the different types of operators that need to be parsed in order from least to highest precedence, or:
    Comma, Conditional, Expression, Equality, Comparison, Term, Factor, Unary, Primary.
    Each calls the one below it in a recursive fashion to parse the whole file.
    */

    private Expr comma() {
        Expr expr = conditional();

        while (match(COMMA)) {
            expr = conditional();
        }
        
        return expr;
    }

    private Expr conditional() {
        Expr expr = expression();

        if (match(QUESTION)) {
            Token operatorCond = previous();
            Expr ifTrue = expression();
            Token operatorIfElse = consume(COLON, "Expect ':' following expression.");
            Expr ifFalse = expression();
            expr = new Expr.Ternary(expr, operatorCond, ifTrue, operatorIfElse, ifFalse);
        }
        
        return expr;
    }

    private Expr expression() {
        return equality();
    }

    private Expr equality() {
        Expr expr = comparison();

        while (match(BANG_EQUAL, EQUAL_EQUAL)) {
            Token operator = previous();
            Expr right = comparison();
            expr = new Expr.Binary(expr, operator, right);
        }

        return expr;
    }

    private Expr comparison() {
        Expr expr = term();

        while(match(GREATER, GREATER_EQUAL, LESS, LESS_EQUAL)) {
            Token operator = previous();
            Expr right = term();
            expr = new Expr.Binary(expr, operator, right);
        }

        return expr;
    }

    private Expr term() {
        Expr expr = factor();
        
        while(match(PLUS, MINUS)) {
            Token operator = previous();
            Expr right = factor();
            expr = new Expr.Binary(expr, operator, right);
        }

        return expr;
    }

    private Expr factor() {
        Expr expr = unary();

        while(match(STAR, SLASH)) {
            Token operator = previous();
            Expr right = unary();
            expr = new Expr.Binary(expr, operator, right);
        }

        return expr;
    }
    
    private Expr unary() {
        Expr expr;

        if (match(MINUS, BANG)) {
            Token operator = previous();
            Expr right = unary();
            expr = new Expr.Unary(operator, right);
        } else { expr = primary(); }

        return expr;
    }

    private Expr primary() {
        if (match(FALSE)) return new Expr.Literal(false);
        if (match(TRUE)) return new Expr.Literal(true);
        if (match(NIL)) return new Expr.Literal(null);

        if (match(NUMBER, STRING)) {
            return new Expr.Literal(previous().literal);
        }

        if (match(LEFT_PAREN)) {
            Expr expr = comma();
            consume(RIGHT_PAREN, "Expect ')' after expression.");
            return new Expr.Grouping(expr);
        }

        throw error(peek(), "Expect expression.");
    }



    /*
    Below are the helper methods that move through the lexed Token List to allow the file to be parsed.
    */
    private boolean match(TokenType... types) {
        for (TokenType type : types) {
            if (check(type)) {
                advance();
                return true;
            }
        }
        return false;
    }

    private Token consume(TokenType type, String message) {
        if (check(type)) {
            return advance();
        }

        throw error(peek(), message);
    }

    private boolean check(TokenType type) {
        if (isAtEnd()) return false;
        return peek().type == type;
    }

    private Token advance() {
        if (!isAtEnd()) current++;
        return previous();
    }

    private boolean isAtEnd() {
        return peek().type == EOF;
    }

    private Token peek() {
        return tokens.get(current);
    }

    private Token previous() {
        return tokens.get(current - 1);
    }

    /*
    The following methods help with syntax error detection and correction.
    */
    private ParseError error(Token token, String message) {
        Lox.error(token, message);
        return new ParseError();
    }

    private void synchronize() {
        advance();

        while(!isAtEnd()) {
            if (previous().type == SEMICOLON) return;

            switch(peek().type) {
                case CLASS:
                case FUN:
                case VAR:
                case FOR:
                case IF:
                case WHILE:
                case PRINT:
                case RETURN:
                    return;
            }

            advance();
        }
    }


}
