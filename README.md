# Product Catalog Service - Final Testing Instructions

## 🎯 Project Overview

This is a complete **Product Catalog Service** built with Spring Boot 3.x and Kotlin, implementing a REST API for managing product catalog information for an e-commerce platform.

## 🚀 How to Run the Application

### Prerequisites
- Java 21+
- Docker and Docker Compose
- Gradle (or use the included Gradle wrapper)

### Step 1: Start the Database
```bash
# Start PostgreSQL database using Docker Compose
docker-compose up -d

# Verify database is running
docker-compose ps
```

### Step 2: Run the Application
```bash
# Using Gradle wrapper
./gradlew bootRun

# Or using Gradle directly
gradle bootRun
```

The application will start on **port 8080** by default.

## 🌐 Application URLs

| Service | URL | Description |
|---------|-----|-------------|
| **API Base URL** | `http://localhost:8080` | Main application endpoint |
| **Swagger UI** | `http://localhost:8080/api-docs/swagger-ui.html` | Interactive API documentation |
| **Admin Portal** | `http://localhost:8080/admin/` | HTML testing interface |
| **API Documentation** | `http://localhost:8080/api-docs` | OpenAPI JSON specification |

## 📊 API Endpoints

| Method | Endpoint | Description | Authentication |
|--------|----------|-------------|----------------|
| `GET` | `/api/v1/products` | List all products with pagination | Basic Auth |
| `GET` | `/api/v1/products/{id}` | Get product by ID | Basic Auth |
| `PUT` | `/api/v1/products/{id}` | Update existing product | Basic Auth |
| `DELETE` | `/api/v1/products/{id}` | Delete product (soft delete) | Basic Auth |
| `POST` | `/api/v1/products/import` | Import products from CSV file | Basic Auth |

### Authentication
- **Username**: `admin`
- **Password**: `admin123`

### Pagination Parameters
- `page`: Page number (default: 0)
- `size`: Page size (default: 10)
- `sort`: Sort field and direction (default: `createdAt,desc`)

Example: `GET /api/v1/products?page=0&size=20&sort=name,asc`

## 📁 Fixed CSV Import File

The project includes a fixed CSV file: `product_import_anonymized_fixed.csv`

### CSV Structure
```csv
uuid,gold_id,long_name,short_name,iow_unit_type,healthy_category
d3cd0675-a1f7-4aa6-835c-8191eae20343,72933054,NŮŽKY VELKÉ KOV.,NŮŽKY VELKÉ KOV.,PIECE,Other
e470ba23-af86-48a3-9519-f3cc0493e860,73842336,UNI B&J PEANUT BUTTER 500ML,UNI B&J PEAN.BUTT500,PIECE,Other
...
```

### Fixed Data Structure
- **uuid**: Unique identifier for each product
- **gold_id**: Product identifier (8-digit number)
- **long_name**: Full product name
- **short_name**: Abbreviated product name
- **iow_unit_type**: Unit type (PIECE, KILOGRAM, LITER, GRAM)
- **healthy_category**: Health category (Other, Processed Meat & Dairy, etc.)

### Data Statistics
- **Total Records**: 13,284 products
- **Unit Types**: PIECE (primary), KILOGRAM, LITER, GRAM
- **Health Categories**: Other, Processed Meat & Dairy, Bread, Fruits and Vegetables, Red Meat and Fish

## 🏗️ Architecture & Components

### Controllers
- **`ProductController`** (`/src/main/kotlin/com/albert/catalog/product/controller/`)
  - Handles all REST API endpoints
  - Implements pagination, validation, and error handling
  - Supports CSV file upload for product import

### Services
- **`ProductService`** (`/src/main/kotlin/com/albert/catalog/product/service/`)
  - Manages product updates and soft deletion
  - Transactional operations

- **`ProductFinderService`** (`/src/main/kotlin/com/albert/catalog/product/service/`)
  - Handles product retrieval operations
  - Supports pagination and filtering

- **`ProductImportService`** (`/src/main/kotlin/com/albert/catalog/product/service/`)
  - Processes CSV file imports
  - Validates and transforms CSV data
  - Batch processing for performance

