// Product Catalog Admin Portal - Enhanced JavaScript

const API_BASE_URL = '/api/v1/products';
const BASIC_AUTH = 'Basic ' + btoa('admin:admin123'); // Base64 encode admin:admin123

// Application State
class AppState {
    constructor() {
        this.currentPage = 0;
        this.currentSize = 10;
        this.currentSort = 'createdAt,DESC';
        this.totalPages = 0;
        this.currentProductsData = null;
        this.activeEndpoint = 'list-products';
    }
}

const appState = new AppState();

// Navigation Manager
class NavigationManager {
    constructor() {
        this.setupNavigation();
    }

    setupNavigation() {
        const navItems = document.querySelectorAll('.nav-item');
        navItems.forEach(item => {
            item.addEventListener('click', (e) => {
                const endpoint = e.currentTarget.dataset.endpoint;
                this.switchEndpoint(endpoint);
            });
        });
    }

    switchEndpoint(endpointId) {
        // Update active nav item
        document.querySelectorAll('.nav-item').forEach(item => {
            item.classList.remove('active');
        });
        document.querySelector(`[data-endpoint="${endpointId}"]`).classList.add('active');

        // Show corresponding endpoint card
        document.querySelectorAll('.endpoint-card').forEach(card => {
            card.classList.remove('active');
        });
        document.getElementById(endpointId).classList.add('active');

        appState.activeEndpoint = endpointId;
    }
}

// API Service
class ApiService {
    static async call(url, options = {}) {
        const defaultHeaders = {
            'Authorization': BASIC_AUTH,
            'Content-Type': 'application/json'
        };
        
        // For FormData, don't set Content-Type (browser will set it with boundary)
        if (options.body instanceof FormData) {
            delete defaultHeaders['Content-Type'];
        }
        
        const config = {
            ...options,
            headers: {
                ...defaultHeaders,
                ...options.headers
            }
        };
        
        try {
            const response = await fetch(url, config);
            const responseData = {
                status: response.status,
                statusText: response.statusText,
                ok: response.ok
            };
            
            // Clone the response so we can read it multiple times if needed
            const responseClone = response.clone();
            
            // Try to parse JSON response
            try {
                responseData.data = await response.json();
            } catch (e) {
                // If not JSON, get text from the cloned response
                try {
                    responseData.data = await responseClone.text();
                } catch (textError) {
                    responseData.data = 'Unable to read response body';
                }
            }
            
            return responseData;
        } catch (error) {
            return {
                status: 0,
                statusText: 'Network Error',
                ok: false,
                data: error.message
            };
        }
    }
}

// UI Manager
class UIManager {
    static showLoading(endpointType) {
        const loadingElement = document.getElementById(`${endpointType}-loading`);
        if (loadingElement) {
            loadingElement.style.display = 'inline-block';
        }
    }

    static hideLoading(endpointType) {
        const loadingElement = document.getElementById(`${endpointType}-loading`);
        if (loadingElement) {
            loadingElement.style.display = 'none';
        }
    }

    static displayResponse(endpointType, response, isSuccess = null) {
        const responseSection = document.getElementById(`${endpointType}-response`);
        const statusElement = document.getElementById(`${endpointType}-status`);
        const bodyElement = document.getElementById(`${endpointType}-body`);
        
        if (!responseSection || !statusElement || !bodyElement) return;

        responseSection.classList.add('show');
        
        const success = isSuccess !== null ? isSuccess : response.ok;
        statusElement.className = `response-status ${success ? 'status-success' : 'status-error'}`;
        statusElement.textContent = `${response.status} ${response.statusText}`;
        
        // Enhanced error response formatting
        let displayText;
        if (typeof response.data === 'object') {
            // Check if it's a structured error response
            if (!success && response.data) {
                displayText = this.formatErrorResponse(response.data);
            } else {
                displayText = JSON.stringify(response.data, null, 2);
            }
        } else {
            displayText = response.data;
        }
        
        bodyElement.textContent = displayText;
    }

