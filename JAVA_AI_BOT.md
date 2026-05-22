# Workshop: Java AI Chatbot REST API

---

## Introduction

### Background

This workshop builds a Java REST API that forwards user messages to an AI model
and returns the response. It covers core Java concepts — POJOs, inner classes,
interfaces, inheritance, JDBC, JSON parsing, and HTTP authentication — all in
the context of a real running service.

The finished server exposes two endpoints:

| Endpoint | Method | Description |
|---|---|---|
| `/` | GET | Health check — confirms the server is running |
| `/chatbot` | POST | Accepts a JSON message, calls the xAI API, returns the reply |

The `/chatbot` endpoint is protected with HTTP Basic Auth backed by an
Apache Derby in-memory database.

### Project Structure

```
src/main/java/bytegrammer/javaaibot/
├── Application.java                  ← entry point, server setup
├── DatabaseVerifier.java             ← custom auth verifier
├── data/
│   ├── ClientRequest.java            ← incoming request body
│   ├── ClientResponse.java           ← outgoing response body
│   ├── ApiRequest.java               ← payload sent to xAI
│   └── ApiResponse.java              ← payload received from xAI
└── handler/
    ├── MainPageHandler.java          ← handles GET /
    └── ChatbotHandler.java           ← handles POST /chatbot
```

### Running the Final Server

**1. Set required environment variables**

Both IDEs let you set environment variables in the run configuration:

- **Eclipse:** right-click `Application.java` → *Run As → Run Configurations…*
  → select your configuration → *Environment* tab → *Add* →
  add `API_KEY` and `DB_INIT_SCRIPT`.
- **IntelliJ:** right-click `Application.java` → *More Run/Debug →
  Modify Run Configuration…* → *Environment variables* field →
  add `API_KEY=your_key;DB_INIT_SCRIPT=/path/to/init.sql`.

**2. Run the application**

- **Eclipse:** right-click `Application.java` → *Run As → Java Application*.
- **IntelliJ:** right-click `Application.java` → *Run 'Application.main()'*,
  or click the green ▶ button next to the `main` method in the editor.

**3. Test with curl**

```bash
curl -u admin:secret -X POST http://localhost:8081/chatbot \
  -H "Content-Type: application/json" \
  -d '{"request": "What is Java?", "impersonate": "Yoda"}'
```

---

## Maven Setup

Maven is a build tool for Java. It downloads dependencies from the internet,
compiles your code, runs tests, and packages everything into a JAR file — all
from one command. The entire configuration lives in `pom.xml` at the root of
your project.

### Prerequisites

A JDK 21 installation is all you need. Both Eclipse and IntelliJ bundle Maven,
so no separate installation is required.

### Creating a new Maven project

**Eclipse (M2Eclipse built in)**

1. *File → New → Maven Project*
2. Check *Create a simple project* (skip archetype selection) or pick
   `maven-archetype-quickstart` from the list.
3. Fill in *Group Id* (`bytegrammer`), *Artifact Id* (`javaaibot`), *Version*
   (`0.0.1-SNAPSHOT`), then click *Finish*.
4. Eclipse automatically imports the project and downloads dependencies whenever
   you save `pom.xml`.

**IntelliJ IDEA**

1. *File → New → Project*, select *Maven Archetype* on the left.
2. Set *Name* (`javaaibot`), *GroupId* (`bytegrammer`), choose JDK 21.
3. Pick `maven-archetype-quickstart` as the archetype, then click *Create*.
4. IntelliJ syncs the project automatically; re-sync any time via the Maven
   panel (*M* icon, top-right) → *Reload All Maven Projects*.

### Anatomy of `pom.xml`

```xml
<project>
  <modelVersion>4.0.0</modelVersion>

  <!-- Project coordinates — uniquely identify this artifact -->
  <groupId>bytegrammer</groupId>
  <artifactId>javaaibot</artifactId>
  <version>0.0.1-SNAPSHOT</version>

  <properties>
    <!-- Set Java 21 for compile source, target, and release -->
    <java.version>21</java.version>
    <maven.compiler.source>${java.version}</maven.compiler.source>
    <maven.compiler.target>${java.version}</maven.compiler.target>
    <maven.compiler.release>${java.version}</maven.compiler.release>
  </properties>

  <dependencies>
    <!-- … dependencies go here … -->
  </dependencies>

  <build>
    <plugins>
      <!-- … build plugins go here … -->
    </plugins>
  </build>
</project>
```

