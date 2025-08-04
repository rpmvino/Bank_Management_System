# Bank Management System (BMS)

A comprehensive Spring Boot-based Bank Management System with JWT authentication, customer management, and loan processing capabilities.

## 🏗️ Architecture Overview

The application follows a layered architecture pattern with clear separation of concerns:

```
src/main/java/com/bankmanagement/
├── BankManagementApplication.java          # Main Spring Boot application
├── config/                                 # Configuration classes
│   ├── SecurityConfig.java                # Spring Security configuration
│   ├── JwtAuthenticationFilter.java       # JWT authentication filter
│   └── JwtConfig.java                     # JWT properties configuration
├── controller/                            # REST API controllers
│   ├── AuthController.java                # Authentication endpoints
│   ├── CustomerController.java            # Customer management endpoints
│   └── LoanController.java                # Loan management endpoints
├── model/                                 # JPA entities
│   ├── Customer.java                      # Customer entity
│   └── Loan.java                          # Loan entity
├── dto/                                   # Data Transfer Objects
│   ├── AuthRequest.java                   # Login request DTO
│   ├── AuthResponse.java                  # Authentication response DTO
│   ├── CustomerRegistrationRequest.java   # Customer registration DTO
│   ├── ErrorResponse.java                 # Standardized error response
│   └── RefreshTokenRequest.java           # Token refresh DTO
├── service/                               # Business logic layer
│   ├── CustomerService.java               # Customer business logic
│   ├── LoanService.java                   # Loan business logic
│   ├── ValidationService.java             # Business validation logic
│   └── CustomUserDetailsService.java      # Spring Security user details
├── repository/                            # Data access layer
│   ├── CustomerRepository.java            # Customer data access
│   └── LoanRepository.java                # Loan data access
├── util/                                  # Utility classes
│   └── JwtUtil.java                       # JWT token utilities
└── exception/                             # Exception handling
    ├── GlobalExceptionHandler.java        # Global exception handler
    └── JwtAuthenticationException.java    # JWT-specific exceptions
```

## 🚀 Technology Stack

- **Framework**: Spring Boot 3.1.4
- **Language**: Java 17
- **Database**: MySQL 8.0.33 (with H2 as alternative)
- **ORM**: Spring Data JPA with Hibernate 6.2.9
- **Security**: Spring Security with JWT authentication
- **Build Tool**: Maven 3.11.0
- **Documentation**: OpenAPI/Swagger 2.2.0
- **Validation**: Jakarta Validation API 3.0.2
- **Utilities**: Lombok 1.18.30

## 📋 Features

### 🔐 Authentication & Authorization
- JWT-based stateless authentication
- Token refresh mechanism
- Role-based access control
- Secure password encryption (BCrypt)
- User-friendly error messages

### 👥 Customer Management
- Customer registration with comprehensive validation
- Profile management
- Secure authentication
- Data validation and sanitization

### 💰 Loan Management
- Loan application processing
- Loan history tracking
- Customer-specific loan views
- Loan validation and business rules

### ✅ Validation & Error Handling
- Comprehensive input validation
- Business logic validation
- Global exception handling
- User-friendly error responses
- Structured error messages

## 🛠️ Installation & Setup

### Prerequisites
- Java 17 or higher
- MySQL 8.0+ or H2 Database
- Maven 3.6+

### Database Setup
1. **MySQL Setup**:
   ```sql
   CREATE DATABASE sys;
   CREATE USER 'root'@'localhost' IDENTIFIED BY 'password';
   GRANT ALL PRIVILEGES ON sys.* TO 'root'@'localhost';
   FLUSH PRIVILEGES;
   ```

2. **H2 Setup** (Alternative):
   - Uncomment H2 configuration in `application.properties`
   - Comment out MySQL configuration

### Application Setup
1. **Clone the repository**:
   ```bash
   git clone <repository-url>
   cd BMS-master
   ```

2. **Configure database**:
   - Update `src/main/resources/application.properties`
   - Set your database credentials

3. **Build the application**:
   ```bash
   mvn clean compile
   ```

4. **Run the application**:
   ```bash
   mvn spring-boot:run
   ```

The application will start on `http://localhost:8084`

## 📚 API Documentation

### Base URL
```
http://localhost:8084
```

### Authentication Endpoints

#### 1. Register Customer
```http
POST /api/customers/register
Content-Type: application/json

{
    "name": "John Doe",
    "username": "john.doe",
    "password": "Secure@123",
    "address": "123 Main St, City",
    "state": "California",
    "country": "USA",
    "email": "john@example.com",
    "pan": "ABCDE1234F",
    "contactNumber": "+91-9876543210",
    "accountType": "SAVINGS"
}
```

#### 2. Login
```http
POST /api/auth/login
Content-Type: application/json

{
    "username": "john.doe",
    "password": "Secure@123"
}
```

#### 3. Refresh Token
```http
POST /api/auth/refresh
Content-Type: application/json

{
    "token": "your-refresh-token"
}
```

