# Spring Security Learning Project

This is a Spring Boot Maven project designed for learning Spring Security. The project includes basic entities, repositories, services, and controllers with an in-memory H2 database.

## 🔧 Fixed Issues

- ✅ **Data initialization order** - Fixed SQL script execution timing
- ✅ **Table creation** - Properly configured JPA to create tables before data insertion
- ✅ **Backup data loader** - Added CommandLineRunner for reliable data initialization
- ✅ **Error handling** - Improved configuration for smooth startup

## Technologies Used

- **Spring Boot 3.3.3** - Latest stable version
- **Java 17** - Minimum required version for Spring Boot 3.x
- **Spring Security** - Security framework (dependency only, no configuration yet)
- **Spring Data JPA** - Data persistence with JPA/Hibernate
- **H2 Database** - In-memory database for development and testing
- **Maven** - Build and dependency management

## Project Structure

```
src/
├── main/
│   ├── java/com/example/springsecurity/
│   │   ├── SpringSecurityLearningApplication.java  # Main application class
│   │   ├── config/                                 # Configuration classes
│   │   │   └── DataLoader.java                     # Sample data loader
│   │   ├── controllers/                            # REST controllers
│   │   │   ├── HomeController.java
│   │   │   ├── UserController.java
│   │   │   └── ProductController.java
│   │   ├── services/                               # Business logic layer
│   │   │   ├── UserService.java
│   │   │   └── ProductService.java
│   │   ├── repositories/                           # Data access layer
│   │   │   ├── UserRepository.java
│   │   │   └── ProductRepository.java
│   │   └── entities/                               # JPA entities
│   │       ├── User.java
│   │       └── Product.java
│   └── resources/
│       ├── application.properties                  # Configuration
│       └── data.sql                               # Sample data (backup)
└── pom.xml                                        # Maven configuration
```

## Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher

### Running the Application

1. Extract the zip file to your desired location
2. Navigate to the project root directory
3. Run the application:
   ```bash
   mvn spring-boot:run
   ```
4. The application will start on `http://localhost:8080`

You should see output like:
```
✅ Loaded 5 sample users
✅ Loaded 10 sample products
```

### Accessing the H2 Database Console

1. Open your browser and go to `http://localhost:8080/h2-console`
2. Use these connection details:
   - **JDBC URL**: `jdbc:h2:mem:securitydb`
   - **Username**: `sa`
   - **Password**: (leave empty)
3. Click "Connect" to access the database

## API Endpoints

### General Endpoints
- `GET /` - Welcome message
- `GET /public` - Public endpoint (will remain unsecured)
- `GET /admin` - Admin endpoint (will be secured for ADMIN role)
- `GET /user` - User endpoint (will be secured for authenticated users)

### User Management
- `GET /api/users` - Get all users
- `GET /api/users/{id}` - Get user by ID
- `GET /api/users/username/{username}` - Get user by username
- `GET /api/users/role/{role}` - Get users by role
- `GET /api/users/active` - Get active users
- `POST /api/users` - Create new user
- `PUT /api/users/{id}` - Update user
- `DELETE /api/users/{id}` - Delete user

### Product Management
- `GET /api/products` - Get all products
- `GET /api/products/{id}` - Get product by ID
- `GET /api/products/category/{category}` - Get products by category
- `GET /api/products/search?name={name}` - Search products by name
- `GET /api/products/price-range?minPrice={min}&maxPrice={max}` - Get products in price range
- `GET /api/products/available` - Get products with quantity > 0
- `POST /api/products` - Create new product
- `PUT /api/products/{id}` - Update product
- `PATCH /api/products/{id}/quantity?quantity={qty}` - Update product quantity
- `DELETE /api/products/{id}` - Delete product

## Sample Data

The project includes sample data that gets loaded automatically via DataLoader:

### Users
- **admin** (ADMIN role) - admin@example.com
- **johndoe** (USER role) - john@example.com  
- **janedoe** (USER role) - jane@example.com
- **manager** (MANAGER role) - manager@example.com
- **testuser** (USER role, disabled) - test@example.com

### Products
- Various electronics, furniture, appliances, and accessories with different prices and quantities

## Spring Security Integration

Currently, the project includes the Spring Security dependency but no security configuration. This means:

- **Spring Security is included** in the classpath
- **Default security is DISABLED** - all endpoints are accessible
- You can now start learning by adding security configurations

## Next Steps for Learning Spring Security

1. **Add Security Configuration**: Create `SecurityConfig.java`
2. **Enable Authentication**: Configure authentication providers  
3. **Add Password Encoding**: Use BCrypt for password hashing
4. **Implement Role-Based Access**: Secure endpoints by user roles
5. **Add JWT Support**: Implement token-based authentication
6. **Create Custom Login**: Build custom login/logout pages

## Testing the Setup

After running the application, test these URLs:
```bash
curl http://localhost:8080/
curl http://localhost:8080/api/users
curl http://localhost:8080/api/products
curl "http://localhost:8080/api/products/search?name=laptop"
```

This project provides a solid, working foundation for learning Spring Security concepts and implementations!
