package example_two;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static java.lang.ScopedValue.where;

public class ExampleTwo {

    static final ScopedValue<String> USER = ScopedValue.newInstance();

    static void main() {
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            executor.submit(() -> where(USER, "Alice").run(() -> {
                IO.println("Thread: " + Thread.currentThread());
                IO.println("User: " + USER.get());
            }));

            executor.submit(() -> where(USER, "Bob").run(() -> {
                IO.println("Thread: " + Thread.currentThread());
                IO.println("User: " + USER.get());
            }));

            Thread.sleep(200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
