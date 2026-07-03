# Kelani Connect — Spring Boot Social Media Application

CSCI 22082 — Object Oriented Programming II — Group Project (Group 02)
Faculty of Computing and Technology, University of Kelaniya

A social media web application built with **Spring Boot**, **Spring Data JPA (MySQL)**,
**Spring Security**, and **Thymeleaf**.

## Features (Mandatory Core)

1. **Landing page, registration & authentication** — login is the default landing page,
   registration with validation (`@Valid`, `@NotBlank`, `@Email`), BCrypt password hashing,
   duplicate-email handling, Spring Security session-based login.
2. **Home feed & post creation** — text-only posts with length validation; feed shows
   author name, content, timestamp, and like count.
3. **Session management & logout** — logout available on every page, invalidates the
   session and redirects to the landing page.
4. **Friend management** — paginated user directory (excludes the current user),
   send/accept/decline requests, separate incoming/outgoing views, duplicate and
   self-request prevention. Friends' posts appear in your feed, merged and sorted
   newest first.
5. **Like / unlike** — toggle button per post; count updates via a `fetch()` call to a
   REST endpoint (AJAX, no page reload); a visual indicator shows whether you have
   liked a post.

## Tech Stack

| Layer          | Technology                     |
|----------------|--------------------------------|
| Backend        | Spring Boot 3.3 (Java 17)      |
| Persistence    | Spring Data JPA + MySQL        |
| Security       | Spring Security (form login)   |
| Frontend       | Thymeleaf + plain CSS + vanilla JS (fetch) |
| Build          | Maven                          |

## Prerequisites

- **JDK 17** or newer (`java -version`)
- **Maven 3.8+** (`mvn -version`) — or use the Maven bundled with IntelliJ
- **MySQL 8** running locally (`mysql --version`)

## Setup & Run

1. **Clone the repository**
   ```bash
   git clone https://github.com/Nish1303/OOP-Group-Number-02.git
   cd OOP-Group-Number-02
   ```

2. **Configure the database**

   Open `src/main/resources/application.properties` and set your MySQL username and
   password:
   ```properties
   spring.datasource.username=root
   spring.datasource.password=your_mysql_password
   ```
   The database `social_media_db` is created automatically on first run
   (`createDatabaseIfNotExist=true`), and Hibernate creates the tables
   (`spring.jpa.hibernate.ddl-auto=update`).

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```
   Or build a jar and run it:
   ```bash
   mvn clean package
   java -jar target/social-media-app-1.0.0.jar
   ```

4. **Open the app**

   Visit <http://localhost:8080> — you will land on the login page.
   Register two or three accounts (use separate browsers or incognito windows) to try
   the friend-request and feed-merging features.

## Project Structure

```
src/main/java/com/oopgroup02/socialmedia
├── config/          # Spring Security configuration
├── controller/      # MVC controllers + REST controller for likes
├── dto/             # Form objects (validation) and view models
├── exception/       # Custom exceptions + global handler
├── model/           # JPA entities (User, Post, PostLike, FriendRequest)
├── repository/      # Spring Data JPA repositories
└── service/         # Business logic (no logic in controllers)
src/main/resources
├── templates/       # Thymeleaf pages
├── static/css       # Styles
└── static/js        # fetch() like/unlike script
```

## Team

| Member | Contribution |
|--------|--------------|
| _fill in_ | _fill in_ |

> **Attribution note:** Portions of this codebase were developed with the assistance of
> an AI tool (Claude by Anthropic), as acknowledged per the course academic integrity
> policy. All team members have reviewed and understand the code.

## Running Without Installing Prerequisites

### Option A — IntelliJ IDEA + free cloud database (recommended)
1. Install **IntelliJ IDEA Community Edition** (free). It bundles Maven and will
   offer to download JDK 17 automatically when you open the project.
2. Create a free MySQL database on **Aiven** (or free PostgreSQL on **Neon**).
3. Paste the connection details it gives you into
   `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://<host>:<port>/social_media_db?sslMode=REQUIRED
   spring.datasource.username=<user>
   spring.datasource.password=<password>
   ```
   (For PostgreSQL, also swap `mysql-connector-j` for `postgresql` in `pom.xml` and
   use a `jdbc:postgresql://...` URL.)
4. Click the green run button on `SocialMediaApplication`.

### Option B — GitHub Codespaces (zero local installs)
1. On the GitHub repo page click **Code → Codespaces → Create codespace on main**.
2. Wait for the container to build (MySQL starts automatically inside it).
3. In the terminal run:
   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=codespaces
   ```
4. Open the forwarded port 8080 when prompted.

> Note: the final demo must run **locally**, so make sure at least one team
> laptop can run the project via Option A before Week 14.
