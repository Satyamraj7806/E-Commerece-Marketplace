/* ============================================
   PROFESSIONAL E-COMMERCE SCRIPT
   ============================================ */

const API_URL = 'http://localhost:8080/api';
let currentUser = null;
let currentSessionId = null;
let cart = [];

/* ============================================
   INITIALIZATION
   ============================================ */

document.addEventListener('DOMContentLoaded', () => {
    loadUserFromStorage();
    loadProducts();
});

/* ============================================
   AUTHENTICATION FUNCTIONS
   ============================================ */

function showLogin() {
    document.getElementById('loginModal').style.display = 'flex';
}

function closeLogin() {
    document.getElementById('loginModal').style.display = 'none';
}

function showRegister() {
    document.getElementById('registerModal').style.display = 'flex';
}

function closeRegister() {
    document.getElementById('registerModal').style.display = 'none';
}

function switchToRegister() {
    closeLogin();
    showRegister();
}

function switchToLogin() {
    closeRegister();
    showLogin();
}

function loadUserFromStorage() {
    const stored = localStorage.getItem('user');
    const session = localStorage.getItem('sessionId');
    const userId = localStorage.getItem('userId');
    
    if (stored && session && userId) {
        currentUser = JSON.parse(stored);
        currentSessionId = session;
        currentUser.user_id = parseInt(userId);
        updateAuthUI();
    }
}

function updateAuthUI() {
    const authButtons = document.getElementById('authButtons');
    const userInfo = document.getElementById('userInfo');
    
    if (!authButtons || !userInfo) return;
    
    if (currentUser) {
        authButtons.style.display = 'none';
        userInfo.style.display = 'flex';
        document.getElementById('userName').textContent = currentUser.full_name || currentUser.username;
        
        // Show/hide seller link
        const sellerLink = document.getElementById('sellerLink');
        if (sellerLink && currentUser.user_role === 'SELLER') {
            sellerLink.style.display = 'block';
        }
        
        // Show orders link
        const ordersLink = document.getElementById('ordersLink');
        if (ordersLink) {
            ordersLink.style.display = 'block';
        }
    } else {
        authButtons.style.display = 'flex';
        userInfo.style.display = 'none';
    }
}

