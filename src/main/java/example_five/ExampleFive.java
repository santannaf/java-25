package example_five;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.concurrent.StructuredTaskScope;

record RequestContext(String traceId, String tenant, String userId, boolean impersonated) {
    RequestContext impersonate(String newUser) {
        return new RequestContext(traceId, tenant, newUser, true);
    }
}

public class ExampleFive {
    static final ScopedValue<RequestContext> CTX = ScopedValue.newInstance();

    static void main() {
        var ctx = new RequestContext("tr-" + Instant.now().toEpochMilli(), "acme", "user-42", false);

        ScopedValue.where(CTX, ctx).run(() -> {

            try (var scope = StructuredTaskScope.open(StructuredTaskScope.Joiner.<String>allSuccessfulOrThrow(),
                    cf -> cf.withThreadFactory(Thread.ofVirtual().name("virtual-", 1).factory())
                            .withTimeout(Duration.ofMillis(200)))) {

                var profile = scope.fork(ExampleFive::fetchProfile);
                var score = scope.fork(ExampleFive::fetchScore);

                // rebind (sombreamento) apenas dentro desta tarefa
                var offers = scope.fork(() ->
                        ScopedValue.where(CTX, CTX.get().impersonate("backoffice-ops"))
                                .call(ExampleFive::fetchOffersForOps)
                );

                scope.join();

                System.out.printf("""
                                tenant=%s trace=%s
                                profile=%s
                                score=%s
                                offers=%s
                                """, CTX.get().tenant(), CTX.get().traceId(),
                        profile.get(), score.get(), offers.get());
            } catch (Exception e) {
                IO.println("Interrupted while waiting for profile " + e.getMessage());
                throw new RuntimeException(e);
            }
        });
    }

    static String fetchProfile() throws InterruptedException {
        IO.println(LocalDateTime.now() + " - Fetching profile at thread: " + Thread.currentThread().getName());
        Thread.sleep(120);
        var c = CTX.get();
        return "Profile{userId=%s, tenant=%s}".formatted(c.userId(), c.tenant());
    }

    static String fetchScore() throws InterruptedException {
        IO.println(LocalDateTime.now() + " - Fetching score at thread: " + Thread.currentThread().getName());
        Thread.sleep(90);
        var c = CTX.get();
        return "CreditScore{userId=%s, score=782}".formatted(c.userId());
    }

    static String fetchOffersForOps() throws InterruptedException {
        IO.println(LocalDateTime.now() + " - Fetching offers for ops at thread: " + Thread.currentThread().getName());
        Thread.sleep(80);
        var c = CTX.get();
        return "Offers{visibleTo=%s, impersonated=%s}".formatted(c.userId(), c.impersonated());
    }
}
