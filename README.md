# Banking Management System

A console-based Banking Management System built with Java, Maven, JDBC, and MySQL. This project follows a Spring-ready layered architecture and supports three user roles: Admin, Staff, and Customer.

## 🏗️ Project Architecture

```
src/main/java/com/banking/
├── model/          # Data models (User, Admin, Staff, Customer, Transaction)
├── dao/            # Data Access Object interfaces
├── dao/impl/       # DAO implementations with JDBC
├── service/        # Business logic layer
├── ui/             # Console user interfaces
└── util/           # Utilities (Database, Password, Validation)
```

## 🚀 Features Implemented

### Admin Features
- ✅ Admin login with secure password verification
- ✅ View all staff members and customers
- ✅ Search customers by account number, name, or email
- ✅ Activate/deactivate customer accounts
- ✅ View system statistics (total customers, balances, etc.)

### Staff Features
- ✅ Staff login with secure password verification
- ✅ Create new customer accounts with auto-generated account numbers
- ✅ Search customers by multiple criteria
- ✅ Deposit money to customer accounts
- ✅ Withdraw money from customer accounts
- ✅ View customer transaction history
- ✅ Update customer details

### Customer Features
- ✅ Customer login with account number and PIN
- ✅ View account details and current balance
- ✅ Deposit money (simulated self-deposit)
- ✅ Withdraw money with balance validation
- ✅ Transfer money between accounts (atomic transactions)
- ✅ View complete transaction history
- ✅ View mini statement (last 10 transactions)
- ✅ Change PIN securely

### Security & Validation
- ✅ Password/PIN hashing with jBCrypt
- ✅ Input validation for all forms
- ✅ SQL injection prevention with PreparedStatements
- ✅ Transaction atomicity with JDBC transactions
- ✅ Account number format validation
- ✅ Amount validation and limits

## 🛠️ Prerequisites

- **Java 17** or higher
- **Maven 3.6+**
- **MySQL 8.0+**
- **Git** (optional, for version control)

## 📋 Environment Setup

### 1. Install Java 17
```bash
# Windows (using Chocolatey)
choco install openjdk17

# Or download from Oracle/OpenJDK website
# Verify installation:
java -version
javac -version
```

### 2. Install Maven
```bash
# Windows (using Chocolatey)
choco install maven

# Or download from https://maven.apache.org/
# Verify installation:
mvn -version
```

### 3. Install MySQL
```bash
# Windows (using Chocolatey)
choco install mysql

# Or download MySQL Community Server
# Start MySQL service and note down root password
```

## 🗄️ Database Setup

### 1. Create Database
```sql
-- Connect to MySQL as root
mysql -u root -p

-- Create database
CREATE DATABASE banking_system;

-- Create user (optional, for security)
CREATE USER 'banking_user'@'localhost' IDENTIFIED BY 'banking_pass';
GRANT ALL PRIVILEGES ON banking_system.* TO 'banking_user'@'localhost';
FLUSH PRIVILEGES;

-- Use the database
USE banking_system;
```

### 2. Run Database Scripts
Execute the provided SQL scripts in order:

```bash
# Navigate to project directory
cd /c/Users/Harsh/OneDrive/Desktop/projects/banking-management-system

# Run schema creation
mysql -u root -p banking_system < database/schema.sql

# Run sample data insertion
mysql -u root -p banking_system < database/data.sql
```

### 3. Verify Database Setup
```sql
-- Check tables were created
SHOW TABLES;

-- Check sample data
SELECT * FROM admins;
SELECT * FROM staff;
SELECT * FROM customers;
SELECT * FROM transactions;
```

## 🏃‍♂️ Running the Application

### 1. Clone/Create Project Structure
```bash
# Navigate to your projects folder
cd /c/Users/Harsh/OneDrive/Desktop/projects

# Create the project (if not cloned)
mkdir banking-management-system
cd banking-management-system

# Create Maven structure (already provided in artifacts)
```

### 2. Configure Database Connection
Edit `src/main/resources/application.properties`:
```properties
# Update these values according to your MySQL setup
db.url=jdbc:mysql://localhost:3306/banking_system
db.username=root
db.password=your_mysql_password
```

### 3. Compile and Run
```bash
# Clean and compile the project
mvn clean compile

# Run the application
mvn exec:java -Dexec.mainClass="com.banking.ui.BankingApp"

# Alternative: Compile to JAR and run
mvn clean package
java -cp target/classes:target/dependency/* com.banking.ui.BankingApp
```

## 🎯 Sample Login Credentials

### Admin Login
- **Username:** `admin`
- **Password:** `admin123`

