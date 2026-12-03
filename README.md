# English Platform

Spring Boot server with an H2 database (JDBC + JdbcTemplate) and HTML/JavaScript client for the English teacher platform.

Run: `mvn spring-boot:run`

- Page: http://localhost:8080/
- H2 console: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:file:./database/englishPlatform`, user `sa`, empty password)
- /users, /materials, /homeworks: GET, GET /{id}, POST, PUT /{id}, DELETE /{id}

## Web UI

Single page app (`static/index.html`, `css/style.css`, `js/app.js`) with three tabs: materials, homeworks, users.

## PDF upload

- `POST /files` - multipart field `file`, only real PDF files (extension + `%PDF-` signature), up to 20 MB. Returns `{"fileUrl": "/files/<name>.pdf", ...}`.
- `GET /files/{name}` - shows the PDF in the browser, `?download=true` downloads it.
- Files are stored in `./uploads` (`app.upload-dir`). A PDF is deleted together with its material.
