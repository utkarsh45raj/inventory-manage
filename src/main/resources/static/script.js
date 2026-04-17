const API = "http://localhost:8080/api/products";

// 🔹 Load Products
async function loadProducts() {
  try {
    const res = await fetch(API);

    if (!res.ok) {
      throw new Error("Failed to fetch products");
    }

    let data;
    try {
      data = await res.json();
    } catch (e) {
      console.error("Invalid JSON from backend");
      alert("Backend returned invalid data");
      return;
    }

    console.log("Products:", data); // 🔥 debug

    const table = document.getElementById("productTable");
    table.innerHTML = "";

    // 🔥 SAFETY: ensure it's an array
    if (!Array.isArray(data)) {
      console.error("Expected array but got:", data);
      alert("Invalid product data format");
      return;
    }

    data.forEach(p => {
      table.innerHTML += `
        <tr>
          <td>${p.name ?? ""}</td>
          <td>${p.sku ?? ""}</td>
          <td>${p.price ?? ""}</td>
          <td>${p.quantity ?? ""}</td>
          <td>
            <button onclick="deleteProduct(${p.id})">Delete</button>
          </td>
        </tr>
      `;
    });

  } catch (err) {
    console.error("Load Products Error:", err);
    alert("Error loading products");
  }
}


// 🔹 Add Product
async function addProduct() {
  const product = {
    name: document.getElementById("name").value,
    sku: document.getElementById("sku").value,
    price: parseFloat(document.getElementById("price").value),     // ✅ FIX
    quantity: parseInt(document.getElementById("quantity").value)   // ✅ FIX
  };

  try {
    const res = await fetch(API, {
      method: "POST",
      headers: {
        "Content-Type": "application/json"
      },
      body: JSON.stringify(product)
    });

    if (!res.ok) {
      const text = await res.text();
      alert("Error: " + text);
      return;
    }

    alert("Product Added Successfully!");

    // Clear input fields
    document.getElementById("name").value = "";
    document.getElementById("sku").value = "";
    document.getElementById("price").value = "";
    document.getElementById("quantity").value = "";

    loadProducts();

  } catch (err) {
    console.error("Add Product Error:", err);
    alert("Something went wrong!");
  }
}


// 🔹 Delete Product
async function deleteProduct(id) {
  try {
    const res = await fetch(`http://localhost:8080/api/products/${id}`, {
      method: "DELETE"
    });

    if (!res.ok) {
      alert("Failed to delete product");
      return;
    }

    alert("Product Deleted!");
    loadProducts();

  } catch (err) {
    console.error("Delete Error:", err);
    alert("Delete failed");
  }
}

// 🔹 Initial Load
loadProducts();