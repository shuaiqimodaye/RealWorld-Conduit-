# Agent Instructions for Realworld Backend

> **项目类型**: Realworld 后端 API (Spring Boot)
> **用途**: Realworld Conduit 博客 API 后端
> **已完成模块**: 用户认证、个人资料、文章CRUD、评论、收藏、标签

This is a **Spring Boot 3.5.x** backend project using **Java 17** and **Maven**.

## Project Structure

```
backend/
├── pom.xml                                    # Maven build configuration
├── src/main/java/cn/edu/xcc/it/realworld/     # Main application code
│   ├── RealworldApplication.java              # Spring Boot entry point
│   ├── config/                                # Security, JWT config
│   ├── controller/                            # REST controllers
│   ├── dto/                                   # Data Transfer Objects
│   ├── entity/                                # JPA entities
│   ├── exception/                             # Error handling
│   ├── repository/                            # JPA repositories
│   └── service/                               # Business logic
├── src/main/resources/
│   ├── application.yaml                       # Application configuration
│   └── openapi.yml                            # OpenAPI 3.1 spec
└── src/test/java/                             # Test code
```

## Build Commands

### Build & Run
```bash
# Build the project (compiles and packages)
mvn clean package

# Run the application
mvn spring-boot:run

# Compile only (no tests)
mvn compile -DskipTests
```

### Testing
```bash
# Run all tests
mvn test

# Run a single test class
mvn test -Dtest=RealworldApplicationTests

# Run with verbose output
mvn test -X
```

### Other Commands
```bash
# Package as JAR (skips tests)
mvn package -DskipTests

# Clean and rebuild
mvn clean install
```

## Code Style Guidelines

### General Principles
- Follow **Spring Boot conventions** and idioms
- Use **Lombok** annotations to reduce boilerplate (@Data, @Getter, @Setter, @NoArgsConstructor, @AllArgsConstructor, etc.)
- Prefer **constructor injection** for dependencies (using Lombok's `@RequiredArgsConstructor`)
- Keep classes **focused and single-responsibility**

### Package Organization
```
cn.edu.xcc.it.realworld/
├── config/           # Configuration classes
├── controller/      # REST controllers
├── dto/             # Data Transfer Objects
├── entity/          # JPA entities
├── exception/       # Custom exceptions and handlers
├── repository/      # JPA repositories
├── service/         # Business logic
└── RealworldApplication.java
```

### Naming Conventions
| Element | Convention | Example |
|---------|------------|---------|
| Classes | PascalCase | `UserService`, `ArticleController` |
| Methods | camelCase | `findById`, `createArticle` |
| Variables | camelCase | `userId`, `articleList` |
| Constants | UPPER_SNAKE_CASE | `MAX_RETRY_COUNT` |
| Packages | lowercase | `cn.edu.xcc.it.realworld.service` |
| DTOs | PascalCase with suffix | `UserDTO`, `CreateArticleRequest` |
| Entities | PascalCase | `User`, `Article` |

### Java Code Standards

#### Imports
- Use wildcard imports (`import java.util.*;`) only for closely related classes
- Order imports: static imports first, then alphabetical order
- Remove unused imports

#### Types
- Use interfaces for service layers (`UserService` not `UserServiceImpl`)
- Use `Optional<T>` for nullable return values
- Use `@NonNull` from Lombok to enforce null safety
- Avoid raw `List`, `Set`, `Map`; prefer specific types when possible

#### Error Handling
- Throw custom exceptions for domain errors
- Use `@ControllerAdvice` / `@RestControllerAdvice` for global exception handling
- Return appropriate HTTP status codes (404 for not found, 400 for bad request, 500 for server errors)
- Log errors with appropriate severity (ERROR for exceptions, WARN for business rule violations)

#### Annotations
- Use `@Data`, `@Getter`, `@Setter`, `@NoArgsConstructor`, `@AllArgsConstructor` from Lombok
- Use `@RequiredArgsConstructor` for constructor injection
- Use `@Builder` from Lombok for complex object construction
- Annotate DTOs with `@Valid` for request validation
- Use `@Entity`, `@Table`, `@Column` for JPA entities

### REST API Conventions
- Use plural nouns for resource names: `/api/articles`, `/api/users`
- Use proper HTTP methods: GET (read), POST (create), PUT/PATCH (update), DELETE (delete)
- Return wrapped responses: `{ "data": ... }` or `{ "errors": [...] }`
- Use proper HTTP status codes

### Database Conventions
- Use JPA/Hibernate for ORM
- Follow snake_case for database column names (configured in application.yaml)
- Use meaningful table and column names
- Avoid `fetch = FetchType.EAGER` unless necessary (use LAZY and fetch on demand)

### Testing Conventions
- Test class naming: `<ClassName>Test` or `<ClassName>Tests`
- Test method naming: `should_<expected behavior>_when_<condition>`
- Use `@SpringBootTest` for integration tests
- Use `@WebMvcTest` or `@DataJpaTest` for slice tests when appropriate
- Use `@MockBean` for mocking dependencies
- Place tests in same package structure as main code

### Configuration
- Use `application.yaml` for configuration (not properties files)
- Use environment variables for sensitive data: `${DATABASE_PASSWORD:default}`
- Use Spring profiles (`@Profile("dev")`) for environment-specific configuration

### Documentation
- Use Javadoc for public APIs and complex methods
- Include `@param`, `@return`, `@throws` tags where helpful
- Keep Javadoc concise and meaningful

## Technology Stack
- **Java 17**
- **Spring Boot 3.5.12**
- **Spring Data JPA** - Database access
- **Spring Security** - Authentication/authorization
- **Spring Validation** - Input validation
- **JJWT** - JWT token generation and validation
- **H2 Database** - In-memory database for development/testing
- **Lombok** - Boilerplate reduction
- **JUnit 5** - Testing framework
- **Gradle** - Build tool