### Entities & Models
- **`Product`** (`/src/main/kotlin/com/albert/catalog/product/entity/`)
  - Main product entity with JPA annotations
  - Soft delete functionality
  - Audit fields (createdAt, updatedAt)

- **`ProductCsvRecord`** (`/src/main/kotlin/com/albert/catalog/product/model/`)
  - CSV parsing model with validation

### Configuration
- **`SecurityConfig`** - Basic authentication setup
- **`SwaggerConfig`** - OpenAPI documentation configuration
- **`JacksonConfig`** - JSON serialization configuration

## 🧪 Test Coverage

### Test Files Structure
```
src/test/kotlin/com/albert/catalog/
├── product/
│   ├── controller/
│   │   └── ProductControllerTest.kt          # Unit tests for REST endpoints
│   └── service/
│       ├── ProductServiceIT.kt               # Integration tests for product operations
│       ├── ProductImportServiceIT.kt         # Integration tests for CSV import
│       └── ProductFinderServiceIT.kt         # Integration tests for product retrieval
├── ControllerTest.kt                         # Base controller test configuration
├── IntegrationTest.kt                        # Base integration test configuration
└── IntegrationTestDataHelper.kt              # Test data helper utilities
```

### Test Categories

#### 1. Unit Tests (`ProductControllerTest.kt`)
- **Controller endpoint testing** with MockMvc
- **Authentication verification** for all endpoints
- **Request/response validation** with JSON assertions
- **Error handling** scenarios
- **CSV upload testing** with mock files

#### 2. Integration Tests
- **`ProductServiceIT.kt`**: Product update and deletion operations
- **`ProductImportServiceIT.kt`**: CSV import functionality with real data
- **`ProductFinderServiceIT.kt`**: Product retrieval and pagination

### Test Features
- **Database integration** with test containers
- **Real CSV data processing** (20 sample products)
- **Transaction testing** with rollback
- **Data validation** and transformation testing
- **Performance testing** for batch operations

## 🛠️ Running Tests

### Run All Tests
```bash
./gradlew test
```

### Run Specific Test Categories
```bash
# Unit tests only
./gradlew test --tests "*Test"

# Integration tests only
./gradlew test --tests "*IT"

# Specific test class
./gradlew test --tests "ProductControllerTest"
```

### Test Reports
Test reports are generated in: `build/reports/tests/test/index.html`

## 🔧 Development Tools

### Database Management
- **Host**: localhost:5432
- **Database**: product_catalog_db
- **Username**: postgres
- **Password**: postgres

### Application Configuration
- **Port**: 8080
- **Context Path**: `/`
- **File Upload Limit**: 10MB
- **Batch Size**: 1000 records

## 📋 Testing Checklist

### Manual Testing
- [ ] Start application and verify health
- [ ] Access Swagger UI and explore API documentation
- [ ] Test all CRUD operations via Swagger UI
- [ ] Import CSV file using admin portal
- [ ] Verify pagination works correctly
- [ ] Test authentication with valid/invalid credentials

### Automated Testing
- [ ] Run unit tests: `./gradlew test --tests "*Test"`
- [ ] Run integration tests: `./gradlew test --tests "*IT"`
- [ ] Verify test coverage in reports
- [ ] Check CSV import with sample data

## 🎉 Project Completion Status

✅ **All Requirements Implemented**:
- Complete REST API with all required endpoints
- Pagination support
- CSV import functionality
- Global exception handling
- Comprehensive test coverage
- Swagger UI documentation
- Basic authentication
- Soft delete functionality
- Database integration with PostgreSQL

✅ **Bonus Features**:
- Admin HTML testing portal
- Comprehensive error handling
- Audit fields (createdAt, updatedAt)
- Batch processing for CSV import
- Clean architecture with separation of concerns

## 🚀 Next Steps

1. **Start the application** using the instructions above
2. **Access Swagger UI** to explore the API
3. **Use the admin portal** for manual testing
4. **Import the provided CSV file** to populate the database
5. **Run automated tests** to verify functionality

---

**Happy Testing! 🎯**