    static formatErrorResponse(errorData) {
        // Handle Spring Boot default error format
        if (errorData.timestamp && errorData.status && errorData.error) {
            const formatted = {
                'Error Type': errorData.error,
                'Status Code': errorData.status,
                'Path': errorData.path || 'N/A',
                'Timestamp': new Date(errorData.timestamp).toLocaleString(),
                'Message': errorData.message || 'No additional details provided'
            };
            
            // Add any additional fields
            Object.keys(errorData).forEach(key => {
                if (!['timestamp', 'status', 'error', 'path', 'message'].includes(key)) {
                    formatted[key] = errorData[key];
                }
            });
            
            return JSON.stringify(formatted, null, 2);
        }
        
        // Handle custom ErrorResponse format
        if (errorData.code && errorData.message) {
            const formatted = {
                'Error Code': errorData.code,
                'Message': errorData.message,
                'Status': errorData.status,
                'Timestamp': errorData.timestamp ? new Date(errorData.timestamp).toLocaleString() : 'N/A'
            };
            return JSON.stringify(formatted, null, 2);
        }
        
        // Fallback to regular JSON formatting
        return JSON.stringify(errorData, null, 2);
    }

    static showAlert(message, type = 'success') {
        const alertDiv = document.createElement('div');
        alertDiv.className = `alert alert-${type}`;
        alertDiv.innerHTML = `
            <i class="fas fa-${type === 'success' ? 'check-circle' : 'exclamation-triangle'}"></i>
            ${message}
        `;
        
        const mainContent = document.querySelector('.main-content');
        const pageHeader = document.querySelector('.page-header');
        mainContent.insertBefore(alertDiv, pageHeader.nextSibling);
        
        // Remove alert after 5 seconds
        setTimeout(() => {
            alertDiv.remove();
        }, 5000);
    }
}

// Product Management Functions
async function getProducts() {
    const page = parseInt(document.getElementById('page').value) || 0;
    const size = parseInt(document.getElementById('size').value) || 10;
    const sort = document.getElementById('sort').value || 'createdAt,DESC';
    
    appState.currentPage = page;
    appState.currentSize = size;
    appState.currentSort = sort;
    
    const params = new URLSearchParams({
        page: page,
        size: size,
        sort: sort
    });
    
    UIManager.showLoading('list');
    
    try {
        const response = await ApiService.call(`${API_BASE_URL}?${params}`);
        
        UIManager.hideLoading('list');
        UIManager.displayResponse('list', response);
        
        if (response.ok && response.data) {
            appState.currentProductsData = response.data;
            appState.totalPages = response.data.totalPages;
            ProductGrid.display(response.data);
            PaginationManager.update(response.data);
            UIManager.showAlert(`Successfully loaded ${response.data.totalElements} products`, 'success');
        } else {
            document.getElementById('products-grid').innerHTML = '<p>No products found or error occurred.</p>';
            document.getElementById('pagination').style.display = 'none';
            UIManager.showAlert('Failed to load products', 'error');
        }
    } catch (error) {
        UIManager.hideLoading('list');
        UIManager.showAlert('Network error occurred', 'error');
        console.error('Error fetching products:', error);
    }
}

// Product Grid Manager
class ProductGrid {
    static display(data) {
        const grid = document.getElementById('products-grid');
        grid.innerHTML = '';
        
        if (!data.content || data.content.length === 0) {
            grid.innerHTML = '<p>No products found.</p>';
            return;
        }
        
        data.content.forEach(product => {
            const card = document.createElement('div');
            card.className = 'product-card';
            card.innerHTML = `
                <div class="product-header">
                    <div class="product-name">${this.escapeHtml(product.longName)}</div>
                    <div class="product-id">${product.id}</div>
                </div>
                <div class="product-details">
                    <div class="product-detail">
                        <span class="product-detail-label">Gold ID:</span>
                        <span class="product-detail-value">${product.goldId}</span>
                    </div>
                    <div class="product-detail">
                        <span class="product-detail-label">Short Name:</span>
                        <span class="product-detail-value">${this.escapeHtml(product.shortName)}</span>
                    </div>
                    <div class="product-detail">
                        <span class="product-detail-label">Unit Type:</span>
                        <span class="product-detail-value">${product.unitType}</span>
                    </div>
                    <div class="product-detail">
                        <span class="product-detail-label">Category:</span>
                        <span class="product-detail-value">${product.healthyCategory}</span>
                    </div>
                </div>
                <div class="product-actions">
                    <button class="btn btn-success btn-sm" onclick="FormHelper.fillGetProductForm('${product.id}')" title="Get product details">
                        <i class="fas fa-eye"></i> Get
                    </button>
                    <button class="btn btn-primary btn-sm" onclick="FormHelper.fillUpdateForm('${product.id}', '${product.goldId}', '${this.escapeHtml(product.longName)}', '${this.escapeHtml(product.shortName)}', '${product.unitType}', '${product.healthyCategory}')" title="Edit product">
                        <i class="fas fa-edit"></i> Edit
                    </button>
                    <button class="btn btn-danger btn-sm" onclick="FormHelper.fillDeleteForm('${product.id}')" title="Delete product">
                        <i class="fas fa-trash"></i> Delete
                    </button>
                </div>
            `;
            grid.appendChild(card);
        });
    }

