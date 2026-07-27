package craftinginterpreters.jlox;

import java.util.HashMap;
import java.util.Map;

class Environment {
    final Environment enclosing;
    private final Map<String, Object> values = new HashMap<>();

    // Constructor for the global scope environment.
    Environment() {
        enclosing = null;
    }

    // Constructor for any local environment defining it's parent environment.
    Environment(Environment enclosing) {
        this.enclosing = enclosing;
    }

    // Defines a variable and adds it to the environment.
    void define(String name, Object value) {
        values.put(name, value);
    }

    Environment ancestor(int distance) {
        Environment environment = this;
        for (int i = 0; i < distance; i++) {
            environment = environment.enclosing;
        }

        return environment;
    }

    // Returns a variable at the scope that it was bound to when first resolved
    Object getAt(int distance, String name) {
        return ancestor(distance).values.get(name);
    }

    void assignAt(int distance, Token name, Object value) {
        ancestor(distance).values.put(name.lexeme, value);
    }


    // Retrieves the values of the given variable.
    Object get(Token name) {
        if (values.containsKey(name.lexeme)) {
            if (values.get(name.lexeme) == null) {
                throw new RuntimeError(name, "Variable '" + name.lexeme + "' has not been assigned a value.");
            }
            return values.get(name.lexeme);
        }

        // Sends the variable call up to the parent environment if not found in the current environment.
        if (enclosing != null) {
            return enclosing.get(name);
        }

        throw new RuntimeError(name,
            "Undefined variable '" + name.lexeme + "'.");
    }

    // Stores a declared variable in the environment.
    void assign(Token name, Object value) {
        if (values.containsKey(name.lexeme)) {
            values.put(name.lexeme, value);
            return;
        }

        if (enclosing != null) {
            enclosing.assign(name, value);
            return;
        }

        throw new RuntimeError(name, "Undefined variable '" + name.lexeme + "'.");
    }

}
