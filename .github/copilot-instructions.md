# AI Coding Agent Instructions: Biblioteca Loans

## Project Overview

**Biblioteca Loans** is a Java library management system that enforces domain-driven business rules for book lending. It's a test-driven, layered architecture with domain models, repositories, and service logic—no database integration yet.

## Architecture & Data Flow

### Core Layers
1. **Models** (`src/test/java/com/tecsup/library/model/`): Domain entities with embedded business logic
   - `Book`: Tracks ISBN, title, and availability status (borrowed/returned)
   - `Loan`: Immutable loan record with UUID, dates, and state (active/returned)
   - `Member`: Member with active loan counter and ID

2. **Repository Layer** (`src/test/java/com/tecsup/library/repo/`): Data abstraction
   - Interfaces define contracts: `BookRepository`, `LoanRepository`, `MemberRepository`
   - In-memory implementations (`mem/`) using `HashMap` for test isolation
   - Repositories handle query logic (e.g., `findActiveByIsbn()`, `findActiveByMember()`)

3. **Service Layer** (`src/test/java/com/tecsup/library/service/LoanService`): Business orchestration
   - Enforces 5 business rules via `loanBook()` and `returnBook()` workflows
   - Single source of truth for domain rules

### Business Rules (Tagged R1–R5)
- **R1**: Cannot loan unavailable books or books with active loans
- **R2**: Members limited to 3 active loans maximum
- **R3**: Members with overdue loans cannot borrow new books
- **R4**: Loans default to 14-day terms
- **R5**: Late returns incur €1.50 per day penalty, calculated on return

## Key Patterns & Conventions

### Time Testing: ClockProvider Pattern
Located in `src/test/util/ClockProvider.java` (not under `main/` for test-only usage). Static clock management:
```java
Clock fixed = Clock.fixed(...);
ClockProvider.setFixedClock(fixed);
// Later: time manipulation
ClockProvider.setFixedClock(Clock.offset(ClockProvider.getClock(), Duration.ofDays(5)));
ClockProvider.reset(); // Restore system clock
```
Use in tests for deterministic date assertions (e.g., loan expiration, penalty calculation).

### In-Memory Repository Pattern
Repositories are NOT persistence-agnostic facades—they're optimized for test simplicity:
- No transaction management
- Direct state mutations (`book.markBorrowed()`)
- Caller responsible for saving updated entities (see `LoanService.loanBook()` pattern)

### DomainException Strategy
- Single custom runtime exception (`src/test/java/com/tecsup/library/service/DomainException`)
- Throw for ANY business rule violation (R1–R5)
- No checked exceptions; fail fast
- Messages are user-facing (e.g., "Máximo de préstamos activos alcanzado")

### Entity State Management
- Models mutate state via named methods (`markBorrowed()`, `decrementLoans()`, `markReturned()`)
- Queries use Optional for safe lookups (`findByIsbn().orElseThrow()`)
- No getters for mutable fields; state changes go through service

## Testing Conventions

### Integration Tests (Recommended Entry Point)
`src/test/java/com/tecsup/library/integration/LoanFlowIT.java` demonstrates:
- `@BeforeEach`: Initialize repositories + seed data + fix clock
- `@AfterEach`: Reset clock to prevent test pollution
- Test names follow pattern: `flujoExitoso_*` (success) and `noPermite*_R*` (rule enforcement)
- Assertions verify both state changes AND side effects (e.g., `book.isAvailable()`, `member.getActiveLoans()`)

### Build & Test Commands
```powershell
mvn clean test                    # Run all tests (JUnit 5)
mvn clean test -Dtest=LoanFlowIT # Run specific integration test class
```

## Development Workflow

1. **Start with Integration Tests**: `LoanFlowIT` is the spec. Understand test assertions before modifying service logic.
2. **Service Changes**: Update `LoanService` methods; all repository calls happen here.
3. **Model Changes**: Add state (fields) + behavior (methods); keep constructors strict (`Objects.requireNonNull`).
4. **Clock for Date Assertions**: Always use `ClockProvider.today()` or `ClockProvider.now()` in service, never `LocalDate.now()`.
5. **Test Isolation**: Each test must call `ClockProvider.reset()` in `@AfterEach`; fixtures in `@BeforeEach`.

## Project-Specific Notes

- **No production code**: Only test fixtures exist (no `src/main/java` implementations beyond `App.java`)
- **Language**: Spanish domain terms in comments/messages; English in code structure
- **Java 17+**: Compiler target; uses modern features (records not adopted; sealed classes not used yet)
- **Maven-only**: No Gradle; rely on `pom.xml` for dependency mgmt (currently only JUnit 5)
- **Deterministic Time**: All date logic must be testable; avoid `LocalDate.now()` in business code

## Key Files to Reference

- Business rules: `LoanService.java` (constants + workflows)
- Domain spec: `LoanFlowIT.java` (51 assertions across 5 tests)
- Time testing: `ClockProvider.java` (clock manipulation)
- Model examples: `Book.java`, `Loan.java`, `Member.java` (state patterns)
