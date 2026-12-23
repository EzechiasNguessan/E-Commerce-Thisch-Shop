const form = document.querySelector("#product-form");
const table = document.querySelector("#admin-products");
const message = document.querySelector("#admin-message");

function showMessage(text) {
  message.textContent = text;
}

async function requestJson(url, options = {}) {
  options.headers = { ...options.headers, "X-Requested-With": "admin" };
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
  document.querySelector("#product-stock").value = Object.entries(product.stock).map(([size, left]) => `${size}:${left}`).join(", ");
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

  const stock = {};
  for (const part of document.querySelector("#product-stock").value.split(",").map((value) => value.trim()).filter(Boolean)) {
    const match = part.match(/^(.+?)\s*:\s*(\d+)$/);
    if (!match || !sizes.includes(match[1])) {
      showMessage(`Stock invalide : « ${part} ». Format attendu : S:5, M:3, avec des tailles listées.`);
      return;
    }
    stock[match[1]] = Number(match[2]);
  }

  const payload = {
    stock,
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
    showMessage("Article enregistré.");
    await loadProducts();
  } catch (error) {
    showMessage(error.message);
  }
});

document.querySelector("#product-file").addEventListener("change", async (event) => {
  const file = event.target.files[0];
  if (!file) return;
  const data = new FormData();
  data.append("file", file);
  try {
    const result = await requestJson("/api/admin/images", { method: "POST", body: data });
    document.querySelector("#product-image").value = result.url;
    showMessage("Photo envoyée. Enregistrez l'article.");
  } catch (error) {
    showMessage(error.message);
  }
});

const orderTable = document.querySelector("#admin-orders");
const statusLabels = { PENDING_CONFIRMATION: "À confirmer", CONFIRMED: "Confirmée", DELIVERED: "Livrée", CANCELLED: "Annulée" };
const nextStatuses = {
  PENDING_CONFIRMATION: [["CONFIRMED", "Confirmer"], ["CANCELLED", "Annuler"]],
  CONFIRMED: [["DELIVERED", "Livrée"], ["CANCELLED", "Annuler"]],
};

async function loadOrders() {
  try {
    const orders = await requestJson("/api/admin/orders");
    const pending = orders.filter((order) => order.status === "PENDING_CONFIRMATION").length;
    document.querySelector("#order-count").textContent = pending ? `(${pending} à confirmer)` : "";
    document.title = `${pending ? `(${pending}) ` : ""}Thisch-Shop — Administration`;
    orderTable.innerHTML = orders.length === 0 ? '<tr><td colspan="6">Aucune commande.</td></tr>' : orders.map((order) => {
      let phone = order.phone.replace(/\D/g, "");
      if (phone.length === 10) phone = `225${phone}`;
      return `<tr>
        <td>#${order.id}<br>${new Date(order.createdAt).toLocaleString("fr-CI")}</td>
        <td><strong>${escapeHtml(order.customerName)}</strong><br><a href="https://wa.me/${phone}" target="_blank" rel="noopener">${escapeHtml(order.phone)}</a><br>${escapeHtml(order.deliveryCity)} ${escapeHtml(order.deliveryAddress)}</td>
        <td>${order.items.map((item) => `${item.quantity} × ${escapeHtml(item.productName)} (${escapeHtml(item.size)})`).join("<br>")}</td>
        <td>${new Intl.NumberFormat("fr-CI").format(order.subtotalXof)} FCFA<br>${order.paymentMethod === "MOBILE_MONEY" ? "Mobile Money" : "À la livraison"}</td>
        <td>${statusLabels[order.status]}</td>
        <td>${(nextStatuses[order.status] || []).map(([status, label]) => `<button class="edit-button" type="button" data-order="${order.id}" data-status="${status}">${label}</button>`).join(" ")}</td>
      </tr>`;
    }).join("");
  } catch (error) {
    document.querySelector("#order-message").textContent = error.message;
  }
}

orderTable.addEventListener("click", async (event) => {
  const button = event.target.closest("[data-order]");
  if (!button) return;
  document.querySelector("#order-message").textContent = "";
  try {
    await requestJson(`/api/admin/orders/${button.dataset.order}/status`, {
      method: "PUT",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ status: button.dataset.status }),
    });
    await Promise.all([loadOrders(), loadProducts()]);
  } catch (error) {
    document.querySelector("#order-message").textContent = error.message;
  }
});

loadProducts();
loadOrders();
setInterval(loadOrders, 30000);
