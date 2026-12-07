// Display products on the website
function displayProducts(products) {

    const productList = document.getElementById("productList");
    productList.innerHTML = "";

    if (products.length === 0) {
        productList.innerHTML = "<p>No products found.</p>";
        return;
    }

    products.forEach(function(product) {

        const card = document.createElement("div");
        card.className = "product-card";

        card.innerHTML = `
            <img src="${product.imageUrl || 'https://placehold.co/300x200?text=No+Image'}"
                 alt="${product.name}"
                 class="product-image"
                 onerror="this.src='https://placehold.co/300x200?text=Image+Not+Found'">

            <h3>${product.name}</h3>
            <p>${product.description ?? ""}</p>
            <p>Category: ${product.category ?? "N/A"}</p>
            <p>Price: ₹${product.price}</p>
            <p>Stock: ${product.stock}</p>

            <button onclick="addToCart(${product.id})">Add to Cart</button>
        `;

        productList.appendChild(card);
    });
}


// Load all products
async function loadProducts() {

    try {
        const response = await fetch("/api/products");

        if (!response.ok) {
            throw new Error("Failed to load products");
        }

        const products = await response.json();
        displayProducts(products);

    } catch (error) {
        console.error(error);
        document.getElementById("productList").innerHTML =
            "<p>Products could not be loaded.</p>";
    }
}


// Search products
async function searchProducts() {

    const searchValue = document.getElementById("searchInput").value.trim();

    try {
        if (searchValue === "") {
            loadProducts();
            return;
        }

        const response = await fetch(
            "/api/products/search?name=" + encodeURIComponent(searchValue)
        );

        if (!response.ok) {
            throw new Error("Search failed");
        }

        const products = await response.json();
        displayProducts(products);

    } catch (error) {
        console.error(error);
        document.getElementById("productList").innerHTML =
            "<p>Search failed. Please try again.</p>";
    }
}


document.addEventListener("DOMContentLoaded", loadProducts);

async function addToCart(productId) {
    const customerId = prompt("Enter your Customer ID:");

    if (!customerId || isNaN(customerId)) {
        alert("Please enter a valid Customer ID.");
        return;
    }

    const quantity = prompt("Enter quantity:");

    if (!quantity || !Number.isInteger(Number(quantity)) || Number(quantity) < 1) {
        alert("Please enter a valid quantity.");
        return;
    }

    try {
        const response = await fetch("/api/cart", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                customerId: Number(customerId),
                productId: productId,
                quantity: Number(quantity)
            })
        });

        const result = await response.text();

        if (!response.ok) {
            alert("Failed to add product: " + result);
            return;
        }

        alert("Product added to cart successfully!");

    } catch (error) {
        console.error(error);
        alert("Something went wrong. Please try again.");
    }
}

async function loadCart() {
    const customerId = document.getElementById("cartCustomerId").value;
    const cartItems = document.getElementById("cartItems");

    if (!customerId || Number(customerId) < 1) {
        alert("Please enter a valid Customer ID.");
        return;
    }

    cartItems.innerHTML = "<p>Loading cart...</p>";

    try {
        const response = await fetch(`/api/cart/${customerId}`);

        if (!response.ok) {
            throw new Error("Failed to load cart");
        }

        const items = await response.json();

        cartItems.innerHTML = "";

        if (items.length === 0) {
			document.getElementById("cartItems").innerHTML = "Your Cart Is Empty.";
			document.getElementById("checkoutSection").style.display = "none";
            return;
        }
		document.getElementById("checkoutSection").style.display = "block";
       
		 items.forEach(function(item) {
            const cartCard = document.createElement("div");
            cartCard.className = "product-card";

            cartCard.innerHTML = `
                <h3>Cart Item ID: ${item.id}</h3>
                <p>Product ID: ${item.productId}</p>
                <p>Quantity: ${item.quantity}</p>
            `;

            cartItems.appendChild(cartCard);
        });

    } catch (error) {
        console.error(error);
        cartItems.innerHTML =
            "<p>Unable to load cart. Please try again.</p>";
    }
}


