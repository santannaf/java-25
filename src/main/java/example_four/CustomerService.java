package example_four;

public final class CustomerService {
    private static final CustomerService INSTANCE = new CustomerService();

    private final CustomerRepository repo;

    private CustomerService() {
        this.repo = JdbcCustomerRepository.getInstance();
    }

    public static CustomerService getInstance() { return INSTANCE; }

    public Customer get(String id, RequestContext ctx) {
        return ScopedValue.where(RequestContextHolder.CTX, ctx).call(() -> repo.findById(id));
    }
}
