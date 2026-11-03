
const API_URL = "/api/products";

const showFormBtn = document.getElementById("showFormBtn");
const saveProductBtn = document.getElementById("saveProductBtn");
const cancelBtn = document.getElementById("cancelBtn");

const productForm = document.getElementById("productForm");
const productTable = document.getElementById("productTable");
const searchProduct = document.getElementById("searchProduct");
const message = document.getElementById("message");

let products = [];

// Show form
showFormBtn.addEventListener("click", function () {
    productForm.classList.toggle("hidden");
    message.textContent = "";
});

// Hide form
cancelBtn.addEventListener("click", function () {
    productForm.classList.add("hidden");
    clearForm();
});

// Save product to MariaDB through Java API
saveProductBtn.addEventListener("click", async function () {

    const name = document.getElementById("productName").value.trim();
    const category = document.getElementById("category").value.trim();

    const purchasePrice = Number(
        document.getElementById("purchasePrice").value
    );

    const sellingPrice = Number(
        document.getElementById("sellingPrice").value
    );

    const quantity = Number(
        document.getElementById("quantity").value
    );

    const minimumStock = Number(
        document.getElementById("minimumStock").value
    );

    // Validate empty fields
    if (
        name === "" ||
        category === "" ||
        document.getElementById("purchasePrice").value === "" ||
        document.getElementById("sellingPrice").value === "" ||
        document.getElementById("quantity").value === "" ||
        document.getElementById("minimumStock").value === ""
    ) {
        showMessage("Please fill in all fields.", "red");
        return;
    }

    // Validate numbers
    if (
        !Number.isFinite(purchasePrice) ||
        !Number.isFinite(sellingPrice) ||
        !Number.isInteger(quantity) ||
        !Number.isInteger(minimumStock) ||
        purchasePrice < 0 ||
        sellingPrice < 0 ||
        quantity < 0 ||
        minimumStock < 0
    ) {
        showMessage("Please enter valid values.", "red");
        return;
    }

    // Product data
    const product = {
        productName: name,
        category: category,
        purchasePrice: purchasePrice,
        sellingPrice: sellingPrice,
        quantity: quantity,
        minimumStockLevel: minimumStock
    };

    try {

        saveProductBtn.disabled = true;
        saveProductBtn.textContent = "Saving...";

        // Send product to Java backend
        const response = await fetch(API_URL, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(product)
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.error || "Unable to save product.");
        }

        showMessage("Product saved successfully in database!", "green");

        clearForm();

        // Retrieve latest products from database
        await loadProducts();

    } catch (error) {

        console.error("Save error:", error);

        showMessage(error.message, "red");

    } finally {

        saveProductBtn.disabled = false;
        saveProductBtn.textContent = "Save Product";
    }
});

// Load products from MariaDB
async function loadProducts() {

    try {

        const response = await fetch(API_URL);

        if (!response.ok) {
            throw new Error("Unable to load products from database.");
        }

        products = await response.json();

        displayProducts(products);
        updateDashboard();

    } catch (error) {

        console.error("Loading error:", error);

        productTable.innerHTML = `
            <tr>
                <td colspan="7" class="empty-message">
                    Unable to load products. Check Java server.
                </td>
            </tr>
        `;
    }
}

// Display products
function displayProducts(productList) {

    productTable.innerHTML = "";

    if (productList.length === 0) {

        productTable.innerHTML = `
            <tr>
                <td colspan="7" class="empty-message">
                    No products found.
                </td>
            </tr>
        `;

        return;
    }

    productList.forEach(function (product) {

        const row = document.createElement("tr");

        const values = [
            product.productId,
            product.productName,
            product.category,
            "₹" + Number(product.purchasePrice).toFixed(2),
            "₹" + Number(product.sellingPrice).toFixed(2),
            product.quantity
        ];

        values.forEach(function (value) {

            const cell = document.createElement("td");
            cell.textContent = value;
            row.appendChild(cell);
        });

        const statusCell = document.createElement("td");

        const status = document.createElement("span");

        if (product.quantity <= product.minimumStockLevel) {
            status.className = "stock-status low-stock";
            status.textContent = "Low Stock";
        } else {
            status.className = "stock-status in-stock";
            status.textContent = "In Stock";
        }

        statusCell.appendChild(status);
        row.appendChild(statusCell);

        productTable.appendChild(row);
    });
}

// Update dashboard
function updateDashboard() {

    const totalProducts = products.length;

    const totalStock = products.reduce(function (total, product) {
        return total + Number(product.quantity);
    }, 0);

    const lowStock = products.filter(function (product) {
        return Number(product.quantity) <=
            Number(product.minimumStockLevel);
    }).length;

    document.getElementById("totalProducts").textContent =
        totalProducts;

    document.getElementById("totalStock").textContent =
        totalStock;

    document.getElementById("lowStock").textContent =
        lowStock;
}

// Search products
searchProduct.addEventListener("input", function () {

    const searchValue = searchProduct.value.toLowerCase();

    const filteredProducts = products.filter(function (product) {

        return (
            product.productName.toLowerCase().includes(searchValue) ||
            product.category.toLowerCase().includes(searchValue)
        );
    });

    displayProducts(filteredProducts);
});

// Clear form
function clearForm() {

    document.getElementById("productName").value = "";
    document.getElementById("category").value = "";
    document.getElementById("purchasePrice").value = "";
    document.getElementById("sellingPrice").value = "";
    document.getElementById("quantity").value = "";
    document.getElementById("minimumStock").value = "";
}

// Display message
function showMessage(text, color) {

    message.textContent = text;
    message.style.color = color;
}

// Load database products when website opens
loadProducts();
