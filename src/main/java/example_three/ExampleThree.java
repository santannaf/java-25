package example_three;

import static java.lang.ScopedValue.where;

public class ExampleThree {
    private static final ScopedValue<String> X = ScopedValue.newInstance();

    void main() {
        where(X, "hello").run(this::bar);
    }

    void bar() {
        IO.println(X.get()); // prints hello
        where(X, "goodbye").run(this::baz);
        IO.println(X.get()); // prints hello
    }

    void baz() {
        IO.println(X.get()); // prints goodbye
    }
}
