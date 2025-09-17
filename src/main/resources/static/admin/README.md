# Product Catalog Admin Panel

A simple web interface to test all endpoints in the ProductController.

## Features

- **Get All Products**: View products with pagination, sorting, and search
- **Get Single Product**: Retrieve a specific product by UUID
- **Update Product**: Edit product details
- **Delete Product**: Remove a product
- **Import Products**: Upload CSV file to bulk import products

## Authentication

The admin panel uses Basic Authentication with credentials from `application.yml`:
- Username: `admin`
- Password: `admin123`

## Usage

1. Start the Spring Boot application
2. Navigate to `http://localhost:8080/admin/`
3. Use the various sections to test different endpoints

## CSV Import

The `product_import_anonymized.csv` file is available in this directory for testing the import functionality.

## Files

- `index.html` - Main admin interface
- `admin.js` - JavaScript functions for API calls
- `product_import_anonymized.csv` - Sample CSV file for testing import
- `README.md` - This documentation
