package craftinginterpreters.jlox;

import java.util.List;

abstract class Expr{
    interface Visitor<R> {
        R visitBinaryExpr(Binary expr);
        R visitGroupingExpr(Grouping expr);
        R visitLiteralExpr(Literal expr);
        R visitUnaryExpr(Unary expr);
        R visitTernaryExpr(Ternary expr);
    }
    static class Binary extends Expr{
        Binary(Expr left, Token operator, Expr right) {
            this.left = left;
            this.operator = operator;
            this.right = right;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
        return visitor.visitBinaryExpr(this);
        }

        final Expr left;
        final Token operator;
        final Expr right;
    }
    static class Grouping extends Expr{
        Grouping(Expr expression) {
            this.expression = expression;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
        return visitor.visitGroupingExpr(this);
        }

        final Expr expression;
    }
    static class Literal extends Expr{
        Literal(Object value) {
            this.value = value;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
        return visitor.visitLiteralExpr(this);
        }

        final Object value;
    }
    static class Unary extends Expr{
        Unary(Token operator, Expr right) {
            this.operator = operator;
            this.right = right;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
        return visitor.visitUnaryExpr(this);
        }

        final Token operator;
        final Expr right;
    }
    static class Ternary extends Expr{
        Ternary(Expr condition, Token operatorCond, Expr ifTrue, Token operatorIfElse, Expr ifFalse) {
            this.condition = condition;
            this.operatorCond = operatorCond;
            this.ifTrue = ifTrue;
            this.operatorIfElse = operatorIfElse;
            this.ifFalse = ifFalse;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
        return visitor.visitTernaryExpr(this);
        }

        final Expr condition;
        final Token operatorCond;
        final Expr ifTrue;
        final Token operatorIfElse;
        final Expr ifFalse;
    }

    abstract <R> R accept(Visitor<R> visitor);
}