### Staff Login
- **Staff Code:** `STAFF001`
- **Password:** `staff123`

OR

- **Staff Code:** `STAFF002`
- **Password:** `staff123`

### Customer Login
- **Account Number:** `BR0010001001`
- **PIN:** `1234`

Other customer accounts:
- `BR0010001002` / PIN: `1234`
- `BR0010001003` / PIN: `1234`
- `BR0010001004` / PIN: `1234`

## 📺 Console Usage Examples

### Customer Login & Transfer Demo
```
=======================================================
    WELCOME TO BANKING MANAGEMENT SYSTEM
=======================================================

✅ Database connection successful!

═══════════════════════════════════════
           MAIN MENU
═══════════════════════════════════════
1. Admin Login
2. Staff Login  
3. Customer Login
4. Exit
═══════════════════════════════════════
Please select an option (1-4): 3

👤 CUSTOMER LOGIN
═══════════════════
Enter Account Number: BR0010001001
Enter PIN: 1234

✅ Login successful!
Welcome, Alice Brown!

═══════════════════════════════════════
         CUSTOMER DASHBOARD
═══════════════════════════════════════
Account: BR0010001001
Name: Alice Brown
═══════════════════════════════════════
1. View Account Details & Balance
2. Deposit Money
3. Withdraw Money
4. Transfer Money
5. View Transaction History
6. View Mini Statement (Last 10)
7. Change PIN
8. Logout
═══════════════════════════════════════
Please select an option (1-8): 4

💳 TRANSFER MONEY
═══════════════════════════════════════
Current Balance: ₹20000.00
Enter destination account number: BR0010001002
Destination Account Holder: Bob Wilson
Enter amount to transfer: ₹5000
Enter transfer remarks (optional): Birthday gift

📋 TRANSFER SUMMARY
From Account: BR0010001001 (Alice Brown)
To Account: BR0010001002 (Bob Wilson)
Transfer Amount: ₹5000.00
Current Balance: ₹20000.00
Remarks: Birthday gift

Confirm transfer? (y/n): y

✅ Transfer successful!
Amount Transferred: ₹5000.00
To: Bob Wilson (BR0010001002)
New Balance: ₹15000.00
```

### Staff Account Creation Demo
```
👩‍💻 STAFF LOGIN
═════════════════
Enter Staff Code: STAFF001
Enter Password: staff123

✅ Staff login successful!
Welcome, John Smith!

═══════════════════════════════════════
         STAFF DASHBOARD
═══════════════════════════════════════
Staff: John Smith (STAFF001)
═══════════════════════════════════════
1. Create New Customer Account
2. Search Customer
3. Deposit to Customer Account
4. Withdraw from Customer Account
5. View Customer Transaction History
6. Update Customer Details
7. View All Active Customers
8. Logout
═══════════════════════════════════════
Please select an option (1-8): 1

➕ CREATE NEW CUSTOMER ACCOUNT
════════════════════════════════════════════
Enter full name: John Doe
Enter email: john.doe@email.com
Enter phone number (10 digits): 9876543210
Enter address: 123 Main Street, City
Enter account type (SAVINGS/CURRENT) [default: SAVINGS]: SAVINGS
Enter 4-digit PIN for the account: 5678
Confirm PIN: 5678

📋 ACCOUNT CREATION SUMMARY
════════════════════════════════════════════
Full Name: John Doe
Email: john.doe@email.com
Phone: 9876543210
Address: 123 Main Street, City
Account Type: SAVINGS
Branch: BR001
════════════════════════════════════════════
Confirm account creation? (y/n): y

✅ Customer account created successfully!
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
🎉 ACCOUNT DETAILS
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Account Number: BR0010001005
Account Holder: John Doe
Account Type: SAVINGS
Initial Balance: ₹0.00
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
⚠️  Please note down the account number and PIN!
```

## 🔐 Security Features

### Password Hashing
- Uses **jBCrypt** with salt rounds = 10
- All passwords and PINs are hashed before storage
- Plain text passwords are never stored

### SQL Injection Prevention
- All database queries use **PreparedStatements**
- User inputs are properly parameterized
- No direct string concatenation in SQL

### Input Validation
- Email format validation using regex
- Phone number validation (10 digits)
- Account number format validation (BR + 10 digits)
- Amount validation (positive numbers with max 2 decimals)
- PIN validation (exactly 4 digits)

### Transaction Safety
- **JDBC transactions** ensure atomicity for fund transfers
- Automatic rollback on any failure during transfer
- Balance validation before any withdrawal/transfer
- Minimum balance enforcement

