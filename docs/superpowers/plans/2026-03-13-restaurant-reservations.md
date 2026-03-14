# Restaurant Reservation System Implementation Plan

> **For agentic workers:** REQUIRED: Use superpowers:subagent-driven-development (if subagents available) or superpowers:executing-plans to implement this plan. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a multi-restaurant reservation REST API with auto table assignment, guest booking, and staff management.

**Architecture:** Package-per-domain Spring Boot monolith. PostgreSQL database. JWT auth for staff, public endpoints for guests. Fully containerized with Docker Compose.

**Tech Stack:** Java 17, Spring Boot 3.2, PostgreSQL 16, Maven, JJWT 0.12.x, Docker Compose, JUnit 5, Mockito

**Spec:** `docs/superpowers/specs/2026-03-13-restaurant-reservations-design.md`

---

## File Structure

```
restaurant-reservations-backend/
├── pom.xml
├── Dockerfile
├── docker-compose.yml
├── src/main/java/com/reservations/api/
│   ├── RestaurantReservationsApplication.java
│   ├── config/
│   │   ├── SecurityConfig.java
│   │   └── CorsConfig.java
│   ├── security/
│   │   ├── JwtTokenProvider.java
│   │   ├── JwtAuthenticationFilter.java
│   │   ├── JwtAuthenticationEntryPoint.java
│   │   ├── CustomUserDetailsService.java
│   │   └── SecurityUtils.java
│   ├── model/
│   │   ├── Restaurant.java
│   │   ├── Section.java
│   │   ├── RestaurantTable.java
│   │   ├── Reservation.java
│   │   ├── User.java
│   │   ├── Role.java
│   │   ├── ReservationStatus.java
│   │   └── RoleName.java
│   ├── repository/
│   │   ├── RestaurantRepository.java
│   │   ├── SectionRepository.java
│   │   ├── RestaurantTableRepository.java
│   │   ├── ReservationRepository.java
│   │   ├── UserRepository.java
│   │   └── RoleRepository.java
│   ├── dto/
│   │   ├── LoginRequest.java
│   │   ├── LoginResponse.java
│   │   ├── RegisterRequest.java
│   │   ├── RestaurantRequest.java
│   │   ├── RestaurantResponse.java
│   │   ├── SectionRequest.java
│   │   ├── SectionResponse.java
│   │   ├── TableRequest.java
│   │   ├── TableResponse.java
│   │   ├── ReservationRequest.java
│   │   ├── ReservationResponse.java
│   │   ├── AvailabilityRequest.java
│   │   ├── AvailabilityResponse.java
│   │   ├── StatusChangeRequest.java
│   │   └── PagedResponse.java
│   ├── service/
│   │   ├── AuthService.java
│   │   ├── RestaurantService.java
│   │   ├── SectionService.java
│   │   ├── TableService.java
│   │   ├── ReservationService.java
│   │   └── AvailabilityService.java
│   ├── controller/
│   │   ├── AuthController.java
│   │   ├── PublicRestaurantController.java
│   │   ├── PublicReservationController.java
│   │   ├── StaffRestaurantController.java
│   │   ├── StaffSectionController.java
│   │   ├── StaffTableController.java
│   │   └── StaffReservationController.java
│   └── exception/
│       ├── GlobalExceptionHandler.java
│       ├── ResourceNotFoundException.java
│       ├── BadRequestException.java
│       ├── ConflictException.java
│       └── UnauthorizedException.java
├── src/main/resources/
│   ├── application.properties
│   ├── application-docker.properties
│   └── data.sql
└── src/test/java/com/reservations/api/
    ├── model/
    │   └── ReservationStatusTest.java
    ├── service/
    │   ├── AuthServiceTest.java
    │   ├── ReservationServiceTest.java
    │   └── AvailabilityServiceTest.java
    └── controller/
        ├── AuthControllerTest.java
        ├── PublicRestaurantControllerTest.java
        └── StaffReservationControllerTest.java
```

---

## Chunk 1: Project Scaffolding & Infrastructure

### Task 1: Initialize Maven project with Spring Boot

**Files:**
- Create: `pom.xml`
- Create: `src/main/java/com/reservations/api/RestaurantReservationsApplication.java`
- Create: `src/main/resources/application.properties`
- Create: `src/main/resources/application-docker.properties`

- [ ] **Step 1: Create `pom.xml`**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.1</version>
        <relativePath/>
    </parent>

    <groupId>com.reservations</groupId>
    <artifactId>restaurant-reservations-api</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>Restaurant Reservations API</name>
    <description>Multi-restaurant reservation system</description>

    <properties>
        <java.version>17</java.version>
        <jjwt.version>0.12.3</jjwt.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-api</artifactId>
            <version>${jjwt.version}</version>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-impl</artifactId>
            <version>${jjwt.version}</version>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-jackson</artifactId>
            <version>${jjwt.version}</version>
            <scope>runtime</scope>
        </dependency>

        <!-- Test -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.security</groupId>
            <artifactId>spring-security-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <excludes>
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

- [ ] **Step 2: Create main application class**

```java
// src/main/java/com/reservations/api/RestaurantReservationsApplication.java
package com.reservations.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class RestaurantReservationsApplication {
    public static void main(String[] args) {
        SpringApplication.run(RestaurantReservationsApplication.class, args);
    }
}
```

- [ ] **Step 3: Create `application.properties`**

```properties
# src/main/resources/application.properties
spring.application.name=restaurant-reservations-api
server.port=8080

# PostgreSQL (local dev)
spring.datasource.url=jdbc:postgresql://localhost:5432/reservations_db
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.datasource.driver-class-name=org.postgresql.Driver

# JPA
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.properties.hibernate.format_sql=true

# JWT
app.jwt.secret=dev-secret-key-change-in-production-must-be-at-least-256-bits-long
app.jwt.expiration-ms=86400000
```

- [ ] **Step 4: Create `application-docker.properties`**

```properties
# src/main/resources/application-docker.properties
spring.datasource.url=jdbc:postgresql://db:5432/reservations_db
```

- [ ] **Step 5: Verify project compiles**

Run: `mvn compile -f pom.xml`
Expected: BUILD SUCCESS

- [ ] **Step 6: Commit**

```bash
git add pom.xml src/
git commit -m "chore: initialize Spring Boot project with dependencies"
```

### Task 2: Docker Compose setup

**Files:**
- Create: `Dockerfile`
- Create: `docker-compose.yml`
- Create: `.dockerignore`

- [ ] **Step 1: Create `Dockerfile`**

```dockerfile
# Dockerfile
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn package -DskipTests -B

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

- [ ] **Step 2: Create `docker-compose.yml`**

```yaml
# docker-compose.yml
services:
  db:
    image: postgres:16-alpine
    environment:
      POSTGRES_DB: reservations_db
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
    ports:
      - "5432:5432"
    volumes:
      - pgdata:/var/lib/postgresql/data

  app:
    build: .
    ports:
      - "8080:8080"
    environment:
      SPRING_PROFILES_ACTIVE: docker
    depends_on:
      - db

volumes:
  pgdata:
```

- [ ] **Step 3: Create `.dockerignore`**

```
target/
.git/
.idea/
*.iml
```

- [ ] **Step 4: Create `.gitignore`**

```
target/
*.class
*.jar
*.log
.idea/
*.iml
.DS_Store
```

- [ ] **Step 5: Verify Docker Compose starts**

Run: `docker compose up -d db` then `docker compose logs db`
Expected: PostgreSQL ready to accept connections

Run: `docker compose down`

- [ ] **Step 6: Commit**

```bash
git add Dockerfile docker-compose.yml .dockerignore .gitignore
git commit -m "chore: add Docker Compose with PostgreSQL and multi-stage Dockerfile"
```

---

## Chunk 2: Data Model — Entities, Enums, Repositories

### Task 3: Create enums

**Files:**
- Create: `src/main/java/com/reservations/api/model/ReservationStatus.java`
- Create: `src/main/java/com/reservations/api/model/RoleName.java`

- [ ] **Step 1: Create `ReservationStatus` enum**

```java
package com.reservations.api.model;

public enum ReservationStatus {
    PENDING, CONFIRMED, SEATED, COMPLETED, CANCELLED, NO_SHOW;

    public boolean canTransitionTo(ReservationStatus target) {
        return switch (this) {
            case PENDING -> target == CONFIRMED || target == CANCELLED;
            case CONFIRMED -> target == SEATED || target == CANCELLED || target == NO_SHOW;
            case SEATED -> target == COMPLETED;
            case COMPLETED, CANCELLED, NO_SHOW -> false;
        };
    }
}
```

- [ ] **Step 2: Create `RoleName` enum**

```java
package com.reservations.api.model;

public enum RoleName {
    ROLE_ADMIN, ROLE_MANAGER, ROLE_STAFF
}
```

- [ ] **Step 3: Write test for ReservationStatus transitions**

```java
// src/test/java/com/reservations/api/model/ReservationStatusTest.java
package com.reservations.api.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReservationStatusTest {

    @Test
    void pendingCanTransitionToConfirmedOrCancelled() {
        assertTrue(ReservationStatus.PENDING.canTransitionTo(ReservationStatus.CONFIRMED));
        assertTrue(ReservationStatus.PENDING.canTransitionTo(ReservationStatus.CANCELLED));
        assertFalse(ReservationStatus.PENDING.canTransitionTo(ReservationStatus.SEATED));
        assertFalse(ReservationStatus.PENDING.canTransitionTo(ReservationStatus.COMPLETED));
    }

    @Test
    void confirmedCanTransitionToSeatedCancelledOrNoShow() {
        assertTrue(ReservationStatus.CONFIRMED.canTransitionTo(ReservationStatus.SEATED));
        assertTrue(ReservationStatus.CONFIRMED.canTransitionTo(ReservationStatus.CANCELLED));
        assertTrue(ReservationStatus.CONFIRMED.canTransitionTo(ReservationStatus.NO_SHOW));
        assertFalse(ReservationStatus.CONFIRMED.canTransitionTo(ReservationStatus.PENDING));
    }

    @Test
    void seatedCanOnlyTransitionToCompleted() {
        assertTrue(ReservationStatus.SEATED.canTransitionTo(ReservationStatus.COMPLETED));
        assertFalse(ReservationStatus.SEATED.canTransitionTo(ReservationStatus.CANCELLED));
    }

    @Test
    void terminalStatesCannotTransition() {
        for (ReservationStatus target : ReservationStatus.values()) {
            assertFalse(ReservationStatus.COMPLETED.canTransitionTo(target));
            assertFalse(ReservationStatus.CANCELLED.canTransitionTo(target));
            assertFalse(ReservationStatus.NO_SHOW.canTransitionTo(target));
        }
    }
}
```

- [ ] **Step 4: Run test**

Run: `mvn test -Dtest=ReservationStatusTest -f pom.xml`
Expected: All tests PASS

- [ ] **Step 5: Commit**

```bash
git add src/
git commit -m "feat: add ReservationStatus and RoleName enums with transition logic"
```

### Task 4: Create JPA entities — Restaurant, Section, RestaurantTable

**Files:**
- Create: `src/main/java/com/reservations/api/model/Restaurant.java`
- Create: `src/main/java/com/reservations/api/model/Section.java`
- Create: `src/main/java/com/reservations/api/model/RestaurantTable.java`

- [ ] **Step 1: Create `Restaurant` entity**

```java
package com.reservations.api.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalTime;
import java.time.LocalDateTime;

