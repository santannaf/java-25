package example_four;

public final class JdbcCustomerRepository implements CustomerRepository {

    private static final JdbcCustomerRepository INSTANCE = new JdbcCustomerRepository();

    private JdbcCustomerRepository() {
    }

    public static JdbcCustomerRepository getInstance() { return INSTANCE; }

    @Override
    public Customer findById(String id) {
        var ctx = RequestContextHolder.CTX.get(); // seguro dentro do escopo
        // usa ctx.tenant para montar schema/consulta, headers, etc.
        return query(id, ctx.tenant());
    }

    private Customer query(String id, String tenant) {
        IO.println("Querying for customer " + id + " in tenant " + tenant);
        return new Customer(id, "Alice");
    }
}
