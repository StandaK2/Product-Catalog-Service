# Product Catalog Service - Testing Instructions

## 🚀 How to Run

1. **Start Database**:
   ```bash
   docker-compose up -d
   ```

2. **Run Application**:
   ```bash
   ./gradlew bootRun
   ```

## 🌐 URLs

| Service | URL |
|---------|-----|
| **API** | `http://localhost:8080` |
| **Swagger UI** | `http://localhost:8080/api-docs/swagger-ui.html` |
| **Testing Portal** | `http://localhost:8080/admin/index.html` |

**Authentication**: `admin` / `admin123`

## 📁 Fixed CSV File

**File**: `product_import_anonymized_fixed.csv`
- **Records**: 13,284 products
- **Structure**: `uuid,gold_id,long_name,short_name,iow_unit_type,healthy_category`
- **Unit Types**: PIECE, KILOGRAM, LITER, GRAM
- **Categories**: Other, Processed Meat & Dairy, Bread, etc.

## 🏗️ Components

### Controllers
- **`ProductController`** - REST API endpoints (GET, PUT, DELETE, POST import)

### Services
- **`ProductService`** - Update and delete operations
- **`ProductFinderService`** - Product retrieval with pagination
- **`ProductImportService`** - CSV file processing

## 🧪 Test Files

### Unit Tests
- **`ProductControllerTest.kt`** - Controller endpoint testing

### Integration Tests
- **`ProductServiceIT.kt`** - Product operations
- **`ProductImportServiceIT.kt`** - CSV import functionality
- **`ProductFinderServiceIT.kt`** - Product retrieval

### Run Tests
```bash
# All tests
./gradlew test

# Unit tests only
./gradlew test --tests "*Test"

# Integration tests only
./gradlew test --tests "*IT"
```

## ✅ Status
- All API endpoints implemented
- CSV import working
- Pagination supported
- Tests passing
- Swagger UI available