## 🧪 Testing the System

### Manual Test Scenarios

#### 1. Fund Transfer Test
1. Login as customer `BR0010001001`
2. Check initial balance
3. Transfer ₹1000 to `BR0010001002`
4. Verify both account balances updated
5. Check transaction history shows both TRANSFER_OUT and TRANSFER_IN

#### 2. Insufficient Balance Test
1. Login as customer with low balance
2. Try to withdraw more than available balance
3. System should reject with appropriate message

#### 3. Invalid Account Transfer Test
1. Login as any customer
2. Try to transfer to non-existent account
3. System should reject with account not found message

#### 4. PIN Change Test
1. Login as customer
2. Change PIN using option 7
3. Logout and login with new PIN
4. Old PIN should not work

## 📁 File Structure & Purpose

```
banking-management-system/
├── pom.xml                           # Maven configuration with dependencies
├── README.md                         # This comprehensive guide
├── database/
│   ├── schema.sql                    # Database table creation scripts
│   └── data.sql                      # Sample data insertion scripts
└── src/
    ├── main/
    │   ├── java/com/banking/
    │   │   ├── model/
    │   │   │   ├── User.java         # Base user class with common properties
    │   │   │   ├── Admin.java        # Admin model extending User
    │   │   │   ├── Staff.java        # Staff model extending User
    │   │   │   ├── Customer.java     # Customer model extending User
    │   │   │   └── Transaction.java  # Transaction model with enum types
    │   │   ├── dao/
    │   │   │   ├── AdminDao.java     # Admin DAO interface
    │   │   │   ├── StaffDao.java     # Staff DAO interface
    │   │   │   ├── CustomerDao.java  # Customer DAO interface
    │   │   │   └── TransactionDao.java # Transaction DAO interface
    │   │   ├── dao/impl/
    │   │   │   ├── AdminDaoImpl.java    # Admin JDBC implementation
    │   │   │   ├── StaffDaoImpl.java    # Staff JDBC implementation
    │   │   │   ├── CustomerDaoImpl.java # Customer JDBC implementation
    │   │   │   └── TransactionDaoImpl.java # Transaction JDBC implementation
    │   │   ├── service/
    │   │   │   ├── AuthenticationService.java # Login/authentication logic
    │   │   │   ├── BankingService.java        # Core banking operations
    │   │   │   └── CustomerService.java       # Customer management logic
    │   │   ├── ui/
    │   │   │   ├── BankingApp.java     # Main application entry point
    │   │   │   ├── AdminUI.java        # Admin console interface
    │   │   │   ├── StaffUI.java        # Staff console interface
    │   │   │   └── CustomerUI.java     # Customer console interface
    │   │   └── util/
    │   │       ├── DatabaseUtil.java   # Database connection management
    │   │       ├── PasswordUtil.java   # Password hashing utilities
    │   │       └── ValidationUtil.java # Input validation utilities
    │   └── resources/
    │       └── application.properties  # Database configuration
    └── test/
        └── java/com/banking/           # Unit tests (to be implemented)
```

## 🚀 Spring Boot Migration Plan

### Current Console Classes → Spring Boot Components

#### Controllers (REST API Layer)
```java
// Current: CustomerUI.java console methods
// Future: CustomerController.java with @RestController

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    
    @PostMapping("/login")
    public ResponseEntity<CustomerDTO> login(@RequestBody LoginRequest request) {
        // Uses AuthenticationService (same as console version)
    }
    
    @PostMapping("/transfer")
    public ResponseEntity<TransferResponse> transfer(@RequestBody TransferRequest request) {
        // Uses BankingService (same as console version)
    }
}
```

#### Services (Business Logic - No Changes Needed!)
```java
// Current services can be used as-is with @Service annotation:
@Service
public class BankingService { /* same implementation */ }

@Service  
public class CustomerService { /* same implementation */ }

@Service
public class AuthenticationService { /* same implementation */ }
```

#### Repositories (Data Access Layer)
```java
// Current: CustomerDaoImpl with JDBC
// Future: CustomerRepository with JPA

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Integer> {
    Customer findByAccountNumber(String accountNumber);
    List<Customer> findByFullNameContaining(String name);
    // Custom queries using @Query if needed
}
```

#### Configuration (Database & Security)
```java
@Configuration
public class DatabaseConfig {
    // DataSource configuration (replaces DatabaseUtil)
}

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    // JWT token authentication
    // Role-based authorization (ADMIN, STAFF, CUSTOMER)
}
```