**Project coordinates** (`groupId:artifactId:version`) are the unique address
of your artifact on Maven Central and in other projects' dependency lists.
`SNAPSHOT` versions are development builds; remove the suffix for a release.

### Adding a dependency

1. Find the dependency on [Maven Central](https://central.sonatype.com/) or
   [mvnrepository.com](https://mvnrepository.com/).
2. Copy the `<dependency>` block from the search result.
3. Paste it inside the `<dependencies>` section in `pom.xml`.
4. Save `pom.xml` — Eclipse downloads it automatically. In IntelliJ click
   *Reload All Maven Projects* in the Maven panel if it does not sync on its own.

```xml
<dependencies>
  <dependency>
    <groupId>com.fasterxml.jackson.core</groupId>
    <artifactId>jackson-databind</artifactId>
    <version>2.19.0</version>
  </dependency>
</dependencies>
```

The optional `<scope>` tag controls when the dependency is available:

| Scope | Available at | Packaged in JAR |
|---|---|---|
| *(none / compile)* | compile + runtime + test | yes |
| `test` | test only | no |
| `provided` | compile + test | no (container provides it) |
| `runtime` | runtime + test | yes |

### Dependencies used in this project

```xml
<!-- Restlet — HTTP server framework -->
<dependency>
    <groupId>org.restlet</groupId>
    <artifactId>org.restlet</artifactId>
    <version>2.5.1</version>
</dependency>

<!-- Jackson — JSON serialisation / deserialisation -->
<dependency>
    <groupId>com.fasterxml.jackson.core</groupId>
    <artifactId>jackson-core</artifactId>
    <version>2.19.0</version>
</dependency>

<!-- Jersey — JAX-RS HTTP client (calls the xAI API) -->
<dependency>
    <groupId>org.glassfish.jersey.core</groupId>
    <artifactId>jersey-client</artifactId>
    <version>3.1.10</version>
</dependency>
<!-- Jersey DI — required runtime wiring for the Jersey client -->
<dependency>
    <groupId>org.glassfish.jersey.inject</groupId>
    <artifactId>jersey-hk2</artifactId>
    <version>3.1.10</version>
</dependency>
<!-- Jersey Jackson bridge — lets Jersey serialise POJOs to JSON -->
<dependency>
    <groupId>org.glassfish.jersey.media</groupId>
    <artifactId>jersey-media-json-jackson</artifactId>
    <version>3.1.10</version>
</dependency>

<!-- Apache Derby — embedded SQL database -->
<dependency>
    <groupId>org.apache.derby</groupId>
    <artifactId>derby</artifactId>
    <version>10.17.1.0</version>
</dependency>
<!-- Derby tools — provides the ij.runScript helper for SQL scripts -->
<dependency>
    <groupId>org.apache.derby</groupId>
    <artifactId>derbytools</artifactId>
    <version>10.17.1.0</version>
</dependency>

<!-- JUnit 5 — unit tests (test scope: not included in the JAR) -->
<dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter-engine</artifactId>
    <version>5.10.2</version>
    <scope>test</scope>
</dependency>
```

### Running the application from the IDE

**Eclipse**

Right-click `Application.java` in the *Package Explorer* → *Run As →
Java Application*. Eclipse compiles the project automatically before launching.

**IntelliJ IDEA**

Open `Application.java`, then either:
- Click the green ▶ gutter icon next to the `main` method, or
- Right-click anywhere in the file → *Run 'Application.main()'*.

---

## Task 1 — POJOs: Client Data Classes

A **POJO** (Plain Old Java Object) is a simple class that holds data. It has
private fields and public getters/setters so other classes can read and write
the data in a controlled way. POJOs are the building blocks of Java applications
and are used heavily for (de)serialising JSON.

Create two data classes:

- `ClientRequest` with fields `String request` and `String impersonate`.
- `ClientResponse` with a single field `String answer`.

Each class needs:
- A no-arg constructor (required by JSON libraries)
- A convenience constructor that sets the main field
- Getters and setters for every field

Add a `main` method to `ClientRequest` that creates one of each, sets values,
and prints them to verify everything works.

Expected output:
```
Request : What is Java?
Impersonate: Yoda
Answer  : The Force strong with Java is.
```

<details>
<summary>Solution</summary>

```java
// ClientRequest.java
package bytegrammer.javaaibot.data;

public class ClientRequest {
    String request;
    String impersonate;

    public ClientRequest() {}

    public ClientRequest(String request) {
        this.request = request;
    }

    public String getRequest() { return request; }
    public void setRequest(String request) { this.request = request; }

    public String getImpersonate() { return impersonate; }
    public void setImpersonate(String impersonate) { this.impersonate = impersonate; }

    public static void main(String[] args) {
        ClientRequest req = new ClientRequest("What is Java?");
        req.setImpersonate("Yoda");
        System.out.println("Request    : " + req.getRequest());
        System.out.println("Impersonate: " + req.getImpersonate());

        ClientResponse resp = new ClientResponse("The Force strong with Java is.");
        System.out.println("Answer     : " + resp.getAnswer());
    }
}
```

```java
// ClientResponse.java
package bytegrammer.javaaibot.data;

public class ClientResponse {
    String answer;

    public ClientResponse() {}

    public ClientResponse(String answer) {
        this.answer = answer;
    }

    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }
}
```

**Key points:**
- The **no-arg constructor** must exist when Jackson deserialises JSON into the
  object — it creates the instance first, then calls setters.
- The **convenience constructor** is just for code readability when creating
  instances manually: `new ClientResponse("Hello!")`.
- Fields here have package-private visibility (`String request` without
  `private`) — in production you would mark them `private`.

</details>

---

## Task 2 — Inner Classes & JSON Serialisation

Java allows you to define a class **inside another class**. An inner class has
access to all fields and methods of its enclosing class. This is useful when a
type is only meaningful in the context of its outer class and should not be
exposed elsewhere.

Create an `ApiRequest` class that wraps a message for the xAI API. It needs:

- A private inner class `ChatMessage` with fields `String role` and
  `String content`, a no-arg constructor, a constructor that sets
  `role = "user"` and `content` from the argument, and getters.
- Fields on `ApiRequest`: `String model`, `List<ChatMessage> messages`,
  `Double temperature`, `Integer max_tokens`, `Boolean stream` — all with
  getters and setters.
- A convenience constructor `ApiRequest(String messageContent)` that sets
  `model = "grok-4"`, adds one `ChatMessage`, sets `temperature = 0.7`,
  `stream = false`, `max_tokens = 100`.

Add a `main` method that creates an `ApiRequest` and uses `ObjectMapper` to
print it as JSON, so you can verify the structure before it ever touches the
network.

Expected output (formatted):
```json
{
  "model": "grok-4",
  "messages": [{"role": "user", "content": "Hello!"}],
  "temperature": 0.7,
  "max_tokens": 100,
  "stream": false
}
```

<details>
<summary>Solution</summary>

```java
package bytegrammer.javaaibot.data;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;

public class ApiRequest {
    private String model;
    private List<ChatMessage> messages;
    private Double temperature;
    private Integer max_tokens;
    private Boolean stream;

    private class ChatMessage {
        String role;
        String content;

        public ChatMessage() {}

        public ChatMessage(String content) {
            this.role = "user";
            this.content = content;
        }

        public String getRole() { return role; }
        public String getContent() { return content; }
    }

    public ApiRequest() {}

    public ApiRequest(String messageContent) {
        this.model = "grok-4";
        this.messages = new ArrayList<ChatMessage>();
        this.messages.add(new ChatMessage(messageContent));
        this.temperature = 0.7;
        this.stream = false;
        this.max_tokens = 100;
    }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public List<ChatMessage> getMessages() { return messages; }
    public void setMessages(List<ChatMessage> messages) { this.messages = messages; }
    public Double getTemperature() { return temperature; }
    public void setTemperature(Double temperature) { this.temperature = temperature; }
    public Integer getMax_tokens() { return max_tokens; }
    public void setMax_tokens(Integer max_tokens) { this.max_tokens = max_tokens; }
    public Boolean getStream() { return stream; }
    public void setStream(Boolean stream) { this.stream = stream; }

    public static void main(String[] args) throws Exception {
        ApiRequest req = new ApiRequest("Hello!");
        ObjectMapper mapper = new ObjectMapper();
        System.out.println(mapper.writerWithDefaultPrettyPrinter().writeValueAsString(req));
    }
}
```

**Key points:**
- `ChatMessage` is declared `private` — nothing outside `ApiRequest` can
  reference it directly. This is good encapsulation.
- The inner class is non-static, so it can in theory access `ApiRequest`'s
  instance fields. Making it `static` would sever that link and is usually
  preferred when the inner class does not need it.
- `mapper.writerWithDefaultPrettyPrinter()` is only used for debugging —
  omit it in production to keep the JSON compact.

</details>

---

## Task 3 — A Minimal HTTP Server

**Inheritance** lets a subclass reuse and specialise the behaviour of a parent
class. You use `extends` to inherit, then override a method to replace it with
your own version.

The Restlet framework provides a base class `Restlet`. Its `handle` method is
called for every HTTP request. Subclass it to create a handler for `GET /`.

Create `MainPageHandler` that:
- Overrides `handle(Request request, Response response)`.
- Returns the plain-text string `"The Javaaibot REST-API is running... Please send POST-Requests"` for `GET`.
- Returns `405 Method Not Allowed` for any other method.

Add a `main` method that starts a minimal Restlet server on port `8081` with
only this handler attached, so you can test it without the rest of the
application.

Test with:
```bash
curl http://localhost:8081/
# → The Javaaibot REST-API is running... Please send POST-Requests

curl -X POST http://localhost:8081/
# → 405 Method Not Allowed
```

<details>
<summary>Solution</summary>

```java
package bytegrammer.javaaibot.handler;

import org.restlet.Component;
import org.restlet.Request;
import org.restlet.Response;
import org.restlet.Restlet;
import org.restlet.data.MediaType;
import org.restlet.data.Method;
import org.restlet.data.Protocol;
import org.restlet.data.Status;

public class MainPageHandler extends Restlet {

    @Override
    public void handle(Request request, Response response) {
        Method m = request.getMethod();
        if (m.equals(Method.GET)) {
            response.setEntity(
                "The Javaaibot REST-API is running... Please send POST-Requests",
                MediaType.TEXT_PLAIN
            );
        } else {
            response.setStatus(Status.CLIENT_ERROR_METHOD_NOT_ALLOWED, "Method not allowed");
        }
    }

    public static void main(String[] args) throws Exception {
        Component component = new Component();
        component.getServers().add(Protocol.HTTP, 8081);
        component.getDefaultHost().attach("/", new MainPageHandler());
        component.start();
        System.out.println("Server running — try: curl http://localhost:8081/");
    }
}
```

**Key points:**
- `extends Restlet` means `MainPageHandler` *is a* `Restlet` — it can be
  passed anywhere a `Restlet` is expected, such as `router.attach`.
- `@Override` tells the compiler you intend to override a parent method — it
  will error if the signature does not match.
- HTTP 405 is the correct status when the route exists but the verb is wrong —
  do not return 404 here.

</details>

---

## Task 4 — Derby Database Setup

Apache Derby is an embedded relational database that runs inside the JVM with no
external server needed. It is ideal for testing and small applications. The JDBC
URL `jdbc:derby:memory:authDB;create=true` creates an in-memory database that
lives only as long as the JVM.

Write a standalone `DatabaseSetup` class with a `main` method that:

1. Connects to the in-memory Derby database.
2. Creates a `users` table with columns `username VARCHAR(50)` and
   `password VARCHAR(100)`.
3. Inserts one test user: username `admin`, password `secret`.
4. Queries the table and prints every row to confirm the data is there.

Expected output:
```
Table created.
User inserted.
--- users ---
admin | secret
```

<details>
<summary>Solution</summary>

```java
package bytegrammer.javaaibot;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class DatabaseSetup {

    private static final String DERBY_URL = "jdbc:derby:memory:authDB;create=true";

    public static void main(String[] args) throws Exception {
        try (Connection conn = DriverManager.getConnection(DERBY_URL)) {

            try (Statement stmt = conn.createStatement()) {
                stmt.execute(
                    "CREATE TABLE users (" +
                    "  username VARCHAR(50) NOT NULL," +
                    "  password VARCHAR(100) NOT NULL" +
                    ")"
                );
                System.out.println("Table created.");
            }

            String insert = "INSERT INTO users (username, password) VALUES (?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insert)) {
                ps.setString(1, "admin");
                ps.setString(2, "secret");
                ps.executeUpdate();
                System.out.println("User inserted.");
            }

            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT username, password FROM users")) {
                System.out.println("--- users ---");
                while (rs.next()) {
                    System.out.println(rs.getString("username") + " | " + rs.getString("password"));
                }
            }
        }
    }
}
```

**Key points:**
- Try-with-resources (`try (Connection conn = ...)`) closes the connection
  automatically when the block exits, even if an exception is thrown.
- `PreparedStatement` with `?` placeholders prevents SQL injection — never
  build SQL by concatenating user input.
- This class is a throwaway dev tool; in the real application `initDB()` in
  `Application.java` runs an external SQL script instead of hardcoding DDL.

</details>

---

## Task 5 — Implementing an Interface

An **interface** defines a contract: a set of method signatures that any
implementing class must provide. Unlike inheritance, a class can implement
multiple interfaces.

The Restlet framework's `Verifier` interface has a single method:

```java
int verify(Request request, Response response);
```

It returns the constants `RESULT_VALID`, `RESULT_INVALID`, or `RESULT_MISSING`.

Create `DatabaseVerifier` that `implements Verifier`:

- Constructor accepts `String dbUrl`, `String dbUser`, `String dbPassword`.
- `verify` returns `RESULT_MISSING` if no credentials are present.
- `verify` queries `SELECT password FROM users WHERE username = ?` using a
  `PreparedStatement`. Returns `RESULT_VALID` on a match, `RESULT_INVALID`
  otherwise.
- A private `getConnection()` helper opens the JDBC connection.

Add a `main` method that creates the database (reuse the logic from Task 4),
then calls `verify` with a mock `Request` to test both the valid and invalid
cases.

Expected output:
```
No credentials   → RESULT_MISSING  (value: 3)
Wrong password   → RESULT_INVALID  (value: 2)
Correct password → RESULT_VALID    (value: 1)
```

<details>
<summary>Solution</summary>

```java
package bytegrammer.javaaibot;

import org.restlet.Request;
import org.restlet.Response;
import org.restlet.data.ChallengeResponse;
import org.restlet.data.ChallengeScheme;
import org.restlet.security.Verifier;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseVerifier implements Verifier {

    private final String dbUrl;
    private final String dbUser;
    private final String dbPassword;

    public DatabaseVerifier(String dbUrl, String dbUser, String dbPassword) {
        this.dbUrl = dbUrl;
        this.dbUser = dbUser;
        this.dbPassword = dbPassword;
    }

    @Override
    public int verify(Request request, Response response) {
        if (request.getChallengeResponse() == null) {
            return RESULT_MISSING;
        }

        String identifier = request.getChallengeResponse().getIdentifier();
        char[] secret = request.getChallengeResponse().getSecret();

        if (identifier == null || secret == null) {
            return RESULT_MISSING;
        }

        String password = new String(secret);

        try (Connection conn = getConnection()) {
            String sql = "SELECT password FROM users WHERE username = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, identifier);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        String storedPassword = rs.getString("password");
                        if (storedPassword != null && storedPassword.equals(password)) {
                            return RESULT_VALID;
                        }
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return RESULT_INVALID;
        }

        return RESULT_INVALID;
    }

    private Connection getConnection() throws SQLException {
        if (dbUser != null && !dbUser.isEmpty()) {
            return DriverManager.getConnection(dbUrl, dbUser, dbPassword);
        } else {
            return DriverManager.getConnection(dbUrl);
        }
    }

    public static void main(String[] args) throws Exception {
        String url = "jdbc:derby:memory:authDB;create=true";

        // Set up the database with one test user
        try (Connection conn = DriverManager.getConnection(url);
             Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE users (username VARCHAR(50), password VARCHAR(100))");
            stmt.execute("INSERT INTO users VALUES ('admin', 'secret')");
        }

        DatabaseVerifier verifier = new DatabaseVerifier(url, null, null);
        Request request = new Request();

        // Case 1: no credentials
        System.out.println("No credentials   → RESULT_MISSING  (value: " + verifier.verify(request, null) + ")");

        // Case 2: wrong password
        request.setChallengeResponse(new ChallengeResponse(ChallengeScheme.HTTP_BASIC, "admin", "wrong"));
        System.out.println("Wrong password   → RESULT_INVALID  (value: " + verifier.verify(request, null) + ")");

        // Case 3: correct credentials
        request.setChallengeResponse(new ChallengeResponse(ChallengeScheme.HTTP_BASIC, "admin", "secret"));
        System.out.println("Correct password → RESULT_VALID    (value: " + verifier.verify(request, null) + ")");
    }
}
```

**Key points:**
- `implements Verifier` forces the class to provide `verify` — the compiler
  errors if it is missing.
- `final` fields must be set in the constructor and cannot be reassigned
  afterwards. This is good practice for injected dependencies.
- Plain-text password comparison (`equals`) is used here for simplicity. In
  production, store password hashes and use BCrypt or Argon2 to compare.
- `rs.next()` advances the cursor to the first row and returns `false` if there
  are no rows — always call it before reading column values.

</details>

---

## Task 6 — Jackson JSON Parsing with Nested Objects

The xAI API returns a response like this:

```json
{
  "choices": [
    {
      "message": {
        "content": "The answer is 42."
      }
    }
  ]
}
```

Jackson can map simple flat JSON to POJO fields automatically, but nested
structures need a custom `@JsonProperty` method to unpack them.

Create `ApiResponse` with:

- A `String message` field with a getter and setter.
- The class-level annotation `@JsonIgnoreProperties(ignoreUnknown = true)` so
  unknown fields are silently skipped.
- A private method annotated with `@JsonProperty("choices")` that receives a
  `List<Object>`, casts the first element to `Map<String, Object>`, navigates
  `choice → message → content`, and assigns it to `this.message`.

Add a `main` method that parses a hardcoded JSON string and prints the extracted
message.

Expected output:
```
Extracted message: The answer is 42.
```

<details>
<summary>Solution</summary>

```java
package bytegrammer.javaaibot.data;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ApiResponse {

    String message;

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    @SuppressWarnings("unchecked")
    @JsonProperty("choices")
    private void unpackNested(List<Object> choices) {
        if (choices == null || choices.isEmpty() || choices.get(0) == null) {
            return;
        }
        Map<String, Object> choice = (Map<String, Object>) choices.get(0);
        if (choice.get("message") == null) {
            return;
        }
        Map<String, Object> assistantMessage = (Map<String, Object>) choice.get("message");
        this.message = (String) assistantMessage.get("content");
    }

    public ApiResponse() {}

    public static void main(String[] args) throws Exception {
        String json = """
            {
              "id": "chatcmpl-123",
              "choices": [
                {
                  "message": {
                    "role": "assistant",
                    "content": "The answer is 42."
                  }
                }
              ]
            }
            """;

        ObjectMapper mapper = new ObjectMapper();
        ApiResponse resp = mapper.readValue(json, ApiResponse.class);
        System.out.println("Extracted message: " + resp.getMessage());
    }
}
```

**Key points:**
- `@JsonIgnoreProperties(ignoreUnknown = true)` prevents Jackson from throwing
  an error when the JSON contains fields your class does not have (e.g.
  `"id"`, `"model"`, `"usage"`).
- `@JsonProperty("choices")` on a *method* tells Jackson to call that method
  with the parsed value of the `"choices"` key — it is not limited to setters.
- The original code has a bug: `choices.isEmpty() && choices.get(0) == null`
  should use `||` — calling `get(0)` on an empty list throws
  `IndexOutOfBoundsException`.
- Text blocks (`"""..."""`) require Java 15+. Replace with a regular string
  literal if your project targets an earlier version.

</details>

---

## Task 7 — Chatbot Handler: Calling an External REST API

The JAX-RS `Client` API lets you make HTTP requests from Java. You build a
`WebTarget` from a base URL and path, then call `.post()`, `.get()`, etc.

In `ChatbotHandler` (which `extends Restlet`), implement `handle` for `POST`
requests:

1. Use `ObjectMapper` to deserialise the request body into a `ClientRequest`.
2. Validate that neither `request` nor `impersonate` is null — return `400` if
   they are.
3. Build the prompt:
   `"Please answer ... impersonating <impersonate> (100 Tokens max): <request>"`
4. Wrap it in an `ApiRequest` and POST it to `https://api.x.ai/v1/chat/completions`
   with a `Bearer` token from the `API_KEY` environment variable.
5. Serialise the reply into a `ClientResponse` and set it as the response entity.
6. Return `405` for any non-POST method.

Add a `main` method that starts the server **without** authentication, so you
can test the chatbot endpoint directly before adding the auth layer.

Test with:
```bash
export API_KEY=your_key
curl -X POST http://localhost:8081/chatbot \
  -H "Content-Type: application/json" \
  -d '{"request": "What is Java?", "impersonate": "Yoda"}'
# → {"answer":"Strong with Java, the force is..."}
```

<details>
<summary>Solution</summary>

```java
package bytegrammer.javaaibot.handler;

import org.restlet.Component;
import org.restlet.Request;
import org.restlet.Response;
import org.restlet.Restlet;
import org.restlet.data.MediaType;
import org.restlet.data.Method;
import org.restlet.data.Protocol;
import org.restlet.data.Status;
import org.restlet.routing.Router;

import com.fasterxml.jackson.databind.ObjectMapper;

import bytegrammer.javaaibot.data.ApiRequest;
import bytegrammer.javaaibot.data.ApiResponse;
import bytegrammer.javaaibot.data.ClientRequest;
import bytegrammer.javaaibot.data.ClientResponse;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.HttpHeaders;

public class ChatbotHandler extends Restlet {

    @Override
    public void handle(Request request, Response response) {
        if (!request.getMethod().equals(Method.POST)) {
            response.setStatus(Status.CLIENT_ERROR_METHOD_NOT_ALLOWED, "Method not allowed");
            return;
        }

        ObjectMapper objectMapper = new ObjectMapper();
        try {
            String body = request.getEntity().getText();
            ClientRequest clientRequest = objectMapper.readValue(body, ClientRequest.class);

            if (clientRequest == null || clientRequest.getRequest() == null || clientRequest.getImpersonate() == null) {
                response.setStatus(Status.CLIENT_ERROR_BAD_REQUEST);
                return;
            }

            String prompt =
                "Please answer the following question as if you were an actor impersonating "
                + clientRequest.getImpersonate()
                + " (100 Tokens max): "
                + clientRequest.getRequest();

            ApiRequest apiRequest = new ApiRequest(prompt);

            Client client = ClientBuilder.newClient();
            WebTarget webTarget = client.target("https://api.x.ai").path("/v1/chat/completions");
            String apiKey = System.getenv("API_KEY");

            ApiResponse apiResponse = webTarget
                .request(jakarta.ws.rs.core.MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .accept(jakarta.ws.rs.core.MediaType.APPLICATION_JSON)
                .post(
                    Entity.entity(apiRequest, jakarta.ws.rs.core.MediaType.APPLICATION_JSON),
                    ApiResponse.class
                );

            if (apiResponse != null && apiResponse.getMessage() != null) {
                response.setEntity(
                    objectMapper.writeValueAsString(new ClientResponse(apiResponse.getMessage())),
                    MediaType.APPLICATION_ALL_JSON
                );
            } else {
                throw new IllegalStateException("AI-API responded with empty message");
            }

        } catch (Exception e) {
            response.setStatus(Status.SERVER_ERROR_INTERNAL, e);
            e.printStackTrace();
        }
    }

    public static void main(String[] args) throws Exception {
        Component component = new Component();
        component.getServers().add(Protocol.HTTP, 8081);
        Router router = new Router(component.getContext().createChildContext());
        router.attach("/chatbot", new ChatbotHandler());
        component.getDefaultHost().attach(router);
        component.start();
        System.out.println("Server running (no auth) — try:");
        System.out.println("curl -X POST http://localhost:8081/chatbot \\");
        System.out.println("  -H 'Content-Type: application/json' \\");
        System.out.println("  -d '{\"request\": \"What is Java?\", \"impersonate\": \"Yoda\"}'");
    }
}
```

**Key points:**
- `System.getenv("API_KEY")` reads a runtime environment variable — never
  hardcode secrets in source code.
- The original code uses `|` (bitwise OR) instead of `||` (logical OR) in the
  null check. With `|` all three sub-expressions are always evaluated, so if
  `clientRequest` itself is null a `NullPointerException` is thrown before the
  check can protect you.
- Each `ClientBuilder.newClient()` call creates a new HTTP connection pool. In
  production, create the `Client` once as a field and reuse it.

</details>

---

## Task 8 — HTTP Basic Auth: Protecting the Endpoint

HTTP Basic Auth challenges the client for a username and password before
allowing access to a route. In Restlet a `ChallengeAuthenticator` wraps any
`Restlet` — if auth passes it delegates to the inner handler; otherwise it
returns 401.

Wire the full application in `Application.main`:

1. Call `initDB()` to create the database from a SQL script at the path stored
   in the `DB_INIT_SCRIPT` environment variable.
2. Create a `Component` on port `8081`.
3. Attach `MainPageHandler` to `"/"` without auth.
4. Create a `ChallengeAuthenticator` with scheme `HTTP_BASIC`, realm
   `"testRealm"`, and `DatabaseVerifier` as its verifier.
5. Set its next handler to `ChatbotHandler` and attach the guard to `"/chatbot"`.

Test that auth works:
```bash
# No credentials → 401
curl -X POST http://localhost:8081/chatbot \
  -H "Content-Type: application/json" \
  -d '{"request": "Hello", "impersonate": "Yoda"}'

# Wrong password → 401
curl -u admin:wrong -X POST http://localhost:8081/chatbot \
  -H "Content-Type: application/json" \
  -d '{"request": "Hello", "impersonate": "Yoda"}'

# Correct credentials → AI reply
curl -u admin:secret -X POST http://localhost:8081/chatbot \
  -H "Content-Type: application/json" \
  -d '{"request": "What is Java?", "impersonate": "Yoda"}'
```

<details>
<summary>Solution</summary>

```java
package bytegrammer.javaaibot;

import org.apache.derby.tools.ij;
import java.io.InputStream;
import java.io.FileInputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import org.restlet.Component;
import org.restlet.data.ChallengeScheme;
import org.restlet.data.Protocol;
import org.restlet.routing.Router;
import org.restlet.security.ChallengeAuthenticator;

import bytegrammer.javaaibot.handler.MainPageHandler;
import bytegrammer.javaaibot.handler.ChatbotHandler;

public class Application {
    private static final String DERBY_URL = "jdbc:derby:memory:authDB;create=true";

    public static void main(String[] args) {
        System.out.println("Hello Restlet!");

        initDB();

        final Component component = new Component();
        component.getServers().add(Protocol.HTTP, 8081);

        final Router router = new Router(component.getContext().createChildContext());

        router.attach("/", new MainPageHandler());

        ChallengeAuthenticator guard = new ChallengeAuthenticator(null, ChallengeScheme.HTTP_BASIC, "testRealm");
        guard.setVerifier(new DatabaseVerifier(DERBY_URL, null, null));
        guard.setNext(new ChatbotHandler());

        router.attach("/chatbot", guard);

        component.getDefaultHost().attach(router);

        try {
            component.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void initDB() {
        String scriptPath = System.getenv("DB_INIT_SCRIPT");
        if (scriptPath == null) {
            throw new RuntimeException("DB_INIT_SCRIPT env variable not set");
        }

        try (Connection conn = DriverManager.getConnection(DERBY_URL);
             InputStream scriptStream = new FileInputStream(scriptPath)) {
            ij.runScript(conn, scriptStream, "UTF-8", System.out, "UTF-8");
        } catch (SQLException e) {
            if (!"X0Y32".equals(e.getSQLState())) {
                e.printStackTrace();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
```

**Key points:**
- `ChallengeAuthenticator` is a **decorator** — it wraps another `Restlet`
  (`guard.setNext(...)`). Auth success delegates; failure returns 401.
- `"X0Y32"` is Derby's SQLState for "table already exists". Ignoring it lets
  you run the init script on a database that was already initialised without
  crashing the server.
- `"jdbc:derby:memory:authDB;create=true"` is an in-memory database — all data
  is lost when the JVM exits. Replace `memory:` with a file path for
  persistence.
- `component.getContext().createChildContext()` gives the router its own
  isolated Restlet context, which is required for correct routing behaviour.

</details>
