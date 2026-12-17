const form = document.querySelector("#product-form");
const table = document.querySelector("#admin-products");
const message = document.querySelector("#admin-message");

function showMessage(text) {
  message.textContent = text;
}

async function requestJson(url, options = {}) {
  const response = await fetch(url, options);
  const body = await response.json().catch(() => ({}));
  if (!response.ok) {
    throw new Error(body.message || body.detail || "Impossible d'enregistrer l'article.");
  }
  return body;
}

async function loadProducts() {
  try {
    const products = await requestJson("/api/admin/products");
    table.innerHTML = products.map((product) => `
      <tr>
        <td>
          ${product.imageUrl ? `<img class="product-thumb" src="${escapeHtml(product.imageUrl)}" alt="">` : ""}
          <strong>${escapeHtml(product.name)}</strong>
        </td>
        <td>${product.availableForSale ? new Intl.NumberFormat("fr-CI").format(product.price) + " FCFA" : "—"}</td>
        <td>${product.sizes.length ? escapeHtml(product.sizes.join(", ")) : "—"}</td>
        <td class="${product.availableForSale ? "status-published" : "status-draft"}">${product.availableForSale ? "Publié" : "Brouillon"}</td>
        <td><button class="edit-button" type="button" data-edit="${escapeHtml(product.id)}">Modifier</button></td>
      </tr>
    `).join("");
    table.dataset.products = JSON.stringify(products);
  } catch (error) {
    showMessage(error.message);
  }
}

function escapeHtml(value) {
  return String(value).replace(/[&<>"']/g, (character) => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;",
  })[character]);
}

function resetForm() {
  form.reset();
  document.querySelector("#product-id").value = "";
  document.querySelector("#product-price").value = "0";
  document.querySelector("#product-tag").value = "Nouveau";
  document.querySelector("#form-title").textContent = "Ajouter un article";
  document.querySelector("#save-product").textContent = "Enregistrer";
  showMessage("");
}

table.addEventListener("click", (event) => {
  const button = event.target.closest("[data-edit]");
  if (!button) return;
  const products = JSON.parse(table.dataset.products || "[]");
  const product = products.find((item) => item.id === button.dataset.edit);
  if (!product) return;
  document.querySelector("#product-id").value = product.id;
  document.querySelector("#product-name").value = product.name;
  document.querySelector("#product-category").value = product.category;
  document.querySelector("#product-price").value = product.price || 0;
  document.querySelector("#product-sizes").value = product.sizes.join(", ");
  document.querySelector("#product-tag").value = product.tag;
  document.querySelector("#product-image").value = product.imageUrl || "";
  document.querySelector("#product-description").value = product.description || "";
  document.querySelector("#product-published").checked = product.availableForSale;
  document.querySelector("#form-title").textContent = "Modifier l'article";
  document.querySelector("#save-product").textContent = "Mettre à jour";
  showMessage("");
});

document.querySelector("#reset-form").addEventListener("click", resetForm);

form.addEventListener("submit", async (event) => {
  event.preventDefault();
  const id = document.querySelector("#product-id").value;
  const published = document.querySelector("#product-published").checked;
  const price = Number(document.querySelector("#product-price").value);
  const sizes = document.querySelector("#product-sizes").value
    .split(",")
    .map((size) => size.trim())
    .filter(Boolean);

  if (published && (price <= 0 || sizes.length === 0)) {
    showMessage("Pour publier : ajoutez un prix supérieur à zéro et au moins une taille.");
    return;
  }

  const payload = {
    name: document.querySelector("#product-name").value,
    category: document.querySelector("#product-category").value,
    price,
    tag: document.querySelector("#product-tag").value,
    sizes,
    description: document.querySelector("#product-description").value,
    imageUrl: document.querySelector("#product-image").value,
    availableForSale: published,
  };

  try {
    if (id) {
      await requestJson(`/api/admin/products/${encodeURIComponent(id)}`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload),
      });
      showMessage("Article mis à jour.");
    } else {
      await requestJson("/api/admin/products", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload),
      });
      showMessage("Article créé.");
    }
    resetForm();
    await loadProducts();
  } catch (error) {
    showMessage(error.message);
  }
});

loadProducts();