function loadOrders() {

    const customerId = document.getElementById("orderCustomerId").value;
    const orderList = document.getElementById("orderList");

    if (!customerId) {
        alert("Please enter Customer ID");
        return;
    }

    fetch("/api/products")
	
        .then(response => response.json())
        .then(products => {

			     const productMap = {};
            
				 products.forEach(product => {
					productMap[product.id] = product.name;
					
					});

					return fetch(`/api/orders/customer/${customerId}`)
					                .then(response => {
					                    if (!response.ok) {
					                        throw new Error("Failed to load orders");
					                    }
					                    return response.json();
					                })
					                .then(orders => {

					                    orderList.innerHTML = "";

					                    if (orders.length === 0) {
					                        orderList.innerHTML = "<p>No orders found.</p>";
					                        return;
					                    }

					                    orders.forEach(order => {

					                        let itemsHTML = "";

					                        order.items.forEach(item => {

					                            const productName =
					                                productMap[item.productId] || "Unknown Product";

					                            itemsHTML += `
					                                <p>
					                                    Product: ${productName} |
					                                    Quantity: ${item.quantity} |
					                                    Price: ₹${item.price}
					                                </p>
					                            `;
					                        });

					                        let cancelButton = "";

					                        if (order.status === "PLACED") {
					                            cancelButton = `
					                                <button onclick="cancelOrder(${order.id})">
					                                    Cancel Order
					                                </button>
					                            `;
					                        }
											
											let detailsButton = `
											
											 <button onclick ="viewOrderDetails(${order.id})">
											 
											   view details 
											   
											   </button>
											   
											   `;
											   
											   let trackingHTML = getOrderTracking(order.status);

					                        orderList.innerHTML += `
					                            <div class="order-card">
					                                <h3>Order ID: ${order.id}</h3>
					                                <p>Total Amount: ₹${order.totalAmount}</p>
												   <p>Payment Method: ${order.paymentMethod || "N/A"}</p>
					                                <p>Status:
					                                    <span class="order-status status-${order.status}">
					                                        ${order.status}
					                                    </span>
					                                </p>
													${trackingHTML}
					                                <p>Order Date: ${new Date(order.orderDate).toLocaleString("en-IN", {
					                                    day: "2-digit",
					                                    month: "short",
					                                    year: "numeric",
					                                    hour: "2-digit",
					                                    minute: "2-digit"
					                                })}</p>

					                                <h4>Order Items:</h4>
					                                ${itemsHTML || "<p>No item details available.</p>"}
                                                    
												    ${detailsButton}
					                                ${cancelButton}
					                            </div>
					                            <hr>
					                        `;
					                    });
					                });
					        })
					        .catch(error => {
					            orderList.innerHTML = "<p>" + error.message + "</p>";
					            console.error("Order History Error:", error);
					        });
					}
async function viewOrderDetails(orderId) {
					    try {
					        const response = await fetch(`/api/orders/${orderId}`);

					        if (!response.ok) {
					            throw new Error("Failed to load order details");
					        }

					        const order = await response.json();

					        const productsResponse = await fetch("/api/products");

					        if (!productsResponse.ok) {
					            throw new Error("Failed to load products");
					        }

					        const products = await productsResponse.json();

					        const productMap = {};

					        products.forEach(product => {
					            productMap[product.id] = product.name;
					        });

					        document.getElementById("orderDetailsContent").innerHTML = `
					            <p><strong>Order ID:</strong> ${order.id}</p>
					            <p><strong>Status:</strong> ${order.status}</p>
					            <h3>Order Items</h3>

					            ${order.items.map(item => `
					                <div class="order-detail-item">
					                    <p><strong>Product:</strong> ${productMap[item.productId] || "Unknown Product"}</p>
					                    <p><strong>Quantity:</strong> ${item.quantity}</p>
					                    <p><strong>Price:</strong> ₹${item.price}</p>
					                </div>
					            `).join("")}

					            <h3>Total: ₹${order.totalAmount}</h3>
					        `;

					        document.getElementById("orderModal").style.display = "block";

					    } catch (error) {
					        console.error("Order Details Error:", error);
					        alert("Unable to load order details: " + error.message);
					    }
					}
function cancelOrder(orderId) {

    const confirmCancel = confirm(
        "Are you sure you want to cancel this order?"
    );

    if (!confirmCancel) {
        return;
    }

    fetch(`/api/orders/${orderId}/cancel`, {
        method: "PUT"
    })
        .then(response => {
            if (!response.ok) {
                throw new Error("Unable to cancel order");
            }

            return response.json();
        })
        .then(order => {
            alert("Order cancelled successfully!");
            loadOrders();
        })
        .catch(error => {
            alert("Failed to cancel order.");
            console.error(error);
        });
}
function closeOrderModal() {
    document.getElementById("orderModal").style.display = "none";
}
async function placeOrder() {
    const customerId = document.getElementById("cartCustomerId").value;
    const paymentMethod = document.getElementById("paymentMethod").value;

    if (!customerId || Number(customerId) < 1) {
        alert("Please enter a valid Customer ID.");
        return;
    }

    if (!paymentMethod) {
        alert("Please select a payment method.");
        return;
    }

    if (paymentMethod === "UPI") {
        alert("UPI payment simulation successful!");
    }

    try {
        const response = await fetch("/api/orders", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                customerId: Number(customerId),
                paymentMethod: paymentMethod
            })
        });

        const result = await response.json();

        if (!response.ok) {
            alert(result.message || "Order placement failed.");
            return;
        }

        alert("Order placed successfully! Order ID: " + result.id);

        document.getElementById("checkoutSection").style.display = "none";

        loadCart();

    } catch (error) {
        console.error("Checkout Error:", error);
        alert("Unable to place order. Please try again.");
    }
}
function getOrderTracking(status) {

    const steps = ["PLACED", "SHIPPED", "DELIVERED"];

    const currentStep = steps.indexOf(status);

    return `
        <div class="order-tracking">
            ${steps.map((step, index) => `
                <div class="tracking-step ${index <= currentStep ? "completed" : ""}">
                    <div class="circle">
                        ${index <= currentStep ? "✓" : ""}
                    </div>
                    ${step}
                </div>
            `).join("")}
        </div>
    `;
}


