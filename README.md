# Slip 09 — Simple HR Application (Spring-Style IoC & Layered Architecture)

## Question
Design simple HR Application using Spring Framework.

## Assumptions
- Because the examination environment compiles with plain `javac` and runs with `java` using **Java 17 with zero external libraries/JARs**, this solution implements Spring's core **Inversion of Control (IoC) / Dependency Injection (`@Component`, `@Autowired`)** and **3-Layer Architecture (Controller → Service → Repository)** in pure Java 17 (in `HRApplication.java`).
- For reference in a Maven/Spring Boot IDE environment, the equivalent Spring Boot usage is also shown below.

## Architectural & Design Patterns Used
- **Patterns:** Dependency Injection / Inversion of Control (IoC) + Layered Architecture (Model, Repository, Service, Controller)
- **Intent:** Decouple object creation and wiring from business logic so components remain modular and testable.

## Participants
- **Annotations:** `HRApplication.java`, `HRApplication.java`
- **IoC Container:** `HRApplication.java` (instantiates `@Component` beans and injects `@Autowired` fields)
- **Model:** `HRApplication.java`
- **Repository Layer:** `HRApplication.java`
- **Service Layer:** `HRApplication.java`
- **Controller Layer:** `HRApplication.java`
- **Application Entry:** `HRApplication.java`

## UML Class Diagram
```mermaid
classDiagram
    class HRApplication {
        +main(String[] args)$ void
    }
    class SimpleSpringContext {
        -Map beans
        +getBean(Class type) T
    }
    class HRController {
        -HRService hrService
        +addEmployee(...)
        +applyIncrement(...)
        +removeEmployee(...)
        +showDirectory()
    }
    class HRService {
        -EmployeeRepository repository
        +hireEmployee(...)
        +giveRaise(...)
        +terminateEmployee(...)
        +listAllEmployees()
    }
    class EmployeeRepository {
        -Map store
        +save(Employee)
        +findById(int)
        +findAll()
        +deleteById(int)
    }
    class Employee
    HRApplication --> SimpleSpringContext
    HRController --> HRService : @Autowired
    HRService --> EmployeeRepository : @Autowired
    EmployeeRepository o--> Employee
```

## How to Run
```bash
cd PracticalSlips/SADP_Java/Slip09
javac HRApplication.java
java HRApplication
```

## Verified Output
```text
=== Simple HR Application (Spring-style IoC & Layered Architecture) ===
Hired: Aarav Sharma (Engineering)
Hired: Priya Kulkarni (Human Resources)
Hired: Rohan Patil (Finance)

--- HR Employee Directory ---
Employee{id=101, name='Aarav Sharma', dept='Engineering', salary=75000.00}
Employee{id=102, name='Priya Kulkarni', dept='Human Resources', salary=62000.00}
Employee{id=103, name='Rohan Patil', dept='Finance', salary=68000.00}

--- Applying 10% Increment & Removing Employee 103 ---
Updated salary for Aarav Sharma: 82500.00
Removed employee with ID: 103

--- HR Employee Directory ---
Employee{id=101, name='Aarav Sharma', dept='Engineering', salary=82500.00}
Employee{id=102, name='Priya Kulkarni', dept='Human Resources', salary=62000.00}
```

## Equivalent Spring Framework / Boot Reference
In a full Spring Boot project (`spring-boot-starter`), `SimpleSpringContext` is replaced by `SpringApplication.run(HRApplication.class, args)` and Spring's `org.springframework.stereotype.Service`, `@Repository`, `@Controller`, and `@Autowired` annotations.

## Viva Questions & Answers
1. **What is Inversion of Control (IoC) in Spring?**
   Instead of classes instantiating their dependencies with `new`, the Spring IoC container creates beans and injects dependencies automatically.
2. **What is Dependency Injection (DI) and its types?**
   DI is how IoC supplies dependencies: Constructor Injection, Setter Injection, and Field Injection (`@Autowired`).
3. **What is the role of Controller, Service, and Repository layers?**
   Controller handles user/API requests, Service holds business logic, and Repository manages data persistence.
4. **What is a Spring Bean?**
   An object that is instantiated, assembled, and managed by the Spring IoC container.
