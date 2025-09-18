package example_four;

import java.time.Instant;

public class ExampleFour {
    static void main() {
        var baseCtx = new RequestContext("trace-" + Instant.now().toEpochMilli(), "acme");
        var result = CustomerService.getInstance().get("something_id", baseCtx);
        IO.println("Result: " + result);
    }
}
