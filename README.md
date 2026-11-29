# SpringBoot-OAuth2-SSO-JDBC

[![Java CI with Maven](https://github.com/hendisantika/SpringBoot-OAuth2-SSO-JDBC/actions/workflows/maven.yml/badge.svg)](https://github.com/hendisantika/SpringBoot-OAuth2-SSO-JDBC/actions/workflows/maven.yml)
![Java](https://img.shields.io/badge/Java-25-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-brightgreen?logo=springboot)
![Dependabot](https://img.shields.io/badge/Dependabot-enabled-blue?logo=dependabot)

Single Sign-On (SSO) demo with **Spring Authorization Server** (OAuth2 + OpenID Connect) whose users are stored in a
**MySQL** database (JDBC), and a **Spring Boot OAuth2 client** UI that logs in through it.

| Module                            | Description                                                        | URL                        |
|-----------------------------------|--------------------------------------------------------------------|----------------------------|
| `spring-security-sso-auth-server` | OAuth2 / OIDC Authorization Server, users loaded via JDBC (MySQL) | http://localhost:8080/auth |
| `spring-security-sso-ui`          | Thymeleaf UI, OAuth2 client (`oauth2Login`) using PKCE             | http://127.0.0.1:8082/ui   |

### Technologies used:

1. Java 25
2. Spring Boot 4.2.0 (Spring Security 7)
3. Spring Authorization Server (`spring-boot-starter-oauth2-authorization-server`)
4. Spring OAuth2 Client (`spring-boot-starter-oauth2-client`)
5. Thymeleaf
6. MySQL (H2 in-memory for tests)
7. Maven 3.9.x
8. GitHub Actions & Dependabot

### How it works

```
Browser ──► UI (127.0.0.1:8082/ui) ──► /oauth2/authorization/sso
                                            │ (authorization code + PKCE)
                                            ▼
                         Auth Server (localhost:8080/auth) ── login form ──► MySQL (users, authorities)
                                            │
                     redirect /ui/login/oauth2/code/sso  ◄──┘  ID token + access token (JWT)
```

Auth server endpoints (context path `/auth`):

| Endpoint            | Path                                     |
|---------------------|------------------------------------------|
| OIDC discovery      | `/auth/.well-known/openid-configuration` |
| Authorization       | `/auth/oauth2/authorize`                 |
| Token               | `/auth/oauth2/token`                     |
| JWK Set             | `/auth/oauth2/jwks`                      |
| User Info           | `/auth/userinfo`                         |
| Login form          | `/auth/login`                            |

Registered client (see `spring-security-sso-auth-server/src/main/resources/application.yml`):

| Property      | Value                                             |
|---------------|---------------------------------------------------|
| Client ID     | `SampleClientId`                                  |
| Client Secret | `secret`                                          |
| Grant types   | `authorization_code`, `refresh_token`             |
| Scopes        | `openid`, `profile`                               |
| Redirect URI  | `http://127.0.0.1:8082/ui/login/oauth2/code/sso`  |

> **Note:** Spring Authorization Server does not accept `localhost` in redirect URIs, therefore the UI must be opened
> via `http://127.0.0.1:8082/ui/`.

### Prerequisites

- JDK 25
- Maven 3.9+
- MySQL 8+ (default credentials `root` / `root`, database `sso` is created automatically)

### Things todo list:

1. Clone this repository: `git clone https://github.com/hendisantika/SpringBoot-OAuth2-SSO-JDBC.git`
2. Go inside the folder: `cd SpringBoot-OAuth2-SSO-JDBC`
3. Open your favorite MySQL Client and run this command:
    ```sql
    CREATE TABLE users 
      ( 
         username VARCHAR(50) NOT NULL PRIMARY KEY, 
         password VARCHAR(100) NOT NULL, 
         enabled  BOOLEAN NOT NULL 
      ); 
    
    CREATE TABLE authorities 
      ( 
         username  VARCHAR(50) NOT NULL, 
         authority VARCHAR(50) NOT NULL, 
         CONSTRAINT fk_authorities_users FOREIGN KEY(username) REFERENCES users( 
         username) 
      ); 
    
    CREATE UNIQUE INDEX ix_auth_username ON authorities (username, authority); 
    
    ```
   Create Table

   ![Create Table](img/create.png "Create Table")

4. Insert your user, example:

   Go to [this link](https://www.devglan.com/online-tools/bcrypt-hash-generator) to encode your password using BCrypt:

   Encode Password

   ![Encode Password](img/bcrypt.png "Encode Password")

   ```sql
    INSERT INTO users 
    VALUES      ('naruto', 
                 '$2a$04$OqfaHsz1.I9bzlPeZwuRFOyvyFeDKyOBm5XKhKXGup8Yf9qdP69/2' 
                 /*naruto*/, 
                 true); 
    
    INSERT INTO authorities 
                (username, 
                 authority) 
    VALUES     ('naruto', 
                'ROLE_ADMIN'); 
   ```

   Insert User

   ![Insert User](img/insert.png "Insert User")

   > Passwords may be stored as raw BCrypt hashes (`$2a$...`) or with a Spring Security prefix such as `{bcrypt}$2a$...`.

5. Run the auth server:
   ```shell
   cd spring-security-sso-auth-server
   mvn clean spring-boot:run
   ```
6. In another terminal, run the UI:
   ```shell
   cd spring-security-sso-ui
   mvn clean spring-boot:run
   ```
7. Navigate to http://127.0.0.1:8082/ui/ and click **Login**, then sign in with `naruto` / `naruto`.

   UI Page

   ![UI Page](img/ui.png "UI Page")

   Login Page

   ![Login Page](img/login1.png "Login Page1")

   Login Page

   ![Login Page](img/login2.png "Login Page2")

   Welcome Page

   ![Welcome Page](img/secure.png "Welcome Page")

### Running the tests

Each module is built independently (there is no parent POM):

```shell
mvn -B clean verify -f spring-security-sso-auth-server/pom.xml
mvn -B clean verify -f spring-security-sso-ui/pom.xml
```

The auth server tests use the `test` profile with an in-memory H2 database (`src/test/resources`), so no MySQL instance
is needed. You can also run the auth server locally against H2 with the sample user `naruto` / `naruto`:

```shell
cd spring-security-sso-auth-server
mvn spring-boot:test-run -Dspring-boot.run.profiles=test
```

### CI/CD & dependency updates

- **GitHub Actions** (`.github/workflows/maven.yml`) builds and tests both modules on JDK 25 (Temurin) as a matrix on
  every push / pull request to `master`, and submits the Maven dependency graph on pushes to `master`.
- **Dependabot** (`.github/dependabot.yml`) checks Maven dependencies of both modules and GitHub Actions weekly
  (Sunday 05:00 Asia/Jakarta), groups related updates (Spring, database, Thymeleaf, Maven plugins, Actions) into single
  PRs, labels them, and ignores Spring Boot major upgrades that need a manual migration.