async function handleLogin(event) {
    event.preventDefault();
    
    const username = document.getElementById('loginUsername')?.value;
    const password = document.getElementById('loginPassword')?.value;
    
    if (!username || !password) {
        showNotification('Please fill all fields', 'error');
        return;
    }
    
    try {
        const response = await fetch(`${API_URL}/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password })
        });
        
        const data = await response.json();
        
        if (data.success) {
            currentUser = data;
            currentSessionId = data.session_id;
            localStorage.setItem('user', JSON.stringify(data));
            localStorage.setItem('sessionId', data.session_id);
            localStorage.setItem('userId', data.user_id.toString());
            currentUser.user_id = data.user_id;
            updateAuthUI();
            closeLogin();
            showNotification('Login successful!', 'success');
        } else {
            showNotification(data.message || 'Login failed', 'error');
        }
    } catch (error) {
        showNotification('Error: ' + error.message, 'error');
    }
}

async function handleRegister(event) {
    event.preventDefault();
    
    const username = document.getElementById('regUsername')?.value;
    const email = document.getElementById('regEmail')?.value;
    const password = document.getElementById('regPassword')?.value;
    const fullName = document.getElementById('regFullName')?.value;
    const userRole = document.getElementById('regRole')?.value;
    const phone = document.getElementById('regPhone')?.value || '';
    const address = document.getElementById('regAddress')?.value || '';
    
    if (!username || !email || !password || !fullName || !userRole) {
        showNotification('Please fill all required fields', 'error');
        return;
    }
    
    try {
        const response = await fetch(`${API_URL}/register`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                username, email, password, full_name: fullName,
                user_role: userRole, phone, address
            })
        });
        
        const data = await response.json();
        
        if (data.success) {
            showNotification('Registration successful! Please login.', 'success');
            closeRegister();
            switchToLogin();
        } else {
            showNotification(data.message || 'Registration failed', 'error');
        }
    } catch (error) {
        showNotification('Error: ' + error.message, 'error');
    }
}

function logout() {
    currentUser = null;
    currentSessionId = null;
    cart = [];
    localStorage.removeItem('user');
    localStorage.removeItem('sessionId');
    localStorage.removeItem('userId');
    updateAuthUI();
    showNotification('Logged out successfully', 'success');
}

/* ============================================
   PRODUCT FUNCTIONS
   ============================================ */

async function loadProducts(searchTerm = '', category = '') {
    try {
        let url = `${API_URL}/products`;
        
        if (searchTerm || category) {
            url = `${API_URL}/products/search?q=${encodeURIComponent(searchTerm)}&category=${encodeURIComponent(category)}`;
        }
        
        const response = await fetch(url);
        const data = await response.json();
        
        if (data.success) {
            displayProducts(data.products || data.data || []);
        } else {
            showNotification('Error loading products', 'error');
        }
    } catch (error) {
        console.error('Error loading products:', error);
        showNotification('Error loading products', 'error');
    }
}

function displayProducts(products) {
    const grid = document.getElementById('productsGrid');
    if (!grid) return;
    
    if (!products || products.length === 0) {
        grid.innerHTML = '<div style="grid-column: 1/-1; text-align: center; padding: 40px;"><p>No products found.</p></div>';
        return;
    }
    
    grid.innerHTML = products.map(product => `
        <div class="product-card">
            <div class="product-image">📦 Product Image</div>
            <div class="product-content">
                <div class="product-name">${product.product_name || 'Unnamed'}</div>
                <div class="product-category">${product.category_name || 'Electronics'}</div>
                <div class="product-price">₹${parseFloat(product.price || 0).toFixed(2)}</div>
                <div class="product-stock">${product.stock_quantity || 0} in stock</div>
                <button class="btn-primary btn-block" onclick="addToCart(${product.product_id})">
                    Add to Cart
                </button>
            </div>
        </div>
    `).join('');
}

/* ============================================
   CART FUNCTIONS
   ============================================ */

async function addToCart(productId) {
    if (!currentUser) {
        showNotification('Please login first', 'warning');
        showLogin();
        return;
    }
    
    try {
        const response = await fetch(`${API_URL}/cart/add`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${currentSessionId}`
            },
            body: JSON.stringify({ product_id: productId, quantity: 1 })
        });
        
        const data = await response.json();
        
        if (data.success) {
            showNotification('Added to cart!', 'success');
            updateCartCount();
        } else {
            showNotification(data.message || 'Failed to add to cart', 'error');
        }
    } catch (error) {
        showNotification('Error: ' + error.message, 'error');
    }
}

async function loadCart() {
    if (!currentUser) {
        showNotification('Please login to view cart', 'warning');
        return;
    }
    
    try {
        const response = await fetch(`${API_URL}/cart`, {
            headers: { 'Authorization': `Bearer ${currentSessionId}` }
        });
        
        const data = await response.json();
        
        if (data.success) {
            displayCart(data.items || []);
        } else {
            showNotification(data.message || 'Error loading cart', 'error');
        }
    } catch (error) {
        showNotification('Error: ' + error.message, 'error');
    }
}

function displayCart(items) {
    const cartContainer = document.getElementById('cartItems');
    const cartTotal = document.getElementById('cartTotal');
    
    if (!cartContainer) return;
    
    if (!items || items.length === 0) {
        cartContainer.innerHTML = '<p style="grid-column: 1/-1; text-align: center; padding: 40px;">Your cart is empty.</p>';
        if (cartTotal) cartTotal.textContent = '₹0.00';
        return;
    }
    
    let total = 0;
    cartContainer.innerHTML = items.map(item => {
        const subtotal = item.price * item.quantity;
        total += subtotal;
        
        return `
            <div class="cart-item">
                <div>${item.product_name}</div>
                <div>₹${parseFloat(item.price).toFixed(2)}</div>
                <div>
                    <input type="number" min="1" value="${item.quantity}" 
                        onchange="updateCartItem(${item.product_id}, this.value)" style="width: 60px; padding: 5px;">
                </div>
                <div>₹${subtotal.toFixed(2)}</div>
                <button class="btn-danger btn-sm" onclick="removeFromCart(${item.product_id})">Remove</button>
            </div>
        `;
    }).join('');
    
    if (cartTotal) cartTotal.textContent = '₹' + total.toFixed(2);
}

