# Raport de Comparatie - Lab 3 (JDBC vs JPA/Hibernate)

## 1. Code Comparison

### AccountRepository.insert(...)

**Old JDBC (`oldrepo/AccountRepository.java`)**
```java
public void insert(Account account) throws SQLException {
    String sql = "INSERT INTO accounts(bank_id, iban, owner_name, balance, currency) VALUES(?, ?, ?, ?, ?)";

    try (Connection connection = databaseManager.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {
        fillStatement(statement, account);
        statement.executeUpdate();
    }
}
```

**New JPA/Hibernate (`repo/AccountRepository.java`)**
```java
@Override
public void insert(Account account){
    try(EntityManager em=emf.createEntityManager()){
        em.getTransaction().begin();
        em.persist(account);
        em.getTransaction().commit();
    }
}
```

**Interpretation:**
- JDBC version manually defines SQL, binds parameters, handles nullable `balance`, and executes update.
- JPA version delegates SQL generation and mapping to Hibernate, reducing repetitive persistence code.

---

### AccountRepository.findByBankId(...)

**Old JDBC (`oldrepo/AccountRepository.java`)**
```java
public List<Account> findByBankId(int bankId) throws SQLException {
    String sql = "SELECT id, bank_id, iban, owner_name, balance, currency FROM accounts WHERE bank_id = ? ORDER BY id";
    List<Account> result = new ArrayList<>();

    try (Connection connection = databaseManager.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {
        statement.setInt(1, bankId);

        try (ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                result.add(mapAccount(rs));
            }
        }
    }

    return result;
}
```

**New JPA/Hibernate (`repo/AccountRepository.java`)**
```java
@Override
public List<Account> findByBankId(int bankId) {
    try(EntityManager em=emf.createEntityManager()){
        return em.createQuery(
                "SELECT a FROM Account a WHERE a.bank.id=:bankId ORDER BY a.id",
                Account.class)
            .setParameter("bankId", bankId)
            .getResultList();
    }
}
```

**Interpretation:**
- JDBC explicitly maps each row via `ResultSet` and `mapAccount(...)`.
- JPA uses JPQL over entity relationships (`a.bank.id`), eliminating row-by-row manual object hydration.

---

## 2. Code Line Reductions (Before vs After Migration)


| Repository Class | Before  | After  | Lines Removed | Reduction |
|---|---:|---:|--------------:|---:|
| `AccountRepository.java` | 125 | 83 |            42 | 33.60% |
| `BankRepository.java` | 40 | 23 |            17 | 42.50% |
| **Total** | **165** | **106** |        **59** | **35.76%** |

**Boilerplate removed:** ~35.76% across two repositories.

Main removed categories:
- repeated `Connection` / `PreparedStatement` / `ResultSet` lifecycle code;
- manual parameter binding and null handling;
- manual row-to-object mapping code.

---

## 3. Performance Results (HikariCP vs JDBC)

`ConnectionPoolTester` compares 100 connection acquisitions in two modes:
- JDBC (`DriverManager.getConnection(...); close();` in loop);
- pooled Hikari (`dataSource.getConnection(); close();` in loop).

Pooled mode is significantly faster:
- **JDBC sets up each iteration**: authentication, socket/session setup, and protocol handshake happen repeatedly.
- **HikariCP reuses open physical connections**: `close()` returns the connection to the pool instead of closing actual network connections.
- **Small pool efficiency**: with `hibernate.hikari.maximumPoolSize=10`, short acquire/release cycles avoid frequent new connection creation.
- **Pool timeout protects responsiveness**: Setting `connectionTimeout` in config file prevents the app from hanging. If all connections are busy, it fails fast instead of waiting indefinitely.

---

## 4. ORM Pros and Cons

### Advantages
1. **Reduced persistence boilerplate**: Repositories are shorter and easier to maintain.
2. **Type-safe query results and object-centric model**: JPQL returns mapped entities (`Account.class`, `Bank.class`), reducing manual mapping mistakes. ( with JDBC you could accidentally map to wrong types or miss fields).
3. **Automatic relationship mapping**: Entity associations (`Account`, `Bank`, `AccountHolder`, `Holder`) model domain relationships directly and improve readability.

### Disadvantages
1. **Initial configuration and overhead**: Requires understanding JPA lifecycle, transaction boundaries, annotations, and provider-specific behavior. ( such as knowing that hibernate and jpa dont share password access, and how to work around it. HORRIBLE if you ask me).
2. **Risk of N+1 problem with lazy associations**: If not careful, you can trigger multiple queries when accessing related entities with lazy loading. ( can be fixed with eager fetching but requires careful design).

---

## 5. Migration Challenges

### A) Mapping `account_holders` many-to-many with extra `role_name`

Challenge:
- The join table is not a simple many-to-many because it stores extra data (`role_name`).

Solution implemented:
- Introduced explicit join entity `AccountHolder`.
- Used `@Embeddable` composite key in `AccountHolderId` (`account_id`, `holder_id`).
- Wired identifiers with `@EmbeddedId` + `@MapsId("accountId")` / `@MapsId("holderId")`.
- Kept `role_name` as regular column in `AccountHolder`.
### B) Accessing hibernate config from JPA

Challenge:
- Runtime diagnostics required raw DB connection settings for `ConnectionPoolTester`.
- Standard JPA APIs do not directly expose a simple password getter in a portable way.

Solution implemented in `JpaUtil`:
- Unwrapped `EntityManagerFactory` to `SessionFactoryImplementor`.
- Accessed Hibernate `ServiceRegistry` and `ConfigurationService`.
- Returned configuration map through `getJpaProperties()`, then used by tester:
  - `jakarta.persistence.jdbc.url`
  - `jakarta.persistence.jdbc.user`
  - `jakarta.persistence.jdbc.password`

---