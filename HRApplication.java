import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.lang.reflect.Field;
import java.util.HashMap;

// Spring-style dependency injection annotation
@Retention(RetentionPolicy.RUNTIME)
@interface Autowired {
}

// Spring-style stereotype annotation for managed beans
@Retention(RetentionPolicy.RUNTIME)
@interface Component {
}

// Domain Model (POJO / Bean)
class Employee {
    private final int id;
    private final String name;
    private final String department;
    private double salary;

    public Employee(int id, String name, String department, double salary) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.salary = salary;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    @Override
    public String toString() {
        return String.format("Employee{id=%d, name='%s', dept='%s', salary=%.2f}",
                id, name, department, salary);
    }
}

// Repository Layer (Spring-managed Bean)
@Component
class EmployeeRepository {
    private final Map<Integer, Employee> store = new LinkedHashMap<>();

    public void save(Employee employee) {
        store.put(employee.getId(), employee);
    }

    public Employee findById(int id) {
        return store.get(id);
    }

    public List<Employee> findAll() {
        return new ArrayList<>(store.values());
    }

    public boolean deleteById(int id) {
        return store.remove(id) != null;
    }
}

// Controller Layer (Presentation / Request Handler)
@Component
class HRController {
    @Autowired
    private HRService hrService;

    public void addEmployee(int id, String name, String dept, double salary) {
        hrService.hireEmployee(id, name, dept, salary);
    }

    public void applyIncrement(int id, double percent) {
        hrService.giveRaise(id, percent);
    }

    public void removeEmployee(int id) {
        hrService.terminateEmployee(id);
    }

    public void showDirectory() {
        System.out.println("\n--- HR Employee Directory ---");
        for (Employee emp : hrService.listAllEmployees()) {
            System.out.println(emp);
        }
    }
}

// Service Layer (Business Logic with Dependency Injection)
@Component
class HRService {
    @Autowired
    private EmployeeRepository repository;

    public void hireEmployee(int id, String name, String dept, double salary) {
        repository.save(new Employee(id, name, dept, salary));
        System.out.println("Hired: " + name + " (" + dept + ")");
    }

    public void giveRaise(int id, double percent) {
        Employee emp = repository.findById(id);
        if (emp != null) {
            emp.setSalary(emp.getSalary() * (1 + percent / 100.0));
            System.out.printf("Updated salary for %s: %.2f%n", emp.getName(), emp.getSalary());
        } else {
            System.out.println("Employee ID " + id + " not found.");
        }
    }

    public void terminateEmployee(int id) {
        if (repository.deleteById(id)) {
            System.out.println("Removed employee with ID: " + id);
        } else {
            System.out.println("Employee ID " + id + " not found.");
        }
    }

    public List<Employee> listAllEmployees() {
        return repository.findAll();
    }
}

// Lightweight Spring-style IoC Container (Pure Java 17, zero external JARs)
class SimpleSpringContext {
    private final Map<Class<?>, Object> beans = new HashMap<>();

    public SimpleSpringContext(Class<?>... componentClasses) {
        try {
            // 1. Instantiate all @Component beans
            for (Class<?> cls : componentClasses) {
                if (cls.isAnnotationPresent(Component.class)) {
                    beans.put(cls, cls.getDeclaredConstructor().newInstance());
                }
            }
            // 2. Inject @Autowired dependencies
            for (Object bean : beans.values()) {
                for (Field field : bean.getClass().getDeclaredFields()) {
                    if (field.isAnnotationPresent(Autowired.class)) {
                        Object dependency = beans.get(field.getType());
                        if (dependency == null) {
                            throw new RuntimeException("Missing bean for " + field.getType().getName());
                        }
                        field.setAccessible(true);
                        field.set(bean, dependency);
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize IoC context", e);
        }
    }

    public <T> T getBean(Class<T> type) {
        return type.cast(beans.get(type));
    }
}

// Entry point bootstrapping the Spring-style IoC container for the HR Application
public class HRApplication {
    public static void main(String[] args) {
        System.out.println("=== Simple HR Application (Spring-style IoC & Layered Architecture) ===");

        SimpleSpringContext context = new SimpleSpringContext(
                EmployeeRepository.class,
                HRService.class,
                HRController.class
        );

        HRController controller = context.getBean(HRController.class);
        controller.addEmployee(101, "Aarav Sharma", "Engineering", 75000);
        controller.addEmployee(102, "Priya Kulkarni", "Human Resources", 62000);
        controller.addEmployee(103, "Rohan Patil", "Finance", 68000);

        controller.showDirectory();

        System.out.println("\n--- Applying 10% Increment & Removing Employee 103 ---");
        controller.applyIncrement(101, 10);
        controller.removeEmployee(103);

        controller.showDirectory();
    }
}