async function removeFromCart(productId) {
    try {
        const response = await fetch(`${API_URL}/cart/remove`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${currentSessionId}`
            },
            body: JSON.stringify({ product_id: productId })
        });
        
        const data = await response.json();
        
        if (data.success) {
            showNotification('Removed from cart', 'success');
            loadCart();
        } else {
            showNotification(data.message || 'Error removing item', 'error');
        }
    } catch (error) {
        showNotification('Error: ' + error.message, 'error');
    }
}

async function updateCartItem(productId, quantity) {
    if (quantity < 1) {
        removeFromCart(productId);
        return;
    }
    
    try {
        const response = await fetch(`${API_URL}/cart/update`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${currentSessionId}`
            },
            body: JSON.stringify({ product_id: productId, quantity: parseInt(quantity) })
        });
        
        const data = await response.json();
        
        if (data.success) {
            loadCart();
        } else {
            showNotification(data.message || 'Error updating cart', 'error');
        }
    } catch (error) {
        showNotification('Error: ' + error.message, 'error');
    }
}

function updateCartCount() {
    // This would be updated when cart is loaded
    const cartCount = document.getElementById('cartCount');
    if (cartCount) cartCount.textContent = cart.length || '0';
}

async function checkout(shippingAddress) {
    if (!currentUser) {
        showNotification('Please login to checkout', 'warning');
        return;
    }
    
    if (!shippingAddress) {
        showNotification('Please enter shipping address', 'warning');
        return;
    }
    
    try {
        const response = await fetch(`${API_URL}/orders/place`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${currentSessionId}`
            },
            body: JSON.stringify({ shipping_address: shippingAddress })
        });
        
        const data = await response.json();
        
        if (data.success) {
            showNotification('Order placed successfully!', 'success');
            cart = [];
            updateCartCount();
        } else {
            showNotification(data.message || 'Error placing order', 'error');
        }
    } catch (error) {
        showNotification('Error: ' + error.message, 'error');
    }
}

/* ============================================
   ORDERS FUNCTIONS
   ============================================ */

async function loadOrders() {
    if (!currentUser) {
        showNotification('Please login to view orders', 'warning');
        return;
    }
    
    try {
        const response = await fetch(`${API_URL}/orders`, {
            headers: { 'Authorization': `Bearer ${currentSessionId}` }
        });
        
        const data = await response.json();
        
        if (data.success) {
            displayOrders(data.orders || data.data || []);
        } else {
            showNotification(data.message || 'Error loading orders', 'error');
        }
    } catch (error) {
        showNotification('Error: ' + error.message, 'error');
    }
}

function displayOrders(orders) {
    const container = document.getElementById('ordersContainer');
    if (!container) return;
    
    if (!orders || orders.length === 0) {
        container.innerHTML = '<div style="text-align: center; padding: 40px;"><p>No orders found.</p></div>';
        return;
    }
    
    container.innerHTML = orders.map(order => `
        <div class="card">
            <div class="card-header">
                <h3>Order #${order.order_id}</h3>
            </div>
            <div style="padding: 0 20px;">
                <p><strong>Date:</strong> ${order.order_date || 'N/A'}</p>
                <p><strong>Status:</strong> ${order.status || 'Pending'}</p>
                <p><strong>Total:</strong> ₹${parseFloat(order.total || 0).toFixed(2)}</p>
                <p><strong>Shipping Address:</strong> ${order.shipping_address || 'N/A'}</p>
            </div>
        </div>
    `).join('');
}

/* ============================================
   UTILITY FUNCTIONS
   ============================================ */

function showNotification(message, type = 'info') {
    // Create notification element
    const notification = document.createElement('div');
    notification.className = `alert alert-${type}`;
    notification.textContent = message;
    notification.style.cssText = `
        position: fixed;
        top: 20px;
        right: 20px;
        max-width: 400px;
        z-index: 2000;
        animation: slideIn 0.3s ease;
    `;
    
    document.body.appendChild(notification);
    
    // Auto remove after 4 seconds
    setTimeout(() => {
        notification.style.animation = 'slideOut 0.3s ease';
        setTimeout(() => notification.remove(), 300);
    }, 4000);
}

function searchProducts() {
    const searchInput = document.getElementById('searchInput');
    const categorySelect = document.getElementById('categorySelect');
    
    if (!searchInput || !categorySelect) return;
    
    const searchTerm = searchInput.value;
    const category = categorySelect.value;
    
    loadProducts(searchTerm, category);
}

/* ============================================
   PAGE LOAD FUNCTIONS
   ============================================ */

function goToProducts() {
    window.location.href = './products.html';
}

function goToCart() {
    window.location.href = './cart.html';
}

function goToOrders() {
    window.location.href = './orders.html';
}

function goToHome() {
    window.location.href = './index.html';
}
