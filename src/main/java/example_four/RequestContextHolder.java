package example_four;

public final class RequestContextHolder {
    public static final ScopedValue<RequestContext> CTX = ScopedValue.newInstance();

    private RequestContextHolder() {
    }
}