#### 4. Logout
```http
POST /api/auth/logout
Authorization: Bearer <your-jwt-token>
```

#### 5. Validate Token
```http
GET /api/auth/validate
Authorization: Bearer <your-jwt-token>
```

### Customer Management Endpoints

#### 1. Get Profile
```http
GET /api/customers/profile
Authorization: Bearer <your-jwt-token>
```

#### 2. Update Customer
```http
PUT /api/customers/{id}
Authorization: Bearer <your-jwt-token>
Content-Type: application/json

{
    "name": "Updated Name",
    "email": "updated@example.com",
    "contactNo": "+91-9876543210",
    "address": "Updated Address"
}
```

#### 3. Get All Customers
```http
GET /api/customers
Authorization: Bearer <your-jwt-token>
```

### Loan Management Endpoints

#### 1. Apply for Loan
```http
POST /api/loans/apply?customerId=1
Authorization: Bearer <your-jwt-token>
Content-Type: application/json

{
    "loanType": "PERSONAL",
    "loanAmount": 50000.0,
    "rateOfInterest": 12.5,
    "durationInYears": 3
}
```

#### 2. View Customer Loans
```http
GET /api/loans/view/{customerId}
Authorization: Bearer <your-jwt-token>
```

## 🔒 Security Features

### JWT Authentication
- **Token Expiration**: 24 hours (configurable)
- **Refresh Token Expiration**: 7 days (configurable)
- **Algorithm**: HS256
- **Secret Key**: Configurable in `application.properties`

### Password Security
- BCrypt password hashing
- Minimum 8 characters
- Must contain uppercase, lowercase, number, and special character

### Input Validation
- Bean validation annotations
- Custom business logic validation
- SQL injection prevention
- XSS protection


## ✅ Validation Rules

### Customer Registration Validation
- **Name**: 2-50 characters, letters and spaces only
- **Username**: 3-20 characters, alphanumeric with dots and underscores
- **Password**: 8-100 characters, must contain uppercase, lowercase, number, and special character
- **Email**: Valid email format, max 100 characters
- **PAN**: Exact format ABCDE1234F
- **Contact Number**: Valid phone number format
- **Account Type**: Must be SAVINGS, CURRENT, FIXED, or RECURRING

### Business Logic Validation
- Duplicate username check
- Duplicate email check
- Duplicate PAN check
- Age validation (18+ years)
- Indian mobile number validation
- State-country combination validation

## 🚨 Error Handling

### Error Response Format
```json
{
    "timestamp": "2025-08-05T00:10:30.123",
    "status": 400,
    "error": "Validation Error",
    "message": "Detailed error message",
    "path": "/api/customers/register"
}
```

### Common HTTP Status Codes
- **200**: Success
- **201**: Created
- **400**: Bad Request (Validation Error)
- **401**: Unauthorized (Authentication Required)
- **403**: Forbidden (Access Denied)
- **404**: Not Found
- **500**: Internal Server Error

## 🔧 Configuration

### Application Properties
```properties
# Server Configuration
server.port=8084

# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/sys
spring.datasource.username=root
spring.datasource.password=password

# JPA Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# JWT Configuration
jwt.secret=your-secret-key-should-be-very-long-and-secure
jwt.expiration=86400000
jwt.refresh-expiration=604800000
```

## 🧪 Testing

### Manual Testing with Postman
1. **Import the provided Postman collection**
2. **Set up environment variables**:
   - `base_url`: `http://localhost:8084`
   - `jwt_token`: (will be set after login)

### Test Scenarios
1. **Registration Flow**:
   - Register new customer
   - Verify validation errors
   - Test duplicate username/email

2. **Authentication Flow**:
   - Login with valid credentials
   - Test invalid credentials
   - Refresh token
   - Logout

3. **Protected Endpoints**:
   - Access with valid token
   - Access without token
   - Access with invalid token

4. **Loan Management**:
   - Apply for loan
   - View customer loans
   - Test authorization

## 🚀 Deployment

### Production Considerations
1. **Database**: Use production-grade MySQL/PostgreSQL
2. **JWT Secret**: Use strong, unique secret key
3. **HTTPS**: Enable SSL/TLS
4. **Logging**: Configure proper logging levels
5. **Monitoring**: Add health checks and metrics
6. **Security**: Review and harden security configuration

### Docker Deployment
```dockerfile
FROM openjdk:17-jdk-slim
COPY target/bank-management-1.0.0.jar app.jar
EXPOSE 8084
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests
5. Submit a pull request

## 📝 License

This project is licensed under the MIT License.

## 🆘 Support

For support and questions:
- Create an issue in the repository
- Check the API documentation at `/swagger-ui/`
- Review the application logs

## 🔄 Version History

- **v1.0.0**: Initial release with basic CRUD operations
- **v1.1.0**: Added JWT authentication
- **v1.2.0**: Enhanced validation and error handling
- **v1.3.0**: Added loan management features

---

**Note**: This is a development version. For production use, ensure proper security hardening and testing. 