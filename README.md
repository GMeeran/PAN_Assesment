# PAN Backend — Run & Test

Spring Boot on **8083**, H2 file DB at `./data/cardsdb`, H2 console enabled.

## Prereqs
- Java 21
- Maven 3.9+

## Config (already set)
```properties
spring.datasource.url=jdbc:h2:file:./data/cardsdb
server.port=8083
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
crypto.master-key=Ye0x5lLoAxzD9yvbeCgn*******SmrnU4K+4dJ1eh8k=



H2 Console

Open: http://localhost:8083/h2-console

JDBC URL: jdbc:h2:file:./data/cardsdb

User: sa | Password: (blank)


API (use Luhn-valid PANs like 4111111111111111, 5555555555554444)

Create

curl -s -X POST http://localhost:8083/api/cards \
  -H "Content-Type: application/json" \
  -d '{"cardholderName":"Alice","pan":"4111111111111111"}'


Search by full PAN

curl -s "http://localhost:8083/api/cards/search?pan=4111111111111111"


Search by last 4

curl -s "http://localhost:8083/api/cards/search?last4=1111"


Responses include: id, cardholderName, maskedPan, createdAt
(plaintext pan is never returned)