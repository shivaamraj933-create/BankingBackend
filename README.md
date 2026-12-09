# LedgerFlow
I built a transaction-safe banking backend using Spring Boot and MySQL, based on a double-entry ledger system. Instead of directly storing balances, I maintain immutable debit and credit entries for each transaction, ensuring auditability and correctness.
I implemented idempotent transaction handling to prevent duplicate payments and used ACID transactions to guarantee atomicity, so transfers either fully succeed or fail without inconsistency.

## Tech-stack

- Spring Boot
- Spring Data JPA
- MySQL
- Spring Security