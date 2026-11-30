# Semochko_Lab9

Spring Boot server with an H2 database (JDBC + JdbcTemplate) and HTML/JavaScript client for the English teacher platform.

Run: `mvn spring-boot:run`

- Page: http://localhost:8080/
- H2 console: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:file:./database/englishPlatform`, user `sa`, empty password)
- /users, /materials, /homeworks: GET, GET /{id}, POST, PUT /{id}, DELETE /{id}