@Entity
@Table(name = "restaurants")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Restaurant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String address;

    private String phone;
    private String email;

    @Column(nullable = false)
    private String timezone;

    @Column(name = "opening_time", nullable = false)
    private LocalTime openingTime;

    @Column(name = "closing_time", nullable = false)
    private LocalTime closingTime;

    @Column(name = "default_reservation_duration", nullable = false)
    private Integer defaultReservationDuration;

    @Column(name = "created_on")
    private LocalDateTime createdOn;

    @Column(name = "updated_on")
    private LocalDateTime updatedOn;

    @PrePersist
    protected void onCreate() {
        createdOn = LocalDateTime.now();
        updatedOn = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedOn = LocalDateTime.now();
    }
}
```

- [ ] **Step 2: Create `Section` entity**

```java
package com.reservations.api.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "sections")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Section {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(name = "created_on")
    private LocalDateTime createdOn;

    @Column(name = "updated_on")
    private LocalDateTime updatedOn;

    @PrePersist
    protected void onCreate() {
        createdOn = LocalDateTime.now();
        updatedOn = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedOn = LocalDateTime.now();
    }
}
```

- [ ] **Step 3: Create `RestaurantTable` entity**

```java
package com.reservations.api.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "restaurant_tables",
       uniqueConstraints = @UniqueConstraint(columnNames = {"restaurant_id", "table_number"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RestaurantTable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "section_id", nullable = false)
    private Section section;

    @Column(name = "table_number", nullable = false)
    private String tableNumber;

    @Column(nullable = false)
    private Integer capacity;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "created_on")
    private LocalDateTime createdOn;

    @Column(name = "updated_on")
    private LocalDateTime updatedOn;

    @PrePersist
    protected void onCreate() {
        createdOn = LocalDateTime.now();
        updatedOn = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedOn = LocalDateTime.now();
    }
}
```

- [ ] **Step 4: Commit**

```bash
git add src/
git commit -m "feat: add Restaurant, Section, RestaurantTable entities"
```

### Task 5: Create JPA entities — Reservation, User, Role

**Files:**
- Create: `src/main/java/com/reservations/api/model/Reservation.java`
- Create: `src/main/java/com/reservations/api/model/User.java`
- Create: `src/main/java/com/reservations/api/model/Role.java`

- [ ] **Step 1: Create `Reservation` entity**

```java
package com.reservations.api.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "table_id")
    private RestaurantTable table;

    @Column(name = "confirmation_code", nullable = false, unique = true)
    private String confirmationCode;

    @Column(name = "guest_name", nullable = false)
    private String guestName;

    @Column(name = "guest_phone")
    private String guestPhone;

    @Column(name = "guest_email")
    private String guestEmail;

    @Column(name = "party_size", nullable = false)
    private Integer partySize;

    @Column(name = "reservation_date", nullable = false)
    private LocalDate reservationDate;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ReservationStatus status = ReservationStatus.PENDING;

    private String notes;

    @Column(name = "created_on")
    private LocalDateTime createdOn;

    @Column(name = "updated_on")
    private LocalDateTime updatedOn;

    @PrePersist
    protected void onCreate() {
        createdOn = LocalDateTime.now();
        updatedOn = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedOn = LocalDateTime.now();
    }
}
```

- [ ] **Step 2: Create `Role` entity**

```java
package com.reservations.api.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "roles")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true)
    private RoleName name;
}
```

- [ ] **Step 3: Create `User` entity**

```java
package com.reservations.api.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(name = "full_name")
    private String fullName;

    @Column(nullable = false)
    @Builder.Default
    private Boolean enabled = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restaurant_id")
    private Restaurant restaurant;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id"))
    @Builder.Default
    private Set<Role> roles = new HashSet<>();

    @Column(name = "created_on")
    private LocalDateTime createdOn;

    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    @PrePersist
    protected void onCreate() {
        createdOn = LocalDateTime.now();
    }
}
```

- [ ] **Step 4: Commit**

```bash
git add src/
git commit -m "feat: add Reservation, User, Role entities"
```

### Task 6: Create repositories

**Files:**
- Create: `src/main/java/com/reservations/api/repository/RestaurantRepository.java`
- Create: `src/main/java/com/reservations/api/repository/SectionRepository.java`
- Create: `src/main/java/com/reservations/api/repository/RestaurantTableRepository.java`
- Create: `src/main/java/com/reservations/api/repository/ReservationRepository.java`
- Create: `src/main/java/com/reservations/api/repository/UserRepository.java`
- Create: `src/main/java/com/reservations/api/repository/RoleRepository.java`

- [ ] **Step 1: Create all repositories**

```java
// RestaurantRepository.java
package com.reservations.api.repository;

import com.reservations.api.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
}
```

```java
// SectionRepository.java
package com.reservations.api.repository;

import com.reservations.api.model.Section;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SectionRepository extends JpaRepository<Section, Long> {
    Page<Section> findByRestaurantId(Long restaurantId, Pageable pageable);
}
```

```java
// RestaurantTableRepository.java
package com.reservations.api.repository;

import com.reservations.api.model.RestaurantTable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {
    Page<RestaurantTable> findByRestaurantId(Long restaurantId, Pageable pageable);
    List<RestaurantTable> findByRestaurantIdAndIsActiveTrue(Long restaurantId);
    boolean existsByRestaurantIdAndTableNumber(Long restaurantId, String tableNumber);
    boolean existsBySectionId(Long sectionId);
}
```

```java
// ReservationRepository.java
package com.reservations.api.repository;

import com.reservations.api.model.Reservation;
import com.reservations.api.model.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    Optional<Reservation> findByConfirmationCode(String confirmationCode);

    Page<Reservation> findByRestaurantId(Long restaurantId, Pageable pageable);

    Page<Reservation> findByRestaurantIdAndReservationDate(Long restaurantId, LocalDate date, Pageable pageable);

    Page<Reservation> findByRestaurantIdAndStatus(Long restaurantId, ReservationStatus status, Pageable pageable);

    Page<Reservation> findByRestaurantIdAndReservationDateAndStatus(
            Long restaurantId, LocalDate date, ReservationStatus status, Pageable pageable);

    @Query("SELECT r FROM Reservation r WHERE r.table.id = :tableId " +
           "AND r.reservationDate = :date " +
           "AND r.status IN :statuses " +
           "AND r.startTime < :endTime AND r.endTime > :startTime")
    List<Reservation> findConflictingReservations(
            @Param("tableId") Long tableId,
            @Param("date") LocalDate date,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("statuses") List<ReservationStatus> statuses);

    @Query("SELECT r FROM Reservation r WHERE r.restaurant.id = :restaurantId " +
           "AND r.reservationDate = :date " +
           "AND r.status IN :statuses")
    List<Reservation> findByRestaurantIdAndDateAndStatuses(
            @Param("restaurantId") Long restaurantId,
            @Param("date") LocalDate date,
            @Param("statuses") List<ReservationStatus> statuses);

    boolean existsByTableIdAndReservationDateGreaterThanEqualAndStatusIn(
            Long tableId, LocalDate date, List<ReservationStatus> statuses);
}
```

```java
// UserRepository.java
package com.reservations.api.repository;

import com.reservations.api.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}
```

```java
// RoleRepository.java
package com.reservations.api.repository;

import com.reservations.api.model.Role;
import com.reservations.api.model.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleName name);
}
```

- [ ] **Step 2: Commit**

```bash
git add src/
git commit -m "feat: add all JPA repositories with custom queries"
```

---

## Chunk 3: Exception Handling & DTOs

### Task 7: Create exception classes and global handler

**Files:**
- Create: `src/main/java/com/reservations/api/exception/ResourceNotFoundException.java`
- Create: `src/main/java/com/reservations/api/exception/BadRequestException.java`
- Create: `src/main/java/com/reservations/api/exception/ConflictException.java`
- Create: `src/main/java/com/reservations/api/exception/UnauthorizedException.java`
- Create: `src/main/java/com/reservations/api/exception/GlobalExceptionHandler.java`

- [ ] **Step 1: Create exception classes**

```java
// ResourceNotFoundException.java
package com.reservations.api.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
```

```java
// BadRequestException.java
package com.reservations.api.exception;

public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
```

```java
// ConflictException.java
package com.reservations.api.exception;

public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
```

```java
// UnauthorizedException.java
package com.reservations.api.exception;