    static escapeHtml(text) {
        return text.replace(/'/g, "\\'").replace(/"/g, '\\"').replace(/</g, '&lt;').replace(/>/g, '&gt;');
    }
}

// Pagination Manager
class PaginationManager {
    static update(data) {
        const pagination = document.getElementById('pagination');
        const pageInfo = document.getElementById('pageInfo');
        
        pagination.style.display = 'flex';
        pageInfo.textContent = `Page ${data.page + 1} of ${data.totalPages} (${data.totalElements} total products)`;
        
        // Update page input
        document.getElementById('page').value = data.page;
    }

    static async previousPage() {
        if (appState.currentPage > 0) {
            document.getElementById('page').value = appState.currentPage - 1;
            await getProducts();
        }
    }

    static async nextPage() {
        if (appState.currentPage < appState.totalPages - 1) {
            document.getElementById('page').value = appState.currentPage + 1;
            await getProducts();
        }
    }
}

// Form Helper
class FormHelper {
    static fillUpdateForm(id, goldId, longName, shortName, unitType, healthyCategory) {
        document.getElementById('updateProductId').value = id;
        document.getElementById('goldId').value = goldId;
        document.getElementById('longName').value = longName;
        document.getElementById('shortName').value = shortName;
        document.getElementById('unitType').value = unitType;
        document.getElementById('healthyCategory').value = healthyCategory;
        
        // Switch to update endpoint
        const navManager = new NavigationManager();
        navManager.switchEndpoint('update-product');
        
        // Scroll to form
        document.getElementById('update-product').scrollIntoView({ behavior: 'smooth' });
    }

    static fillDeleteForm(id) {
        document.getElementById('deleteProductId').value = id;
        
        // Switch to delete endpoint
        const navManager = new NavigationManager();
        navManager.switchEndpoint('delete-product');
        
        // Scroll to form
        document.getElementById('delete-product').scrollIntoView({ behavior: 'smooth' });
    }

    static fillGetProductForm(id) {
        document.getElementById('productId').value = id;
        
        // Switch to get endpoint
        const navManager = new NavigationManager();
        navManager.switchEndpoint('get-product');
        
        // Scroll to form
        document.getElementById('get-product').scrollIntoView({ behavior: 'smooth' });
    }
}

// Pagination functions (keeping for backward compatibility)
async function previousPage() {
    await PaginationManager.previousPage();
}

async function nextPage() {
    await PaginationManager.nextPage();
}

// Get single product
async function getProduct() {
    const productId = document.getElementById('productId').value.trim();
    
    if (!productId) {
        UIManager.showAlert('Please enter a product UUID', 'error');
        return;
    }
    
    UIManager.showLoading('get');
    
    try {
        const response = await ApiService.call(`${API_BASE_URL}/${productId}`);
        
        UIManager.hideLoading('get');
        UIManager.displayResponse('get', response);
        
        if (response.ok) {
            UIManager.showAlert('Product retrieved successfully', 'success');
        } else {
            UIManager.showAlert('Failed to retrieve product', 'error');
        }
    } catch (error) {
        UIManager.hideLoading('get');
        UIManager.showAlert('Network error occurred', 'error');
        console.error('Error fetching product:', error);
    }
}

// Update product
async function updateProduct() {
    const productId = document.getElementById('updateProductId').value.trim();
    const goldId = document.getElementById('goldId').value.trim();
    const longName = document.getElementById('longName').value.trim();
    const shortName = document.getElementById('shortName').value.trim();
    const unitType = document.getElementById('unitType').value;
    const healthyCategory = document.getElementById('healthyCategory').value;
    
    if (!productId || !goldId || !longName || !shortName) {
        UIManager.showAlert('Please fill in all required fields', 'error');
        return;
    }
    
    if (goldId.length !== 8) {
        UIManager.showAlert('Gold ID must be exactly 8 characters', 'error');
        return;
    }
    
    const requestBody = {
        goldId,
        longName,
        shortName,
        unitType,
        healthyCategory
    };
    
    UIManager.showLoading('update');
    
    try {
        const response = await ApiService.call(`${API_BASE_URL}/${productId}`, {
            method: 'PUT',
            body: JSON.stringify(requestBody)
        });
        
        UIManager.hideLoading('update');
        UIManager.displayResponse('update', response);
        
        if (response.ok) {
            UIManager.showAlert('Product updated successfully', 'success');
        } else {
            UIManager.showAlert('Failed to update product', 'error');
        }
    } catch (error) {
        UIManager.hideLoading('update');
        UIManager.showAlert('Network error occurred', 'error');
        console.error('Error updating product:', error);
    }
}

