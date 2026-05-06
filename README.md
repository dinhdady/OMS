# 🚀 DELTA OMS - Order Management System

A comprehensive, enterprise-grade Order Management System built with modern Java technologies and senior-level architecture patterns.

## 📋 Table of Contents

- [🌟 Features](#-features)
- [🛠️ Technology Stack](#️-technology-stack)
- [📋 Requirements](#-requirements)
- [🚀 Quick Start](#-quick-start)
- [📁 Project Structure](#-project-structure)
- [🔐 Authentication & Security](#-authentication--security)
- [📚 API Documentation](#-api-documentation)
- [🧪 Testing](#-testing)
- [📊 Performance & Monitoring](#-performance--monitoring)
- [🔧 Configuration](#-configuration)
- [🚀 Deployment](#-deployment)
- [🤝 Contributing](#-contributing)
- [📄 License](#-license)

## 🌟 Features

### Core Business Features
- **Order Management**: Create, update, track, and manage orders
- **Customer Management**: Comprehensive customer data management
- **Product & Inventory**: Product catalog with inventory tracking
- **User Management**: Role-based access control with JWT authentication
- **Audit Logging**: Complete audit trail for all operations

### Technical Features
- **Enterprise Architecture**: Clean, layered architecture with separation of concerns
- **Advanced Security**: JWT + Refresh Token authentication with role-based access
- **Performance Monitoring**: Real-time performance tracking and slow method detection
- **Comprehensive Logging**: Structured logging with AOP-based method tracking
- **Caching Strategy**: Multi-level caching for performance optimization
- **Error Handling**: Global exception handling with proper error codes
- **API Documentation**: OpenAPI 3.0 documentation with Swagger UI
- **Testing Framework**: Comprehensive testing utilities and setup

## 🛠️ Technology Stack

### Backend
- **Java 21** - Latest Java LTS with modern features
- **Spring Boot 4.x** - Modern Spring framework
- **Spring Security 6** - Advanced security features
- **Spring Data JPA** - Data access layer
- **Hibernate 7.x** - ORM framework
- **MySQL 8.x** - Database

### Authentication & Security
- **JWT (jjwt 0.12.5)** - Token-based authentication
- **BCrypt** - Password encryption
- **Spring Security** - Authorization framework

### Development Tools
- **Lombok** - Code generation
- **MapStruct** - DTO mapping
- **Spring Boot AOP** - Aspect-oriented programming
- **Maven** - Build management

### Monitoring & Documentation
- **Spring Boot Actuator** - Application monitoring
- **OpenAPI 3.0** - API documentation
- **Swagger UI** - Interactive API docs

## 📋 Requirements

- **Java 21** or higher
- **Maven 3.8** or higher
- **MySQL 8.0** or higher
- **IDE** (IntelliJ IDEA, Eclipse, or VS Code)

## 🚀 Quick Start

### 1. Clone the Repository
```bash
git clone <repository-url>
cd oms
```

### 2. Database Setup
```sql
CREATE DATABASE management_system;
```

### 3. Configuration
Update `src/main/resources/application.yaml`:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/management_system?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
    username: your_username
    password: your_password
```

### 4. Build and Run
```bash
# Build the project
./mvnw clean compile

# Run the application
./mvnw spring-boot:run
```

### 5. Access the Application
- **API Base URL**: `http://localhost:8080`
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **Health Check**: `http://localhost:8080/actuator/health`

## 📁 Project Structure

```
src/main/java/com/delta/oms/
├── 📂 auth/                          # Authentication module
│   ├── 📂 controller/                 # Auth controllers
│   ├── 📂 dto/                        # Auth DTOs
│   ├── 📂 entity/                     # Auth entities
│   ├── 📂 repository/                 # Auth repositories
│   ├── 📂 service/                    # Auth services
│   └── 📂 config/                     # Security configuration
├── 📂 common/                        # Common utilities
│   ├── 📂 config/                     # Common configurations
│   ├── 📂 dto/                        # Common DTOs
│   ├── 📂 entity/                     # Base entities
│   ├── 📂 exception/                  # Exception handling
│   ├── 📂 logging/                    # Logging aspects
│   ├── 📂 monitoring/                 # Performance monitoring
│   ├── 📂 security/                   # Security utilities
│   └── 📂 validation/                 # Validation utilities
├── 📂 controller/                    # Business controllers
├── 📂 dto/                           # Business DTOs
├── 📂 entity/                        # Business entities
├── 📂 repository/                    # Data repositories
├── 📂 service/                       # Business services
├── 📂 util/                          # Utility classes
└── 📄 OmsApplication.java             # Main application class
```

## 🔐 Authentication & Security

### JWT Authentication Flow
1. **Login**: User authenticates with username/password
2. **Token Generation**: System generates JWT + Refresh Token
3. **Access**: JWT used for API access (24 hours)
4. **Refresh**: Refresh Token used to get new JWT (7 days)

### Security Features
- **Password Complexity**: Minimum 8 characters with uppercase, lowercase, numbers, and special characters
- **Email Validation**: Proper email format validation
- **Role-Based Access**: ADMIN, STAFF, USER roles
- **Security Events**: Comprehensive security event logging
- **Token Validation**: Automatic token validation and refresh

### Default Admin User
The application automatically creates a default admin user on startup:
- **Username**: `admin`
- **Password**: `Admin123!`
- **Role**: `ADMIN`

## 📚 API Documentation

### Swagger UI
Access interactive API documentation at: `http://localhost:8080/swagger-ui.html`

### Authentication
All protected endpoints require JWT authentication:
```http
Authorization: Bearer <your-jwt-token>
```

### Main Endpoints

#### Authentication
- `POST /api/auth/login` - User login
- `POST /api/auth/refresh` - Refresh JWT token
- `POST /api/auth/logout` - User logout

#### Orders
- `GET /api/orders` - Get all orders
- `POST /api/orders` - Create new order
- `GET /api/orders/{id}` - Get order by ID
- `PUT /api/orders/{id}` - Update order
- `DELETE /api/orders/{id}` - Delete order

#### Customers
- `GET /api/customers` - Get all customers
- `POST /api/customers` - Create new customer
- `GET /api/customers/{id}` - Get customer by ID
- `PUT /api/customers/{id}` - Update customer
- `DELETE /api/customers/{id}` - Delete customer

#### Products
- `GET /api/products` - Get all products
- `POST /api/products` - Create new product
- `GET /api/products/{id}` - Get product by ID
- `PUT /api/products/{id}` - Update product
- `DELETE /api/products/{id}` - Delete product

## 🧪 Testing

### Running Tests
```bash
# Run all tests
./mvnw test

# Run tests with coverage
./mvnw test jacoco:report

# Run specific test class
./mvnw test -Dtest=AuthServiceTest
```

### Test Structure
```
src/test/java/com/delta/oms/
├── 📂 common/                        # Test utilities
│   └── 📄 TestUtil.java              # Test helper utilities
├── 📂 auth/                          # Authentication tests
├── 📂 controller/                    # Controller tests
├── 📂 service/                       # Service tests
└── 📂 repository/                    # Repository tests
```

### Test Utilities
- **TestUtil**: Helper class for MockMvc operations
- **JSON Serialization**: Automatic JSON conversion utilities
- **Test Logging**: Structured test result logging

## 📊 Performance & Monitoring

### Performance Monitoring
- **Method Execution Time**: Track execution time for all service methods
- **Slow Method Detection**: Automatic detection of slow methods (>1000ms)
- **Performance Metrics**: Collection and reporting of performance data

### Logging Strategy
- **Structured Logging**: AOP-based logging for all layers
- **Performance Logging**: Execution time tracking
- **Security Events**: Comprehensive security event logging
- **Error Logging**: Detailed error tracking and reporting

### Health Checks
Access application health at: `http://localhost:8080/actuator/health`

## 🔧 Configuration

### Application Configuration
Main configuration file: `src/main/resources/application.yaml`

### Key Configuration Sections
```yaml
# Database Configuration
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/management_system
    username: root
    password: your_password

# JWT Configuration
app:
  jwt:
    secret: your-super-secret-key
    expiration: 86400000 # 24 hours
    refresh-expiration: 604800000 # 7 days

# Server Configuration
server:
  port: 8080
```

### Environment-Specific Configuration
- `application-dev.yaml` - Development environment
- `application-prod.yaml` - Production environment
- `application-test.yaml` - Test environment

## 🚀 Deployment

### Production Deployment

#### 1. Build the Application
```bash
./mvnw clean package -DskipTests
```

#### 2. Database Setup
```bash
# Create production database
mysql -u root -p -e "CREATE DATABASE management_system_prod;"

# Run migrations (if applicable)
```

#### 3. Environment Configuration
Set environment variables:
```bash
export SPRING_PROFILES_ACTIVE=prod
export DB_URL=jdbc:mysql://your-db-host:3306/management_system_prod
export DB_USERNAME=your_username
export DB_PASSWORD=your_password
export JWT_SECRET=your-production-secret-key
```

#### 4. Run the Application
```bash
java -jar oms-0.0.1-SNAPSHOT.jar
```

### Docker Deployment
```dockerfile
# Dockerfile example
FROM openjdk:21-jre-slim
COPY target/oms-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

```bash
# Build and run
docker build -t delta-oms .
docker run -p 8080:8080 delta-oms
```

## 🤝 Contributing

### Development Guidelines
1. **Code Style**: Follow Java coding conventions
2. **Testing**: Write comprehensive tests for new features
3. **Documentation**: Update API documentation for new endpoints
4. **Security**: Follow security best practices
5. **Performance**: Consider performance implications

### Git Workflow
1. Create feature branch from `develop`
2. Implement changes with tests
3. Submit pull request with description
4. Code review and merge

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🆘 Support

For support and questions:
- **Email**: support@delta-oms.com
- **Documentation**: Check the API documentation
- **Issues**: Create GitHub issues for bugs and feature requests

## 🔄 Version History

### v1.0.0 (Current)
- ✅ Complete Order Management System
- ✅ JWT Authentication with Refresh Tokens
- ✅ Role-Based Access Control
- ✅ Performance Monitoring
- ✅ Comprehensive Error Handling
- ✅ API Documentation
- ✅ Testing Framework
- ✅ Enterprise Architecture

---

**Built with ❤️ using Java 21 and Spring Boot 4.x**