public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
        super(message);
    }
}
```

- [ ] **Step 2: Create `GlobalExceptionHandler`**

```java
package com.reservations.api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(ResourceNotFoundException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<Map<String, Object>> handleBadRequest(BadRequestException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<Map<String, Object>> handleConflict(ConflictException ex) {
        return buildResponse(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<Map<String, Object>> handleUnauthorized(UnauthorizedException ex) {
        return buildResponse(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String message = error.getDefaultMessage();
            errors.put(fieldName, message);
        });
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("errors", errors);
        return ResponseEntity.badRequest().body(body);
    }

    private ResponseEntity<Map<String, Object>> buildResponse(HttpStatus status, String message) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status.value());
        body.put("message", message);
        return new ResponseEntity<>(body, status);
    }
}
```

- [ ] **Step 3: Commit**

```bash
git add src/
git commit -m "feat: add exception classes and global exception handler"
```

### Task 8: Create DTOs

**Files:**
- Create all DTOs in `src/main/java/com/reservations/api/dto/`

- [ ] **Step 1: Create auth DTOs**

```java
// LoginRequest.java
package com.reservations.api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {
    @NotBlank private String username;
    @NotBlank private String password;
}
```

```java
// LoginResponse.java
package com.reservations.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data @AllArgsConstructor
public class LoginResponse {
    private String token;
    private String username;
    private String fullName;
}
```

```java
// RegisterRequest.java
package com.reservations.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank private String username;
    @NotBlank @Email private String email;
    @NotBlank private String password;
    @NotBlank private String fullName;
    private Long restaurantId;
    @NotBlank private String role;
}
```

- [ ] **Step 2: Create restaurant & section DTOs**

```java
// RestaurantRequest.java
package com.reservations.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalTime;

@Data
public class RestaurantRequest {
    @NotBlank private String name;
    @NotBlank private String address;
    private String phone;
    private String email;
    @NotBlank private String timezone;
    @NotNull private LocalTime openingTime;
    @NotNull private LocalTime closingTime;
    @NotNull private Integer defaultReservationDuration;
}
```

```java
// RestaurantResponse.java
package com.reservations.api.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalTime;

@Data @Builder
public class RestaurantResponse {
    private Long id;
    private String name;
    private String address;
    private String phone;
    private String email;
    private String timezone;
    private LocalTime openingTime;
    private LocalTime closingTime;
    private Integer defaultReservationDuration;
}
```

```java
// SectionRequest.java
package com.reservations.api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SectionRequest {
    @NotBlank private String name;
    private String description;
}
```

```java
// SectionResponse.java
package com.reservations.api.dto;

import lombok.Builder;
import lombok.Data;

@Data @Builder
public class SectionResponse {
    private Long id;
    private Long restaurantId;
    private String name;
    private String description;
}
```

- [ ] **Step 3: Create table DTOs**

```java
// TableRequest.java
package com.reservations.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TableRequest {
    @NotNull private Long sectionId;
    @NotBlank private String tableNumber;
    @NotNull @Min(1) private Integer capacity;
    private Boolean isActive;
}
```

```java
// TableResponse.java
package com.reservations.api.dto;

import lombok.Builder;
import lombok.Data;

@Data @Builder
public class TableResponse {
    private Long id;
    private Long restaurantId;
    private Long sectionId;
    private String sectionName;
    private String tableNumber;
    private Integer capacity;
    private Boolean isActive;
}
```

- [ ] **Step 4: Create reservation DTOs**

```java
// ReservationRequest.java
package com.reservations.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class ReservationRequest {
    private Long restaurantId;
    @NotBlank private String guestName;
    private String guestPhone;
    private String guestEmail;
    @NotNull @Min(1) private Integer partySize;
    @NotNull private LocalDate reservationDate;
    @NotNull private LocalTime startTime;
    private String notes;
}
```

```java
// ReservationResponse.java
package com.reservations.api.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

@Data @Builder
public class ReservationResponse {
    private Long id;
    private Long restaurantId;
    private String restaurantName;
    private Long tableId;
    private String tableNumber;
    private String confirmationCode;
    private String guestName;
    private String guestPhone;
    private String guestEmail;
    private Integer partySize;
    private LocalDate reservationDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String status;
    private String notes;
    private LocalDateTime createdOn;
}
```

```java
// StatusChangeRequest.java
package com.reservations.api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class StatusChangeRequest {
    @NotBlank private String status;
}
```

- [ ] **Step 5: Create availability and paged response DTOs**

```java
// AvailabilityResponse.java
package com.reservations.api.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalTime;
import java.util.List;

@Data @Builder
public class AvailabilityResponse {
    private Long restaurantId;
    private String date;
    private Integer partySize;
    private List<TimeSlot> availableSlots;

    @Data @Builder
    public static class TimeSlot {
        private LocalTime startTime;
        private LocalTime endTime;
    }
}
```

```java
// PagedResponse.java
package com.reservations.api.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data @Builder
public class PagedResponse<T> {
    private List<T> content;
    private int currentPage;
    private int totalPages;
    private long totalElements;
}
```

- [ ] **Step 6: Commit**

```bash
git add src/
git commit -m "feat: add all request/response DTOs"
```

---

## Chunk 4: Security — JWT & Authentication

### Task 9: Create JWT infrastructure

**Files:**
- Create: `src/main/java/com/reservations/api/security/JwtTokenProvider.java`
- Create: `src/main/java/com/reservations/api/security/JwtAuthenticationFilter.java`
- Create: `src/main/java/com/reservations/api/security/JwtAuthenticationEntryPoint.java`
- Create: `src/main/java/com/reservations/api/security/CustomUserDetailsService.java`

- [ ] **Step 1: Create `JwtTokenProvider`**

```java
package com.reservations.api.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtTokenProvider {

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.expiration-ms}")
    private long jwtExpirationMs;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(Authentication authentication) {
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

        return Jwts.builder()
                .subject(userDetails.getUsername())
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
    }

    public String getUsernameFromToken(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser().verifyWith(getSigningKey()).build().parseSignedClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}
```

- [ ] **Step 2: Create `JwtAuthenticationFilter`**

```java
package com.reservations.api.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider tokenProvider;
    private final CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = getTokenFromRequest(request);
        if (StringUtils.hasText(token) && tokenProvider.validateToken(token)) {
            String username = tokenProvider.getUsernameFromToken(token);
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authToken);
        }
        filterChain.doFilter(request, response);
    }

    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
```

- [ ] **Step 3: Create `JwtAuthenticationEntryPoint`**

```java
package com.reservations.api.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
    }
}
```

- [ ] **Step 4: Create `CustomUserDetailsService`**

```java
package com.reservations.api.security;

import com.reservations.api.model.User;
import com.reservations.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                user.getEnabled(),
                true, true, true,
                user.getRoles().stream()
                        .map(role -> new SimpleGrantedAuthority(role.getName().name()))
                        .collect(Collectors.toList())
        );
    }
}
```

- [ ] **Step 5: Create `SecurityUtils`**

```java
package com.reservations.api.security;

import com.reservations.api.model.RoleName;
import com.reservations.api.model.User;
import com.reservations.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SecurityUtils {

    private final UserRepository userRepository;

    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("Current user not found"));
    }

    public boolean isAdmin() {
        User user = getCurrentUser();
        return user.getRoles().stream()
                .anyMatch(r -> r.getName() == RoleName.ROLE_ADMIN);
    }

    /**
     * Returns the restaurant ID the current user is scoped to.
     * Returns null for ADMIN users (access to all restaurants).
     */
    public Long getRestaurantScope() {
        User user = getCurrentUser();
        if (user.getRoles().stream().anyMatch(r -> r.getName() == RoleName.ROLE_ADMIN)) {
            return null;
        }
        if (user.getRestaurant() == null) {
            throw new RuntimeException("Non-admin user must be assigned to a restaurant");
        }
        return user.getRestaurant().getId();
    }
}
```

- [ ] **Step 6: Commit**

```bash
git add src/
git commit -m "feat: add JWT security infrastructure with SecurityUtils"
```

### Task 10: Create SecurityConfig

**Files:**
- Create: `src/main/java/com/reservations/api/config/SecurityConfig.java`
- Create: `src/main/java/com/reservations/api/config/CorsConfig.java`

- [ ] **Step 1: Create `SecurityConfig`**

```java
package com.reservations.api.config;