// Delete product
async function deleteProduct() {
    const productId = document.getElementById('deleteProductId').value.trim();
    
    if (!productId) {
        UIManager.showAlert('Please enter a product UUID', 'error');
        return;
    }
    
    if (!confirm('Are you sure you want to delete this product? This action cannot be undone.')) {
        return;
    }
    
    UIManager.showLoading('delete');
    
    try {
        const response = await ApiService.call(`${API_BASE_URL}/${productId}`, {
            method: 'DELETE'
        });
        
        UIManager.hideLoading('delete');
        UIManager.displayResponse('delete', response, response.status === 204);
        
        if (response.status === 204) {
            UIManager.showAlert('Product deleted successfully', 'success');
            // Clear the form
            document.getElementById('deleteProductId').value = '';
        } else {
            UIManager.showAlert('Failed to delete product', 'error');
        }
    } catch (error) {
        UIManager.hideLoading('delete');
        UIManager.showAlert('Network error occurred', 'error');
        console.error('Error deleting product:', error);
    }
}

// Import products from CSV
async function importProducts() {
    const fileInput = document.getElementById('csvFile');
    const file = fileInput.files[0];
    
    if (!file) {
        UIManager.showAlert('Please select a CSV file', 'error');
        return;
    }
    
    if (!file.name.toLowerCase().endsWith('.csv')) {
        UIManager.showAlert('Please select a valid CSV file', 'error');
        return;
    }
    
    const formData = new FormData();
    formData.append('file', file);
    
    UIManager.showLoading('import');
    
    try {
        const response = await ApiService.call(`${API_BASE_URL}/import`, {
            method: 'POST',
            body: formData
        });
        
        UIManager.hideLoading('import');
        UIManager.displayResponse('import', response);
        
        if (response.ok) {
            const importCount = response.data?.importedCount || 0;
            UIManager.showAlert(`CSV import completed successfully! Imported ${importCount} products.`, 'success');
            // Clear the file input
            fileInput.value = '';
        } else {
            // Extract error message from response for more specific feedback
            let errorMessage = 'Failed to import CSV file';
            if (response.data) {
                if (response.data.message) {
                    errorMessage = `Import failed: ${response.data.message}`;
                } else if (response.data.error) {
                    errorMessage = `Import failed: ${response.data.error}`;
                }
            }
            UIManager.showAlert(errorMessage, 'error');
        }
    } catch (error) {
        UIManager.hideLoading('import');
        UIManager.showAlert('Network error occurred', 'error');
        console.error('Error importing products:', error);
    }
}

// Application Initialization
class AppInitializer {
    static init() {
        // Initialize navigation
        new NavigationManager();
        
        // Setup event listeners
        this.setupEventListeners();
    }
    
    static setupEventListeners() {
        // Enter key listeners for form inputs
        document.getElementById('productId')?.addEventListener('keypress', function(e) {
            if (e.key === 'Enter') {
                getProduct();
            }
        });

        document.getElementById('page')?.addEventListener('keypress', function(e) {
            if (e.key === 'Enter') {
                getProducts();
            }
        });

        document.getElementById('size')?.addEventListener('keypress', function(e) {
            if (e.key === 'Enter') {
                getProducts();
            }
        });
        
        // Form validation listeners
        document.getElementById('goldId')?.addEventListener('input', function(e) {
            const value = e.target.value;
            if (value.length > 8) {
                e.target.value = value.substring(0, 8);
            }
        });
        
        document.getElementById('longName')?.addEventListener('input', function(e) {
            const value = e.target.value;
            if (value.length > 500) {
                e.target.value = value.substring(0, 500);
            }
        });
    }
}

// Helper functions (keeping for backward compatibility)
function fillUpdateForm(id, goldId, longName, shortName, unitType, healthyCategory) {
    FormHelper.fillUpdateForm(id, goldId, longName, shortName, unitType, healthyCategory);
}

function fillDeleteForm(id) {
    FormHelper.fillDeleteForm(id);
}

function fillGetProductForm(id) {
    FormHelper.fillGetProductForm(id);
}

// Initialize application when DOM is loaded
document.addEventListener('DOMContentLoaded', function() {
    AppInitializer.init();
});