### Migration Steps
1. **Phase 1:** Add Spring Boot starter dependencies to pom.xml
2. **Phase 2:** Convert models to JPA entities with @Entity annotations
3. **Phase 3:** Replace DAO implementations with Spring Data JPA repositories  
4. **Phase 4:** Add @Service annotations to existing service classes
5. **Phase 5:** Create REST controllers using existing service methods
6. **Phase 6:** Add Spring Security for JWT-based authentication
7. **Phase 7:** Create React/Angular frontend consuming REST APIs

### Sample Spring Boot Controller
```java
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private AuthenticationService authService; // Same service!
    
    @PostMapping("/customer-login")
    public ResponseEntity<?> customerLogin(@RequestBody CustomerLoginRequest request) {
        Customer customer = authService.authenticateCustomer(
            request.getAccountNumber(), 
            request.getPin()
        );
        
        if (customer != null) {
            String token = jwtUtil.generateToken(customer);
            return ResponseEntity.ok(new LoginResponse(token, customer));
        }
        return ResponseEntity.unauthorized().build();
    }
}
```

## 📊 Features Comparison: Console vs Spring Boot

| Feature | Console Version | Spring Boot Version |
|---------|----------------|-------------------|
| **Authentication** | Console login prompts | JWT token-based REST API |
| **UI Layer** | Console menus (`*UI.java`) | REST Controllers + Frontend |
| **Business Logic** | Service classes ✅ | Same service classes ✅ |
| **Data Access** | JDBC DAOs | JPA Repositories |
| **Database** | MySQL with JDBC | MySQL with JPA/Hibernate |
| **Security** | jBCrypt hashing ✅ | jBCrypt + Spring Security |
| **Transactions** | JDBC transactions | JPA @Transactional |
| **Validation** | Custom validators ✅ | Same + Bean Validation |
| **Configuration** | Properties file ✅ | Same + Spring profiles |

## 🐛 Troubleshooting

### Database Connection Issues
```bash
# Check MySQL is running
mysql -u root -p

# Verify database exists
SHOW DATABASES;

# Check user permissions
SHOW GRANTS FOR 'root'@'localhost';

# Test connection from command line
mysql -u root -p banking_system
```

### Compilation Errors
```bash
# Clean and reinstall dependencies
mvn clean install

# Check Java version
java -version
javac -version

# Verify JAVA_HOME is set
echo $JAVA_HOME
```

### Runtime Errors
1. **ClassNotFoundException:** Check if all dependencies are in classpath
2. **SQLException:** Verify database connection parameters
3. **BCrypt errors:** Ensure jbcrypt dependency is properly loaded

## 🎓 Learning Outcomes

After completing this project, you will understand:

1. **Layered Architecture:** Model-DAO-Service-UI separation
2. **JDBC Programming:** Connection management, PreparedStatements, Transactions
3. **Security:** Password hashing, SQL injection prevention, input validation
4. **Database Design:** Normalized tables, foreign keys, indexes
5. **Maven:** Dependency management, project structure
6. **Design Patterns:** DAO pattern, Service layer pattern
7. **Console UI:** Menu-driven interfaces, user input handling
8. **Spring Migration:** How console applications translate to web applications

## 📝 Next Steps for Enhancement

1. **Unit Testing:** Add JUnit tests for service classes
2. **Logging:** Replace System.out with proper logging (SLF4J + Logback)
3. **Configuration:** Move hardcoded values to configuration files
4. **Exception Handling:** Create custom exceptions and global exception handling
5. **Account Types:** Implement different rules for SAVINGS vs CURRENT accounts
6. **Interest Calculation:** Add periodic interest calculation for savings accounts
7. **Audit Trail:** Track all admin and staff actions with timestamps
8. **Backup/Recovery:** Add database backup and recovery procedures

---

## 🚦 Quick Start Commands

```bash
# 1. Setup project directory
cd /c/Users/Harsh/OneDrive/Desktop/projects
mkdir banking-management-system
cd banking-management-system

# 2. Setup database (run in MySQL)
CREATE DATABASE banking_system;
USE banking_system;
# Then execute schema.sql and data.sql

# 3. Run application  
mvn clean compile
mvn exec:java -Dexec.mainClass="com.banking.ui.BankingApp"

# 4. Test with sample credentials
# Admin: admin/admin123
# Staff: STAFF001/staff123  
# Customer: BR0010001001/1234
```

**🎉 Your Banking Management System is now ready to use!**

Test all features, explore the code structure, and prepare for the Spring Boot migration. Good luck with your project! 🚀


//mvn exec:java -Dexec.mainClass="com.banking.ui.BankingApp";