import com.reservations.api.security.JwtAuthenticationEntryPoint;
import com.reservations.api.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationEntryPoint entryPoint;
    private final JwtAuthenticationFilter jwtFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
            .exceptionHandling(ex -> ex.authenticationEntryPoint(entryPoint))
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/restaurants/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/restaurants/*/reservations").permitAll()
                .requestMatchers("/api/reservations/**").permitAll()
                .requestMatchers("/api/staff/**").authenticated()
                .anyRequest().authenticated()
            );
        http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

- [ ] **Step 2: Create `CorsConfig`**

```java
package com.reservations.api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("*"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
}
```

- [ ] **Step 3: Commit**

```bash
git add src/
git commit -m "feat: add SecurityConfig and CorsConfig"
```

### Task 11: Create AuthService and AuthController

**Files:**
- Create: `src/main/java/com/reservations/api/service/AuthService.java`
- Create: `src/main/java/com/reservations/api/controller/AuthController.java`
- Test: `src/test/java/com/reservations/api/service/AuthServiceTest.java`

- [ ] **Step 1: Write failing test for AuthService**

```java
// src/test/java/com/reservations/api/service/AuthServiceTest.java
package com.reservations.api.service;

import com.reservations.api.dto.LoginRequest;
import com.reservations.api.dto.LoginResponse;
import com.reservations.api.dto.RegisterRequest;
import com.reservations.api.exception.BadRequestException;
import com.reservations.api.model.*;
import com.reservations.api.repository.RoleRepository;
import com.reservations.api.repository.UserRepository;
import com.reservations.api.security.JwtTokenProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private AuthenticationManager authenticationManager;
    @Mock private UserRepository userRepository;
    @Mock private RoleRepository roleRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtTokenProvider tokenProvider;

    @InjectMocks private AuthService authService;

    @Test
    void login_returnsTokenAndUserInfo() {
        LoginRequest request = new LoginRequest();
        request.setUsername("admin");
        request.setPassword("password");

        Authentication auth = mock(Authentication.class);
        var userDetails = org.springframework.security.core.userdetails.User
                .withUsername("admin").password("encoded").authorities("ROLE_ADMIN").build();
        when(auth.getPrincipal()).thenReturn(userDetails);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(auth);
        when(tokenProvider.generateToken(auth)).thenReturn("jwt-token");

        User user = User.builder().username("admin").fullName("Admin User").build();
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(user));

        LoginResponse response = authService.login(request);

        assertEquals("jwt-token", response.getToken());
        assertEquals("admin", response.getUsername());
        assertEquals("Admin User", response.getFullName());
    }

    @Test
    void register_throwsWhenUsernameExists() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("existing");
        request.setEmail("new@test.com");
        request.setPassword("pass");
        request.setFullName("Test");
        request.setRole("ROLE_STAFF");

        when(userRepository.existsByUsername("existing")).thenReturn(true);

        assertThrows(BadRequestException.class, () -> authService.register(request));
    }

    @Test
    void register_createsUserWithRole() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("newuser");
        request.setEmail("new@test.com");
        request.setPassword("pass");
        request.setFullName("New User");
        request.setRole("ROLE_STAFF");

        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("new@test.com")).thenReturn(false);
        when(passwordEncoder.encode("pass")).thenReturn("encoded");
        Role role = Role.builder().id(1L).name(RoleName.ROLE_STAFF).build();
        when(roleRepository.findByName(RoleName.ROLE_STAFF)).thenReturn(Optional.of(role));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        authService.register(request);

        verify(userRepository).save(any(User.class));
    }
}
```

- [ ] **Step 2: Create `AuthService`**

```java
package com.reservations.api.service;

import com.reservations.api.dto.LoginRequest;
import com.reservations.api.dto.LoginResponse;
import com.reservations.api.dto.RegisterRequest;
import com.reservations.api.exception.BadRequestException;
import com.reservations.api.exception.ResourceNotFoundException;
import com.reservations.api.model.*;
import com.reservations.api.repository.RestaurantRepository;
import com.reservations.api.repository.RoleRepository;
import com.reservations.api.repository.UserRepository;
import com.reservations.api.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RestaurantRepository restaurantRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    public LoginResponse login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        String token = tokenProvider.generateToken(auth);
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return new LoginResponse(token, user.getUsername(), user.getFullName());
    }

    public void register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("Username already exists");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already exists");
        }

        RoleName roleName = RoleName.valueOf(request.getRole());
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + request.getRole()));

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .enabled(true)
                .build();
        user.getRoles().add(role);

        if (request.getRestaurantId() != null) {
            Restaurant restaurant = restaurantRepository.findById(request.getRestaurantId())
                    .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));
            user.setRestaurant(restaurant);
        }

        userRepository.save(user);
    }
}
```

- [ ] **Step 3: Run tests**

Run: `mvn test -Dtest=AuthServiceTest -f pom.xml`
Expected: All tests PASS

- [ ] **Step 4: Create `AuthController`**

```java
package com.reservations.api.controller;

import com.reservations.api.dto.LoginRequest;
import com.reservations.api.dto.LoginResponse;
import com.reservations.api.dto.RegisterRequest;
import com.reservations.api.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/register")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
```

- [ ] **Step 5: Commit**

```bash
git add src/
git commit -m "feat: add AuthService and AuthController with login and registration"
```

---

## Chunk 5: Restaurant, Section, Table Services & Controllers

### Task 12: RestaurantService and controllers

**Files:**
- Create: `src/main/java/com/reservations/api/service/RestaurantService.java`
- Create: `src/main/java/com/reservations/api/controller/PublicRestaurantController.java`
- Create: `src/main/java/com/reservations/api/controller/StaffRestaurantController.java`

- [ ] **Step 1: Create `RestaurantService`**

```java
package com.reservations.api.service;

import com.reservations.api.dto.PagedResponse;
import com.reservations.api.dto.RestaurantRequest;
import com.reservations.api.dto.RestaurantResponse;
import com.reservations.api.exception.ResourceNotFoundException;
import com.reservations.api.model.Restaurant;
import com.reservations.api.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;

    public PagedResponse<RestaurantResponse> listRestaurants(int page, int size) {
        Page<Restaurant> restaurants = restaurantRepository.findAll(PageRequest.of(page, size));
        return PagedResponse.<RestaurantResponse>builder()
                .content(restaurants.getContent().stream().map(this::toResponse).toList())
                .currentPage(restaurants.getNumber())
                .totalPages(restaurants.getTotalPages())
                .totalElements(restaurants.getTotalElements())
                .build();
    }

    public RestaurantResponse getRestaurant(Long id) {
        return toResponse(findById(id));
    }

    public RestaurantResponse createRestaurant(RestaurantRequest request) {
        Restaurant restaurant = Restaurant.builder()
                .name(request.getName())
                .address(request.getAddress())
                .phone(request.getPhone())
                .email(request.getEmail())
                .timezone(request.getTimezone())
                .openingTime(request.getOpeningTime())
                .closingTime(request.getClosingTime())
                .defaultReservationDuration(request.getDefaultReservationDuration())
                .build();
        return toResponse(restaurantRepository.save(restaurant));
    }

    public RestaurantResponse updateRestaurant(Long id, RestaurantRequest request) {
        Restaurant restaurant = findById(id);
        restaurant.setName(request.getName());
        restaurant.setAddress(request.getAddress());
        restaurant.setPhone(request.getPhone());
        restaurant.setEmail(request.getEmail());
        restaurant.setTimezone(request.getTimezone());
        restaurant.setOpeningTime(request.getOpeningTime());
        restaurant.setClosingTime(request.getClosingTime());
        restaurant.setDefaultReservationDuration(request.getDefaultReservationDuration());
        return toResponse(restaurantRepository.save(restaurant));
    }

    public Restaurant findById(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
    }

    private RestaurantResponse toResponse(Restaurant r) {
        return RestaurantResponse.builder()
                .id(r.getId())
                .name(r.getName())
                .address(r.getAddress())
                .phone(r.getPhone())
                .email(r.getEmail())
                .timezone(r.getTimezone())
                .openingTime(r.getOpeningTime())
                .closingTime(r.getClosingTime())
                .defaultReservationDuration(r.getDefaultReservationDuration())
                .build();
    }
}
```

- [ ] **Step 2: Create `PublicRestaurantController`**

```java
package com.reservations.api.controller;

import com.reservations.api.dto.PagedResponse;
import com.reservations.api.dto.RestaurantResponse;
import com.reservations.api.service.RestaurantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/restaurants")
@RequiredArgsConstructor
public class PublicRestaurantController {

    private final RestaurantService restaurantService;

    @GetMapping
    public ResponseEntity<PagedResponse<RestaurantResponse>> listRestaurants(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(restaurantService.listRestaurants(page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurant(@PathVariable Long id) {
        return ResponseEntity.ok(restaurantService.getRestaurant(id));
    }
}
```

- [ ] **Step 3: Create `StaffRestaurantController`**

```java
package com.reservations.api.controller;

import com.reservations.api.dto.RestaurantRequest;
import com.reservations.api.dto.RestaurantResponse;
import com.reservations.api.service.RestaurantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/staff/restaurants")
@RequiredArgsConstructor
public class StaffRestaurantController {

    private final RestaurantService restaurantService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RestaurantResponse> createRestaurant(@Valid @RequestBody RestaurantRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(restaurantService.createRestaurant(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<RestaurantResponse> updateRestaurant(
            @PathVariable Long id, @Valid @RequestBody RestaurantRequest request) {
        return ResponseEntity.ok(restaurantService.updateRestaurant(id, request));
    }
}
```

- [ ] **Step 4: Commit**

```bash
git add src/
git commit -m "feat: add RestaurantService with public and staff controllers"
```

### Task 13: SectionService and StaffSectionController

**Files:**
- Create: `src/main/java/com/reservations/api/service/SectionService.java`
- Create: `src/main/java/com/reservations/api/controller/StaffSectionController.java`

- [ ] **Step 1: Create `SectionService`**

```java
package com.reservations.api.service;

import com.reservations.api.dto.PagedResponse;
import com.reservations.api.dto.SectionRequest;
import com.reservations.api.dto.SectionResponse;
import com.reservations.api.exception.ConflictException;
import com.reservations.api.exception.ResourceNotFoundException;
import com.reservations.api.model.Restaurant;
import com.reservations.api.model.Section;
import com.reservations.api.repository.RestaurantTableRepository;
import com.reservations.api.repository.SectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SectionService {

    private final SectionRepository sectionRepository;
    private final RestaurantTableRepository tableRepository;
    private final RestaurantService restaurantService;

    public PagedResponse<SectionResponse> listSections(Long restaurantId, int page, int size) {
        Page<Section> sections = sectionRepository.findByRestaurantId(restaurantId, PageRequest.of(page, size));
        return PagedResponse.<SectionResponse>builder()
                .content(sections.getContent().stream().map(this::toResponse).toList())
                .currentPage(sections.getNumber())
                .totalPages(sections.getTotalPages())
                .totalElements(sections.getTotalElements())
                .build();
    }

    public SectionResponse createSection(Long restaurantId, SectionRequest request) {
        Restaurant restaurant = restaurantService.findById(restaurantId);
        Section section = Section.builder()
                .restaurant(restaurant)
                .name(request.getName())
                .description(request.getDescription())
                .build();
        return toResponse(sectionRepository.save(section));
    }

    public SectionResponse updateSection(Long id, SectionRequest request) {
        Section section = findById(id);
        section.setName(request.getName());
        section.setDescription(request.getDescription());
        return toResponse(sectionRepository.save(section));
    }

    public void deleteSection(Long id) {
        Section section = findById(id);
        if (tableRepository.existsBySectionId(id)) {
            throw new ConflictException("Cannot delete section with existing tables");
        }
        sectionRepository.delete(section);
    }

    public Section findById(Long id) {
        return sectionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found with id: " + id));
    }

    private SectionResponse toResponse(Section s) {
        return SectionResponse.builder()
                .id(s.getId())
                .restaurantId(s.getRestaurant().getId())
                .name(s.getName())
                .description(s.getDescription())
                .build();
    }
}
```

- [ ] **Step 2: Create `StaffSectionController`**

```java
package com.reservations.api.controller;

import com.reservations.api.dto.PagedResponse;
import com.reservations.api.dto.SectionRequest;
import com.reservations.api.dto.SectionResponse;
import com.reservations.api.service.SectionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/staff")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
public class StaffSectionController {

    private final SectionService sectionService;

    @GetMapping("/restaurants/{restaurantId}/sections")
    public ResponseEntity<PagedResponse<SectionResponse>> listSections(
            @PathVariable Long restaurantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(sectionService.listSections(restaurantId, page, size));
    }

    @PostMapping("/restaurants/{restaurantId}/sections")
    public ResponseEntity<SectionResponse> createSection(
            @PathVariable Long restaurantId, @Valid @RequestBody SectionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(sectionService.createSection(restaurantId, request));
    }

    @PutMapping("/sections/{id}")
    public ResponseEntity<SectionResponse> updateSection(
            @PathVariable Long id, @Valid @RequestBody SectionRequest request) {
        return ResponseEntity.ok(sectionService.updateSection(id, request));
    }

    @DeleteMapping("/sections/{id}")
    public ResponseEntity<Void> deleteSection(@PathVariable Long id) {
        sectionService.deleteSection(id);
        return ResponseEntity.noContent().build();
    }
}
```

- [ ] **Step 3: Commit**

```bash
git add src/
git commit -m "feat: add SectionService and StaffSectionController"
```

### Task 14: TableService and StaffTableController

**Files:**
- Create: `src/main/java/com/reservations/api/service/TableService.java`
- Create: `src/main/java/com/reservations/api/controller/StaffTableController.java`

- [ ] **Step 1: Create `TableService`**

```java
package com.reservations.api.service;

import com.reservations.api.dto.PagedResponse;
import com.reservations.api.dto.TableRequest;
import com.reservations.api.dto.TableResponse;
import com.reservations.api.exception.BadRequestException;
import com.reservations.api.exception.ConflictException;
import com.reservations.api.exception.ResourceNotFoundException;
import com.reservations.api.model.ReservationStatus;
import com.reservations.api.model.Restaurant;
import com.reservations.api.model.RestaurantTable;
import com.reservations.api.model.Section;
import com.reservations.api.repository.ReservationRepository;
import com.reservations.api.repository.RestaurantTableRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TableService {

    private final RestaurantTableRepository tableRepository;
    private final ReservationRepository reservationRepository;
    private final RestaurantService restaurantService;
    private final SectionService sectionService;

    public PagedResponse<TableResponse> listTables(Long restaurantId, int page, int size) {
        Page<RestaurantTable> tables = tableRepository.findByRestaurantId(restaurantId, PageRequest.of(page, size));
        return PagedResponse.<TableResponse>builder()
                .content(tables.getContent().stream().map(this::toResponse).toList())
                .currentPage(tables.getNumber())
                .totalPages(tables.getTotalPages())
                .totalElements(tables.getTotalElements())
                .build();
    }

    public TableResponse createTable(Long restaurantId, TableRequest request) {
        Restaurant restaurant = restaurantService.findById(restaurantId);
        Section section = sectionService.findById(request.getSectionId());

        if (!section.getRestaurant().getId().equals(restaurantId)) {
            throw new BadRequestException("Section does not belong to this restaurant");
        }
        if (tableRepository.existsByRestaurantIdAndTableNumber(restaurantId, request.getTableNumber())) {
            throw new ConflictException("Table number already exists in this restaurant");
        }

        RestaurantTable table = RestaurantTable.builder()
                .restaurant(restaurant)
                .section(section)
                .tableNumber(request.getTableNumber())
                .capacity(request.getCapacity())
                .isActive(request.getIsActive() != null ? request.getIsActive() : true)
                .build();
        return toResponse(tableRepository.save(table));
    }

    public TableResponse updateTable(Long id, TableRequest request) {
        RestaurantTable table = findById(id);
        if (request.getSectionId() != null) {
            Section section = sectionService.findById(request.getSectionId());
            if (!section.getRestaurant().getId().equals(table.getRestaurant().getId())) {
                throw new BadRequestException("Section does not belong to this restaurant");
            }
            table.setSection(section);
        }
        if (request.getTableNumber() != null) {
            if (!request.getTableNumber().equals(table.getTableNumber()) &&
                tableRepository.existsByRestaurantIdAndTableNumber(table.getRestaurant().getId(), request.getTableNumber())) {
                throw new ConflictException("Table number already exists in this restaurant");
            }
            table.setTableNumber(request.getTableNumber());
        }
        if (request.getCapacity() != null) table.setCapacity(request.getCapacity());
        if (request.getIsActive() != null) table.setIsActive(request.getIsActive());
        return toResponse(tableRepository.save(table));
    }

    public void deleteTable(Long id) {
        RestaurantTable table = findById(id);
        List<ReservationStatus> activeStatuses = List.of(
                ReservationStatus.PENDING, ReservationStatus.CONFIRMED, ReservationStatus.SEATED);
        if (reservationRepository.existsByTableIdAndReservationDateGreaterThanEqualAndStatusIn(
                id, LocalDate.now(), activeStatuses)) {
            throw new ConflictException("Cannot delete table with future active reservations");
        }
        tableRepository.delete(table);
    }

    public RestaurantTable findById(Long id) {
        return tableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found with id: " + id));
    }

    private TableResponse toResponse(RestaurantTable t) {
        return TableResponse.builder()
                .id(t.getId())
                .restaurantId(t.getRestaurant().getId())
                .sectionId(t.getSection().getId())
                .sectionName(t.getSection().getName())
                .tableNumber(t.getTableNumber())
                .capacity(t.getCapacity())
                .isActive(t.getIsActive())
                .build();
    }
}
```

- [ ] **Step 2: Create `StaffTableController`**

```java
package com.reservations.api.controller;

import com.reservations.api.dto.PagedResponse;
import com.reservations.api.dto.TableRequest;
import com.reservations.api.dto.TableResponse;
import com.reservations.api.service.TableService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/staff")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
public class StaffTableController {

    private final TableService tableService;

    @GetMapping("/restaurants/{restaurantId}/tables")
    public ResponseEntity<PagedResponse<TableResponse>> listTables(
            @PathVariable Long restaurantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(tableService.listTables(restaurantId, page, size));
    }

    @PostMapping("/restaurants/{restaurantId}/tables")
    public ResponseEntity<TableResponse> createTable(
            @PathVariable Long restaurantId, @Valid @RequestBody TableRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tableService.createTable(restaurantId, request));
    }

    @PutMapping("/tables/{id}")
    public ResponseEntity<TableResponse> updateTable(
            @PathVariable Long id, @Valid @RequestBody TableRequest request) {
        return ResponseEntity.ok(tableService.updateTable(id, request));
    }

    @DeleteMapping("/tables/{id}")
    public ResponseEntity<Void> deleteTable(@PathVariable Long id) {
        tableService.deleteTable(id);
        return ResponseEntity.noContent().build();
    }
}
```

- [ ] **Step 3: Commit**

```bash
git add src/
git commit -m "feat: add TableService and StaffTableController with delete protection"
```

---

## Chunk 6: Core Reservation Logic — Auto-Assignment, Availability, CRUD

### Task 15: ReservationService with auto-assignment (TDD)

**Files:**
- Create: `src/main/java/com/reservations/api/service/ReservationService.java`
- Test: `src/test/java/com/reservations/api/service/ReservationServiceTest.java`

- [ ] **Step 1: Write failing tests for reservation creation and auto-assignment**

```java
// src/test/java/com/reservations/api/service/ReservationServiceTest.java
package com.reservations.api.service;

import com.reservations.api.dto.ReservationRequest;
import com.reservations.api.dto.ReservationResponse;
import com.reservations.api.exception.BadRequestException;
import com.reservations.api.model.*;
import com.reservations.api.repository.ReservationRepository;
import com.reservations.api.repository.RestaurantTableRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock private ReservationRepository reservationRepository;
    @Mock private RestaurantTableRepository tableRepository;
    @Mock private RestaurantService restaurantService;

    @InjectMocks private ReservationService reservationService;

    private Restaurant restaurant;
    private Section section;
    private RestaurantTable table2Seats;
    private RestaurantTable table4Seats;

    @BeforeEach
    void setUp() {
        restaurant = Restaurant.builder()
                .id(1L).name("Test Restaurant")
                .openingTime(LocalTime.of(10, 0))
                .closingTime(LocalTime.of(22, 0))
                .defaultReservationDuration(90)
                .timezone("America/Santo_Domingo")
                .build();

        section = Section.builder().id(1L).restaurant(restaurant).name("Main").build();

        table2Seats = RestaurantTable.builder()
                .id(1L).restaurant(restaurant).section(section)
                .tableNumber("T1").capacity(2).isActive(true).build();

        table4Seats = RestaurantTable.builder()
                .id(2L).restaurant(restaurant).section(section)
                .tableNumber("T2").capacity(4).isActive(true).build();
    }

    @Test
    void createReservation_assignsSmallestAvailableTable() {
        ReservationRequest request = new ReservationRequest();
        request.setGuestName("John");
        request.setGuestPhone("555-1234");
        request.setPartySize(2);
        request.setReservationDate(LocalDate.now().plusDays(1));
        request.setStartTime(LocalTime.of(12, 0));

        when(restaurantService.findById(1L)).thenReturn(restaurant);
        when(tableRepository.findByRestaurantIdAndIsActiveTrue(1L))
                .thenReturn(List.of(table2Seats, table4Seats));
        when(reservationRepository.findConflictingReservations(anyLong(), any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> {
            Reservation r = inv.getArgument(0);
            r.setId(1L);
            return r;
        });

        ReservationResponse response = reservationService.createReservation(1L, request);

        assertEquals("CONFIRMED", response.getStatus());
        assertEquals("T1", response.getTableNumber());
        assertNotNull(response.getConfirmationCode());
    }

    @Test
    void createReservation_pendingWhenNoTableAvailable() {
        ReservationRequest request = new ReservationRequest();
        request.setGuestName("John");
        request.setGuestPhone("555-1234");
        request.setPartySize(6);
        request.setReservationDate(LocalDate.now().plusDays(1));
        request.setStartTime(LocalTime.of(12, 0));

        when(restaurantService.findById(1L)).thenReturn(restaurant);
        when(tableRepository.findByRestaurantIdAndIsActiveTrue(1L))
                .thenReturn(List.of(table2Seats, table4Seats));

        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> {
            Reservation r = inv.getArgument(0);
            r.setId(1L);
            return r;
        });

        ReservationResponse response = reservationService.createReservation(1L, request);

        assertEquals("PENDING", response.getStatus());
        assertNull(response.getTableNumber());
    }

    @Test
    void createReservation_rejectsStartTimeOutsideOperatingHours() {
        ReservationRequest request = new ReservationRequest();
        request.setGuestName("John");
        request.setGuestPhone("555-1234");
        request.setPartySize(2);
        request.setReservationDate(LocalDate.now().plusDays(1));
        request.setStartTime(LocalTime.of(23, 0));

        when(restaurantService.findById(1L)).thenReturn(restaurant);

        assertThrows(BadRequestException.class, () ->
                reservationService.createReservation(1L, request));
    }

    @Test
    void createReservation_requiresPhoneOrEmail() {
        ReservationRequest request = new ReservationRequest();
        request.setGuestName("John");
        request.setPartySize(2);
        request.setReservationDate(LocalDate.now().plusDays(1));
        request.setStartTime(LocalTime.of(12, 0));

        when(restaurantService.findById(1L)).thenReturn(restaurant);

        assertThrows(BadRequestException.class, () ->
                reservationService.createReservation(1L, request));
    }

    @Test
    void createReservation_skipsConflictingTable() {
        ReservationRequest request = new ReservationRequest();
        request.setGuestName("John");
        request.setGuestPhone("555-1234");
        request.setPartySize(2);
        request.setReservationDate(LocalDate.now().plusDays(1));
        request.setStartTime(LocalTime.of(12, 0));

        when(restaurantService.findById(1L)).thenReturn(restaurant);
        when(tableRepository.findByRestaurantIdAndIsActiveTrue(1L))
                .thenReturn(List.of(table2Seats, table4Seats));

        // table2Seats has a conflict
        Reservation existing = Reservation.builder().id(99L).build();
        when(reservationRepository.findConflictingReservations(
                eq(table2Seats.getId()), any(), any(), any(), any()))
                .thenReturn(List.of(existing));
        // table4Seats is free
        when(reservationRepository.findConflictingReservations(
                eq(table4Seats.getId()), any(), any(), any(), any()))
                .thenReturn(Collections.emptyList());

        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> {
            Reservation r = inv.getArgument(0);
            r.setId(1L);
            return r;
        });

        ReservationResponse response = reservationService.createReservation(1L, request);

        assertEquals("CONFIRMED", response.getStatus());
        assertEquals("T2", response.getTableNumber());
    }
}
```

- [ ] **Step 2: Run tests to verify they fail**

Run: `mvn test -Dtest=ReservationServiceTest -f pom.xml`
Expected: FAIL — ReservationService does not exist yet

- [ ] **Step 3: Create `ReservationService`**

```java
package com.reservations.api.service;

import com.reservations.api.dto.*;
import com.reservations.api.exception.BadRequestException;
import com.reservations.api.exception.ResourceNotFoundException;
import com.reservations.api.model.*;
import com.reservations.api.repository.ReservationRepository;
import com.reservations.api.repository.RestaurantTableRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final RestaurantTableRepository tableRepository;
    private final RestaurantService restaurantService;

    private static final List<ReservationStatus> BLOCKING_STATUSES =
            List.of(ReservationStatus.CONFIRMED, ReservationStatus.SEATED);

    @Transactional
    public ReservationResponse createReservation(Long restaurantId, ReservationRequest request) {
        Restaurant restaurant = restaurantService.findById(restaurantId);
        validateReservationRequest(request, restaurant);

        LocalTime endTime = request.getStartTime()
                .plusMinutes(restaurant.getDefaultReservationDuration());

        RestaurantTable assignedTable = findAvailableTable(
                restaurantId, request.getPartySize(),
                request.getReservationDate(), request.getStartTime(), endTime);

        Reservation reservation = Reservation.builder()
                .restaurant(restaurant)
                .table(assignedTable)
                .confirmationCode(generateConfirmationCode())
                .guestName(request.getGuestName())
                .guestPhone(request.getGuestPhone())
                .guestEmail(request.getGuestEmail())
                .partySize(request.getPartySize())
                .reservationDate(request.getReservationDate())
                .startTime(request.getStartTime())
                .endTime(endTime)
                .status(assignedTable != null ? ReservationStatus.CONFIRMED : ReservationStatus.PENDING)
                .notes(request.getNotes())
                .build();

        return toResponse(reservationRepository.save(reservation));
    }

    public ReservationResponse getByConfirmationCode(String confirmationCode) {
        Reservation reservation = reservationRepository.findByConfirmationCode(confirmationCode)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        return toResponse(reservation);
    }

    @Transactional
    public ReservationResponse cancelByConfirmationCode(String confirmationCode) {
        Reservation reservation = reservationRepository.findByConfirmationCode(confirmationCode)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        if (!reservation.getStatus().canTransitionTo(ReservationStatus.CANCELLED)) {
            throw new BadRequestException("Cannot cancel reservation in status: " + reservation.getStatus());
        }
        reservation.setStatus(ReservationStatus.CANCELLED);
        return toResponse(reservationRepository.save(reservation));
    }

    public ReservationResponse getById(Long id) {
        return toResponse(findById(id));
    }

    public PagedResponse<ReservationResponse> listReservations(
            Long restaurantId, LocalDate date, ReservationStatus status, int page, int size) {
        Page<Reservation> reservations;
        PageRequest pageRequest = PageRequest.of(page, size);

        if (date != null && status != null) {
            reservations = reservationRepository.findByRestaurantIdAndReservationDateAndStatus(
                    restaurantId, date, status, pageRequest);
        } else if (date != null) {
            reservations = reservationRepository.findByRestaurantIdAndReservationDate(
                    restaurantId, date, pageRequest);
        } else if (status != null) {
            reservations = reservationRepository.findByRestaurantIdAndStatus(
                    restaurantId, status, pageRequest);
        } else {
            reservations = reservationRepository.findByRestaurantId(restaurantId, pageRequest);
        }

        return PagedResponse.<ReservationResponse>builder()
                .content(reservations.getContent().stream().map(this::toResponse).toList())
                .currentPage(reservations.getNumber())
                .totalPages(reservations.getTotalPages())
                .totalElements(reservations.getTotalElements())
                .build();
    }

    @Transactional
    public ReservationResponse updateReservation(Long id, ReservationRequest request) {
        Reservation reservation = findById(id);
        Restaurant restaurant = reservation.getRestaurant();

        if (request.getGuestName() != null) reservation.setGuestName(request.getGuestName());
        if (request.getGuestPhone() != null) reservation.setGuestPhone(request.getGuestPhone());
        if (request.getGuestEmail() != null) reservation.setGuestEmail(request.getGuestEmail());
        if (request.getNotes() != null) reservation.setNotes(request.getNotes());

        if (request.getPartySize() != null) reservation.setPartySize(request.getPartySize());
        if (request.getReservationDate() != null) reservation.setReservationDate(request.getReservationDate());
        if (request.getStartTime() != null) {
            reservation.setStartTime(request.getStartTime());
            reservation.setEndTime(request.getStartTime()
                    .plusMinutes(restaurant.getDefaultReservationDuration()));
        }

        // Re-run auto-assignment if date/time/party changed, excluding self from conflicts
        if (request.getReservationDate() != null || request.getStartTime() != null || request.getPartySize() != null) {
            RestaurantTable newTable = findAvailableTable(
                    restaurant.getId(), reservation.getPartySize(),
                    reservation.getReservationDate(), reservation.getStartTime(), reservation.getEndTime(),
                    reservation.getId());
            reservation.setTable(newTable);
            reservation.setStatus(newTable != null ? ReservationStatus.CONFIRMED : ReservationStatus.PENDING);
        }

        return toResponse(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationResponse changeStatus(Long id, ReservationStatus newStatus) {
        Reservation reservation = findById(id);
        if (!reservation.getStatus().canTransitionTo(newStatus)) {
            throw new BadRequestException(
                    "Cannot transition from " + reservation.getStatus() + " to " + newStatus);
        }
        reservation.setStatus(newStatus);
        return toResponse(reservationRepository.save(reservation));
    }

    private RestaurantTable findAvailableTable(Long restaurantId, int partySize,
                                                LocalDate date, LocalTime startTime, LocalTime endTime) {
        return findAvailableTable(restaurantId, partySize, date, startTime, endTime, null);
    }

    private RestaurantTable findAvailableTable(Long restaurantId, int partySize,
                                                LocalDate date, LocalTime startTime, LocalTime endTime,
                                                Long excludeReservationId) {
        List<RestaurantTable> candidates = tableRepository.findByRestaurantIdAndIsActiveTrue(restaurantId)
                .stream()
                .filter(t -> t.getCapacity() >= partySize)
                .sorted(Comparator.comparingInt(RestaurantTable::getCapacity))
                .toList();

        for (RestaurantTable table : candidates) {
            List<Reservation> conflicts = reservationRepository.findConflictingReservations(
                    table.getId(), date, startTime, endTime, BLOCKING_STATUSES);
            // Exclude the current reservation from conflicts (for updates)
            if (excludeReservationId != null) {
                conflicts = conflicts.stream()
                        .filter(r -> !r.getId().equals(excludeReservationId))
                        .toList();
            }
            if (conflicts.isEmpty()) {
                return table;
            }
        }
        return null;
    }

    private void validateReservationRequest(ReservationRequest request, Restaurant restaurant) {
        if (request.getGuestPhone() == null && request.getGuestEmail() == null) {
            throw new BadRequestException("Guest must provide at least phone or email");
        }
        if (request.getReservationDate() != null && !request.getReservationDate().isAfter(LocalDate.now())) {
            throw new BadRequestException("Reservation date must be in the future");
        }
        LocalTime start = request.getStartTime();
        LocalTime endTime = start.plusMinutes(restaurant.getDefaultReservationDuration());
        if (start.isBefore(restaurant.getOpeningTime()) || endTime.isAfter(restaurant.getClosingTime())) {
            throw new BadRequestException("Reservation time must be within restaurant operating hours ("
                    + restaurant.getOpeningTime() + " - " + restaurant.getClosingTime() + ")");
        }
    }

    private Reservation findById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
    }

    private String generateConfirmationCode() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private ReservationResponse toResponse(Reservation r) {
        return ReservationResponse.builder()
                .id(r.getId())
                .restaurantId(r.getRestaurant().getId())
                .restaurantName(r.getRestaurant().getName())
                .tableId(r.getTable() != null ? r.getTable().getId() : null)
                .tableNumber(r.getTable() != null ? r.getTable().getTableNumber() : null)
                .confirmationCode(r.getConfirmationCode())
                .guestName(r.getGuestName())
                .guestPhone(r.getGuestPhone())
                .guestEmail(r.getGuestEmail())
                .partySize(r.getPartySize())
                .reservationDate(r.getReservationDate())
                .startTime(r.getStartTime())
                .endTime(r.getEndTime())
                .status(r.getStatus().name())
                .notes(r.getNotes())
                .createdOn(r.getCreatedOn())
                .build();
    }
}
```

- [ ] **Step 4: Run tests to verify they pass**

Run: `mvn test -Dtest=ReservationServiceTest -f pom.xml`
Expected: All tests PASS

- [ ] **Step 5: Commit**

```bash
git add src/
git commit -m "feat: add ReservationService with auto table assignment and conflict detection"
```

### Task 16: AvailabilityService (TDD)

**Files:**
- Create: `src/main/java/com/reservations/api/service/AvailabilityService.java`
- Test: `src/test/java/com/reservations/api/service/AvailabilityServiceTest.java`

- [ ] **Step 1: Write failing tests**

```java
// src/test/java/com/reservations/api/service/AvailabilityServiceTest.java
package com.reservations.api.service;

import com.reservations.api.dto.AvailabilityResponse;
import com.reservations.api.model.*;
import com.reservations.api.repository.ReservationRepository;
import com.reservations.api.repository.RestaurantTableRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AvailabilityServiceTest {

    @Mock private ReservationRepository reservationRepository;
    @Mock private RestaurantTableRepository tableRepository;
    @Mock private RestaurantService restaurantService;

    @InjectMocks private AvailabilityService availabilityService;

    private Restaurant restaurant;

    @BeforeEach
    void setUp() {
        restaurant = Restaurant.builder()
                .id(1L).name("Test")
                .openingTime(LocalTime.of(10, 0))
                .closingTime(LocalTime.of(22, 0))
                .defaultReservationDuration(90)
                .build();
    }

    @Test
    void returnsFullDayWhenNoReservations() {
        RestaurantTable table = RestaurantTable.builder()
                .id(1L).restaurant(restaurant).capacity(4).isActive(true).build();

        when(restaurantService.findById(1L)).thenReturn(restaurant);
        when(tableRepository.findByRestaurantIdAndIsActiveTrue(1L)).thenReturn(List.of(table));
        when(reservationRepository.findByRestaurantIdAndDateAndStatuses(eq(1L), any(), any()))
                .thenReturn(Collections.emptyList());

        LocalDate date = LocalDate.now().plusDays(1);
        AvailabilityResponse response = availabilityService.getAvailability(1L, date, 2);

        assertFalse(response.getAvailableSlots().isEmpty());
        assertEquals(LocalTime.of(10, 0), response.getAvailableSlots().get(0).getStartTime());
    }

    @Test
    void returnsEmptyWhenNoTablesLargeEnough() {
        RestaurantTable smallTable = RestaurantTable.builder()
                .id(1L).restaurant(restaurant).capacity(2).isActive(true).build();

        when(restaurantService.findById(1L)).thenReturn(restaurant);
        when(tableRepository.findByRestaurantIdAndIsActiveTrue(1L)).thenReturn(List.of(smallTable));

        LocalDate date = LocalDate.now().plusDays(1);
        AvailabilityResponse response = availabilityService.getAvailability(1L, date, 6);

        assertTrue(response.getAvailableSlots().isEmpty());
    }
}
```

- [ ] **Step 2: Run tests to verify they fail**

Run: `mvn test -Dtest=AvailabilityServiceTest -f pom.xml`
Expected: FAIL

- [ ] **Step 3: Create `AvailabilityService`**

```java
package com.reservations.api.service;

import com.reservations.api.dto.AvailabilityResponse;
import com.reservations.api.model.*;
import com.reservations.api.repository.ReservationRepository;
import com.reservations.api.repository.RestaurantTableRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AvailabilityService {

    private final ReservationRepository reservationRepository;
    private final RestaurantTableRepository tableRepository;
    private final RestaurantService restaurantService;

    private static final int SLOT_INCREMENT_MINUTES = 30;
    private static final List<ReservationStatus> BLOCKING_STATUSES =
            List.of(ReservationStatus.CONFIRMED, ReservationStatus.SEATED);

    public AvailabilityResponse getAvailability(Long restaurantId, LocalDate date, int partySize) {
        Restaurant restaurant = restaurantService.findById(restaurantId);

        List<RestaurantTable> eligibleTables = tableRepository.findByRestaurantIdAndIsActiveTrue(restaurantId)
                .stream()
                .filter(t -> t.getCapacity() >= partySize)
                .toList();

        if (eligibleTables.isEmpty()) {
            return buildResponse(restaurantId, date, partySize, Collections.emptyList());
        }

        List<Reservation> existingReservations = reservationRepository
                .findByRestaurantIdAndDateAndStatuses(restaurantId, date, BLOCKING_STATUSES);

        int duration = restaurant.getDefaultReservationDuration();
        LocalTime open = restaurant.getOpeningTime();
        LocalTime close = restaurant.getClosingTime();

        List<AvailabilityResponse.TimeSlot> slots = new ArrayList<>();
        LocalTime slotStart = open;

        while (!slotStart.plusMinutes(duration).isAfter(close)) {
            LocalTime slotEnd = slotStart.plusMinutes(duration);

            boolean tableAvailable = eligibleTables.stream().anyMatch(table ->
                    existingReservations.stream()
                            .filter(r -> r.getTable() != null && r.getTable().getId().equals(table.getId()))
                            .noneMatch(r -> r.getStartTime().isBefore(slotEnd) && r.getEndTime().isAfter(slotStart))
            );

            if (tableAvailable) {
                slots.add(AvailabilityResponse.TimeSlot.builder()
                        .startTime(slotStart)
                        .endTime(slotEnd)
                        .build());
            }

            slotStart = slotStart.plusMinutes(SLOT_INCREMENT_MINUTES);
        }

        return buildResponse(restaurantId, date, partySize, slots);
    }

    private AvailabilityResponse buildResponse(Long restaurantId, LocalDate date, int partySize,
                                                List<AvailabilityResponse.TimeSlot> slots) {
        return AvailabilityResponse.builder()
                .restaurantId(restaurantId)
                .date(date.toString())
                .partySize(partySize)
                .availableSlots(slots)
                .build();
    }
}
```

- [ ] **Step 4: Run tests to verify they pass**

Run: `mvn test -Dtest=AvailabilityServiceTest -f pom.xml`
Expected: All tests PASS

- [ ] **Step 5: Commit**

```bash
git add src/
git commit -m "feat: add AvailabilityService with slot-based availability check"
```

---

## Chunk 7: Controllers — Public Reservations & Staff Reservations

### Task 17: Add reservation endpoints to PublicRestaurantController

**Files:**
- Modify: `src/main/java/com/reservations/api/controller/PublicRestaurantController.java`

- [ ] **Step 1: Add availability and reservation endpoints**

Add these methods to `PublicRestaurantController`:

```java
// Add these fields and imports
private final ReservationService reservationService;
private final AvailabilityService availabilityService;

@GetMapping("/{id}/availability")
public ResponseEntity<AvailabilityResponse> getAvailability(
        @PathVariable Long id,
        @RequestParam LocalDate date,
        @RequestParam int partySize) {
    return ResponseEntity.ok(availabilityService.getAvailability(id, date, partySize));
}

@PostMapping("/{id}/reservations")
public ResponseEntity<ReservationResponse> createReservation(
        @PathVariable Long id, @Valid @RequestBody ReservationRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED)
            .body(reservationService.createReservation(id, request));
}
```

Update constructor to include all three services. Also add a sibling controller for guest lookup:

```java
// src/main/java/com/reservations/api/controller/PublicReservationController.java
package com.reservations.api.controller;

import com.reservations.api.dto.ReservationResponse;
import com.reservations.api.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class PublicReservationController {

    private final ReservationService reservationService;

    @GetMapping("/{confirmationCode}")
    public ResponseEntity<ReservationResponse> getByConfirmationCode(
            @PathVariable String confirmationCode) {
        return ResponseEntity.ok(reservationService.getByConfirmationCode(confirmationCode));
    }

    @PatchMapping("/{confirmationCode}/cancel")
    public ResponseEntity<ReservationResponse> cancelReservation(
            @PathVariable String confirmationCode) {
        return ResponseEntity.ok(reservationService.cancelByConfirmationCode(confirmationCode));
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add src/
git commit -m "feat: add public reservation and availability endpoints"
```

### Task 18: Create StaffReservationController

**Files:**
- Create: `src/main/java/com/reservations/api/controller/StaffReservationController.java`

- [ ] **Step 1: Create controller**

```java
package com.reservations.api.controller;

import com.reservations.api.dto.*;
import com.reservations.api.exception.UnauthorizedException;
import com.reservations.api.model.ReservationStatus;
import com.reservations.api.security.SecurityUtils;
import com.reservations.api.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/staff/reservations")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
public class StaffReservationController {

    private final ReservationService reservationService;
    private final SecurityUtils securityUtils;

    @PostMapping
    public ResponseEntity<ReservationResponse> createReservation(
            @Valid @RequestBody ReservationRequest request) {
        Long restaurantId = resolveRestaurantId(request.getRestaurantId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reservationService.createReservation(restaurantId, request));
    }

    @GetMapping
    public ResponseEntity<PagedResponse<ReservationResponse>> listReservations(
            @RequestParam(required = false) Long restaurantId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) ReservationStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long scopedRestaurantId = resolveRestaurantId(restaurantId);
        return ResponseEntity.ok(reservationService.listReservations(scopedRestaurantId, date, status, page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservationResponse> getReservation(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReservationResponse> updateReservation(
            @PathVariable Long id, @Valid @RequestBody ReservationRequest request) {
        return ResponseEntity.ok(reservationService.updateReservation(id, request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ReservationResponse> changeStatus(
            @PathVariable Long id, @Valid @RequestBody StatusChangeRequest request) {
        ReservationStatus newStatus = ReservationStatus.valueOf(request.getStatus());
        return ResponseEntity.ok(reservationService.changeStatus(id, newStatus));
    }

    /**
     * Resolves the restaurant ID based on the user's scope.
     * ADMINs can specify any restaurant. MANAGER/STAFF use their assigned restaurant.
     */
    private Long resolveRestaurantId(Long requestedId) {
        Long scope = securityUtils.getRestaurantScope();
        if (scope == null) {
            // ADMIN — use requested ID, or throw if none provided
            if (requestedId == null) {
                throw new UnauthorizedException("Admin must specify restaurantId");
            }
            return requestedId;
        }
        // Non-admin — ignore requested ID, always use their restaurant
        if (requestedId != null && !requestedId.equals(scope)) {
            throw new UnauthorizedException("Access denied to restaurant: " + requestedId);
        }
        return scope;
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add src/
git commit -m "feat: add StaffReservationController with CRUD and status management"
```

---

### Task 19: Controller tests

**Files:**
- Create: `src/test/java/com/reservations/api/controller/AuthControllerTest.java`
- Create: `src/test/java/com/reservations/api/controller/PublicRestaurantControllerTest.java`
- Create: `src/test/java/com/reservations/api/controller/StaffReservationControllerTest.java`

- [ ] **Step 1: Create `AuthControllerTest`**

```java
package com.reservations.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reservations.api.dto.LoginRequest;
import com.reservations.api.dto.LoginResponse;
import com.reservations.api.security.JwtAuthenticationEntryPoint;
import com.reservations.api.security.JwtTokenProvider;
import com.reservations.api.security.CustomUserDetailsService;
import com.reservations.api.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.bean.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private AuthService authService;
    @MockBean private JwtTokenProvider jwtTokenProvider;
    @MockBean private CustomUserDetailsService userDetailsService;
    @MockBean private JwtAuthenticationEntryPoint entryPoint;

    @Test
    void login_returnsToken() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setUsername("admin");
        request.setPassword("pass");

        when(authService.login(any())).thenReturn(new LoginResponse("token", "admin", "Admin"));

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("token"));
    }

    @Test
    void login_rejectsBlankUsername() throws Exception {
        LoginRequest request = new LoginRequest();
        request.setUsername("");
        request.setPassword("pass");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
```

- [ ] **Step 2: Create `PublicRestaurantControllerTest`**

```java
package com.reservations.api.controller;

import com.reservations.api.dto.PagedResponse;
import com.reservations.api.dto.RestaurantResponse;
import com.reservations.api.security.JwtAuthenticationEntryPoint;
import com.reservations.api.security.JwtTokenProvider;
import com.reservations.api.security.CustomUserDetailsService;
import com.reservations.api.service.AvailabilityService;
import com.reservations.api.service.ReservationService;
import com.reservations.api.service.RestaurantService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.bean.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PublicRestaurantController.class)
class PublicRestaurantControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private RestaurantService restaurantService;
    @MockBean private ReservationService reservationService;
    @MockBean private AvailabilityService availabilityService;
    @MockBean private JwtTokenProvider jwtTokenProvider;
    @MockBean private CustomUserDetailsService userDetailsService;
    @MockBean private JwtAuthenticationEntryPoint entryPoint;

    @Test
    void listRestaurants_returnsPagedResponse() throws Exception {
        RestaurantResponse restaurant = RestaurantResponse.builder()
                .id(1L).name("La Cocina").address("123 Main").build();
        PagedResponse<RestaurantResponse> response = PagedResponse.<RestaurantResponse>builder()
                .content(List.of(restaurant)).currentPage(0).totalPages(1).totalElements(1).build();

        when(restaurantService.listRestaurants(0, 20)).thenReturn(response);

        mockMvc.perform(get("/api/restaurants"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("La Cocina"));
    }
}
```

- [ ] **Step 3: Create `StaffReservationControllerTest`**

```java
package com.reservations.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reservations.api.dto.StatusChangeRequest;
import com.reservations.api.dto.ReservationResponse;
import com.reservations.api.security.JwtAuthenticationEntryPoint;
import com.reservations.api.security.JwtTokenProvider;
import com.reservations.api.security.CustomUserDetailsService;
import com.reservations.api.security.SecurityUtils;
import com.reservations.api.service.ReservationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.bean.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StaffReservationController.class)
class StaffReservationControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private ReservationService reservationService;
    @MockBean private SecurityUtils securityUtils;
    @MockBean private JwtTokenProvider jwtTokenProvider;
    @MockBean private CustomUserDetailsService userDetailsService;
    @MockBean private JwtAuthenticationEntryPoint entryPoint;

    @Test
    void listReservations_requiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/staff/reservations").param("restaurantId", "1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void changeStatus_returnsUpdatedReservation() throws Exception {
        ReservationResponse response = ReservationResponse.builder()
                .id(1L).status("CONFIRMED").build();
        when(reservationService.changeStatus(eq(1L), any())).thenReturn(response);

        StatusChangeRequest request = new StatusChangeRequest();
        request.setStatus("CONFIRMED");

        mockMvc.perform(patch("/api/staff/reservations/1/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }
}
```

- [ ] **Step 4: Run all controller tests**

Run: `mvn test -Dtest="*ControllerTest" -f pom.xml`
Expected: All tests PASS

- [ ] **Step 5: Commit**

```bash
git add src/test/
git commit -m "test: add @WebMvcTest controller tests for auth, public, and staff endpoints"
```

---

## Chunk 8: Seed Data, Final Integration & Verification

### Task 20: Create seed data

**Files:**
- Create: `src/main/resources/data.sql`

- [ ] **Step 1: Create `data.sql`**

```sql
-- Seed roles
INSERT INTO roles (name) VALUES ('ROLE_ADMIN') ON CONFLICT (name) DO NOTHING;
INSERT INTO roles (name) VALUES ('ROLE_MANAGER') ON CONFLICT (name) DO NOTHING;
INSERT INTO roles (name) VALUES ('ROLE_STAFF') ON CONFLICT (name) DO NOTHING;

-- Seed admin user (password: admin123)
INSERT INTO users (username, email, password, full_name, enabled, created_on)
SELECT 'admin', 'admin@reservations.com',
       '$2a$10$jAYCm2gm4Uwb9r09WqG3eOHs/6GX5KIcsBR6GCaewGuSkqwum3CAW',
       'System Admin', true, NOW()
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u, roles r
WHERE u.username = 'admin' AND r.name = 'ROLE_ADMIN'
AND NOT EXISTS (SELECT 1 FROM user_roles WHERE user_id = u.id AND role_id = r.id);
```

- [ ] **Step 2: Enable data.sql execution**

Add to `application.properties`:
```properties
spring.jpa.defer-datasource-initialization=true
spring.sql.init.mode=always
```

- [ ] **Step 3: Commit**

```bash
git add src/main/resources/
git commit -m "feat: add seed data with roles and admin user"
```

### Task 21: Full integration test

- [ ] **Step 1: Start Docker Compose and verify**

Run: `docker compose up -d --build`
Expected: Both containers start successfully

Run: `docker compose logs app` (wait for "Started RestaurantReservationsApplication")

- [ ] **Step 2: Test the complete flow**

```bash
# Login as admin
curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# Create a restaurant (use token from login)
curl -s -X POST http://localhost:8080/api/staff/restaurants \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"name":"La Cocina","address":"123 Main St","timezone":"America/Santo_Domingo","openingTime":"10:00","closingTime":"22:00","defaultReservationDuration":90}'

# Create a section
curl -s -X POST http://localhost:8080/api/staff/restaurants/1/sections \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"name":"Main Hall"}'

# Create a table
curl -s -X POST http://localhost:8080/api/staff/restaurants/1/tables \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"sectionId":1,"tableNumber":"T1","capacity":4}'

# Public: check availability
curl -s "http://localhost:8080/api/restaurants/1/availability?date=2026-03-15&partySize=2"

# Public: create reservation
curl -s -X POST http://localhost:8080/api/restaurants/1/reservations \
  -H "Content-Type: application/json" \
  -d '{"guestName":"Maria","guestPhone":"555-1234","partySize":2,"reservationDate":"2026-03-15","startTime":"12:00"}'

# Public: lookup reservation
curl -s "http://localhost:8080/api/reservations/<CONFIRMATION_CODE>"
```

- [ ] **Step 3: Run all tests**

Run: `mvn test -f pom.xml`
Expected: All tests PASS

- [ ] **Step 4: Final commit**

```bash
git add -A
git commit -m "chore: verify full integration — all endpoints working"
```

- [ ] **Step 5: Clean up**

Run: `docker compose down`

---

## Known Limitations (v1)

- **Concurrency**: Table auto-assignment has no pessimistic locking. Under high concurrent load, two requests could be assigned the same table. For v1 this is acceptable — a database unique constraint on (table_id, reservation_date, start_time) with status filter could be added in v2.
- **Overnight hours**: Restaurants with operating hours crossing midnight (e.g. 18:00-02:00) are not supported.
- **Notifications**: No email/SMS confirmation sent to guests.
