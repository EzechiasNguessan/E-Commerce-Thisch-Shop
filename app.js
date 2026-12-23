let products = [];
let backendAvailable = false;

const currency = new Intl.NumberFormat("fr-CI", {
  style: "currency",
  currency: "XOF",
  maximumFractionDigits: 0,
});

const productGrid = document.querySelector("#product-grid");
const searchInput = document.querySelector("#product-search");
const noResults = document.querySelector("#no-results");
const cartDrawer = document.querySelector("#cart-drawer");
const cartItems = document.querySelector("#cart-items");
const cartEmpty = document.querySelector("#cart-empty");
const cartFooter = document.querySelector("#cart-footer");
const cartCount = document.querySelector("#cart-count");
const cartSubtotal = document.querySelector("#cart-subtotal");
const drawerScrim = document.querySelector("#drawer-scrim");
const productDialog = document.querySelector("#product-dialog");
const checkoutDialog = document.querySelector("#checkout-dialog");
const toast = document.querySelector("#toast");

let activeCategory = "Tout";
let selectedProductId = null;
let toastTimeout;
let cart = loadCart();

function loadCart() {
  try {
    const savedCart = JSON.parse(localStorage.getItem("thisch-shop-cart") || "{}");
    if (!savedCart || typeof savedCart !== "object" || Array.isArray(savedCart)) {
      return {};
    }

    return Object.fromEntries(
      Object.entries(savedCart).filter(([id, item]) => {
        return item
          && typeof item.productId === "string"
          && Number.isInteger(item.quantity)
          && item.quantity > 0
          && typeof item.size === "string";
      }),
    );
  } catch (error) {
    console.warn("Le panier enregistré n'a pas pu être chargé.", error);
    return {};
  }
}

function saveCart() {
  try {
    localStorage.setItem("thisch-shop-cart", JSON.stringify(cart));
  } catch (error) {
    console.warn("Le panier n'a pas pu être enregistré sur cet appareil.", error);
  }
}

function garmentSvg(kind, color) {
  const opening = `<svg viewBox="0 0 220 270" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true"><path d="M110 31c-17 0-30-10-30-22 0-4 3-7 7-7h46c4 0 7 3 7 7 0 12-13 22-30 22Z" stroke="#887d6d" stroke-width="2"/><path d="M110 31v18" stroke="#887d6d" stroke-width="2"/>`;
  const closing = `</svg>`;
  const shapes = {
    dress: `<path d="m91 47-27 14-23 42 21 12 16-23-8 145h80l-8-145 16 23 21-12-23-42-27-14c-5 8-11 12-19 12s-14-4-19-12Z" fill="${color}" stroke="#665b4d" stroke-opacity=".5" stroke-width="2"/><path d="m91 47 19 14 19-14" stroke="#665b4d" stroke-opacity=".42" stroke-width="2"/><path d="M110 61v176" stroke="#fff" stroke-opacity=".24" stroke-width="2"/>`,
    shirt: `<path d="m91 47-29 12-21 39 21 12 15-22 1 149h64l1-149 15 22 21-12-21-39-29-12-18 20-19-20Z" fill="${color}" stroke="#665b4d" stroke-opacity=".5" stroke-width="2"/><path d="m91 47 19 20 19-20m-19 20v128m-16-88 16 14 16-14" stroke="#665b4d" stroke-opacity=".43" stroke-width="2"/>`,
    blouse: `<path d="m91 47-30 14-22 39 20 13 17-22-4 143h76l-4-143 17 22 20-13-22-39-30-14-19 18-19-18Z" fill="${color}" stroke="#665b4d" stroke-opacity=".5" stroke-width="2"/><path d="m91 47 19 18 19-18m-19 18v48m-31-13 12 9m69-9-12 9" stroke="#665b4d" stroke-opacity=".42" stroke-width="2"/>`,
    trousers: `<path d="m70 54 40-8 40 8-6 79-6 101h-29l-9-91-9 91H62l-6-101-6-79 20 0Z" fill="${color}" stroke="#605b51" stroke-opacity=".5" stroke-width="2"/><path d="M70 54c5 12 17 17 40 17s35-5 40-17m-40 17v72" stroke="#fff" stroke-opacity=".25" stroke-width="2"/>`,
    set: `<path d="m75 52 24-9 11 15 11-15 24 9 18 35-18 11-12-20 1 82H71l1-82-12 20-18-11 18-35 15-9Z" fill="${color}" stroke="#60574a" stroke-opacity=".52" stroke-width="2"/><path d="m99 43 11 15 11-15m-11 15v55" stroke="#fff" stroke-opacity=".28" stroke-width="2"/><path d="m82 155 28-5 28 5-5 33-4 47h-21l-7-40-7 40H73l-4-47-5-33 18 5Z" fill="${color}" stroke="#60574a" stroke-opacity=".52" stroke-width="2"/>`,
  };
  return `${opening}${shapes[kind] || shapes.shirt}${closing}`;
}

function renderProducts() {
  const query = searchInput.value.trim().toLocaleLowerCase("fr");
  const visibleProducts = products.filter((product) => {
    const matchesCategory = activeCategory === "Tout" || product.category === activeCategory;
    const matchesSearch = `${product.name} ${product.category}`.toLocaleLowerCase("fr").includes(query);
    return matchesCategory && matchesSearch;
  });

  productGrid.innerHTML = visibleProducts.map((product) => `
    <article class="product-card">
      <button class="product-image-button" type="button" data-open-product="${escapeHtml(product.id)}" aria-label="Voir ${escapeHtml(product.name)}">
        <div class="product-art" style="--art-bg:${escapeHtml(product.artBg)}">
          ${product.imageUrl
            ? `<img class="product-photo" src="${escapeHtml(product.imageUrl)}" alt="${escapeHtml(product.name)}" loading="lazy">`
            : garmentSvg(product.kind, product.color)}
          <span class="product-tag">${product.availableForSale ? escapeHtml(product.tag) : "À compléter"}</span>
        </div>
        ${product.availableForSale ? '<span class="quick-add" aria-hidden="true">+</span>' : ""}
      </button>
      <div class="product-info">
        <div>
          <h3 class="product-title">${escapeHtml(product.name)}</h3>
          <p class="product-category">${escapeHtml(product.category)}</p>
        </div>
        <span class="product-price">${product.availableForSale ? currency.format(product.price) : "Prix à définir"}</span>
      </div>
    </article>
  `).join("");
  noResults.hidden = visibleProducts.length > 0;
}

function openProduct(productId) {
  const product = products.find((item) => item.id === productId);
  if (!product) {
    return;
  }

  selectedProductId = product.id;
  document.querySelector("#dialog-art").style.setProperty("--art-bg", product.artBg);
  document.querySelector("#dialog-art").innerHTML = product.imageUrl
    ? `<img class="product-photo" src="${escapeHtml(product.imageUrl)}" alt="${escapeHtml(product.name)}">`
    : garmentSvg(product.kind, product.color);
  document.querySelector("#dialog-category").textContent = product.availableForSale
    ? product.category
    : `${product.category} · brouillon`;
  document.querySelector("#dialog-product-name").textContent = product.name;
  document.querySelector("#dialog-price").textContent = product.availableForSale
    ? currency.format(product.price)
    : "Prix à définir";
  document.querySelector("#dialog-description").textContent = product.description;
  const sizeSelect = document.querySelector("#size-select");
  sizeSelect.innerHTML = product.sizes.length > 0
    ? product.sizes.map((size) => `<option value="${escapeHtml(size)}" ${maxQuantity(product, size) === 0 ? "disabled" : ""}>${escapeHtml(size)}${maxQuantity(product, size) === 0 ? " (épuisé)" : ""}</option>`).join("")
    : '<option value="">Tailles à définir</option>';
  sizeSelect.disabled = !product.availableForSale || product.sizes.length === 0;
  const addButton = document.querySelector("#dialog-add");
  const soldOut = product.sizes.every((size) => maxQuantity(product, size) === 0);
  if (!soldOut) {
    sizeSelect.value = product.sizes.find((size) => maxQuantity(product, size) > 0);
  }
  addButton.disabled = !product.availableForSale || soldOut;
  addButton.textContent = !product.availableForSale ? "Article non disponible" : soldOut ? "Épuisé" : "Ajouter au panier";
  productDialog.showModal();
}

function maxQuantity(product, size) {
  return Math.min(10, product?.stock?.[size] ?? 10);
}

function addToCart(productId, size) {
  const key = `${productId}:${size}`;
  const product = products.find((item) => item.id === productId);
  if ((cart[key]?.quantity ?? 0) >= maxQuantity(product, size)) {
    showToast("Quantité maximale atteinte pour cette taille.");
    return;
  }
  if (cart[key]) {
    cart[key].quantity += 1;
  } else {
    cart[key] = { productId, size, quantity: 1 };
  }
  saveCart();
  renderCart();
  showToast("Article ajouté à votre panier.");
}

function updateQuantity(key, amount) {
  if (!cart[key]) {
    return;
  }
  const product = products.find((item) => item.id === cart[key].productId);
  cart[key].quantity = Math.min(cart[key].quantity + amount, maxQuantity(product, cart[key].size));
  if (cart[key].quantity <= 0) {
    delete cart[key];
  }
  saveCart();
  renderCart();
}

function renderCart() {
  const entries = Object.entries(cart);
  const totalItems = entries.reduce((sum, [, item]) => sum + item.quantity, 0);
  const subtotal = entries.reduce((sum, [, item]) => {
    const product = products.find((candidate) => candidate.id === item.productId);
    return sum + (product ? product.price * item.quantity : 0);
  }, 0);

  cartCount.textContent = totalItems;
  cartItems.innerHTML = entries.map(([key, item]) => {
    const product = products.find((candidate) => candidate.id === item.productId);
    if (!product) {
      return "";
    }
    return `
      <article class="cart-line">
        <div class="cart-line-art" style="--art-bg:${escapeHtml(product.artBg)}">
          ${product.imageUrl
            ? `<img class="product-photo" src="${escapeHtml(product.imageUrl)}" alt="">`
            : garmentSvg(product.kind, product.color)}
        </div>
        <div>
          <h3>${escapeHtml(product.name)}</h3>
          <p class="cart-line-meta">Taille : ${escapeHtml(item.size)}</p>
          <div class="quantity-controls" aria-label="Quantité de ${escapeHtml(product.name)}">
            <button type="button" data-cart-action="decrease" data-cart-key="${escapeHtml(key)}" aria-label="Retirer un article">−</button>
            <span>${item.quantity}</span>
            <button type="button" data-cart-action="increase" data-cart-key="${escapeHtml(key)}" aria-label="Ajouter un article" ${item.quantity >= maxQuantity(product, item.size) ? "disabled" : ""}>+</button>
          </div>
          <button class="remove-item" type="button" data-cart-action="remove" data-cart-key="${escapeHtml(key)}">Supprimer</button>
        </div>
        <span class="cart-line-price">${currency.format(product.price * item.quantity)}</span>
      </article>
    `;
  }).join("");

  const isEmpty = entries.length === 0;
  cartEmpty.hidden = !isEmpty;
  cartFooter.hidden = isEmpty;
  cartSubtotal.textContent = currency.format(subtotal);
}

// Les filtres et le bandeau suivent le catalogue réel.
function renderCatalogInfo() {
  const categories = ["Tout", ...new Set(products.map((product) => product.category))];
  document.querySelector(".filter-list").innerHTML = categories.map((category) =>
    `<button class="filter-chip${category === activeCategory ? " is-active" : ""}" type="button" data-category="${escapeHtml(category)}">${escapeHtml(category)}</button>`).join("");
  const drafts = products.filter((product) => !product.availableForSale).length;
  const notice = document.querySelector(".preview-notice");
  notice.hidden = drafts === 0;
  notice.textContent = `${drafts} modèle(s) en préparation, bientôt disponible(s).`;
}

async function loadProducts() {
  try {
    const response = await fetch("/api/products");
    if (!response.ok) {
      throw new Error(`Le serveur a répondu avec le statut ${response.status}.`);
    }
    products = await response.json();
    // Le panier n'est nettoyé qu'une fois le vrai catalogue reçu.
    cart = Object.fromEntries(Object.entries(cart).flatMap(([key, item]) => {
      const product = products.find((candidate) => candidate.id === item.productId);
      if (!product?.availableForSale || product.price <= 0 || !product.sizes.includes(item.size)) {
        return [];
      }
      const quantity = Math.min(item.quantity, maxQuantity(product, item.size));
      return quantity > 0 ? [[key, { ...item, quantity }]] : [];
    }));
    saveCart();
    backendAvailable = true;
    const checkoutButton = document.querySelector("#checkout-button");
    checkoutButton.disabled = false;
    checkoutButton.textContent = "Finaliser ma commande";
    noResults.textContent = "Aucun article ne correspond à votre recherche.";
    renderCatalogInfo();
    renderProducts();
    renderCart();
  } catch (error) {
    console.warn("Catalogue indisponible.", error);
    noResults.textContent = "La boutique est momentanément indisponible. Contactez-nous sur WhatsApp.";
    noResults.hidden = false;
  }
}

function setCartOpen(isOpen) {
  cartDrawer.classList.toggle("is-open", isOpen);
  cartDrawer.setAttribute("aria-hidden", String(!isOpen));
  drawerScrim.hidden = !isOpen;
  document.body.classList.toggle("drawer-open", isOpen);
  if (isOpen) {
    document.querySelector("#close-cart").focus();
  } else {
    document.querySelector("#open-cart").focus();
  }
}

function showToast(message) {
  toast.textContent = message;
  toast.classList.add("is-visible");
  window.clearTimeout(toastTimeout);
  toastTimeout = window.setTimeout(() => toast.classList.remove("is-visible"), 2400);
}

function escapeHtml(value) {
  return String(value).replace(/[&<>"']/g, (character) => ({
    "&": "&amp;",
    "<": "&lt;",
    ">": "&gt;",
    '"': "&quot;",
    "'": "&#39;",
  })[character]);
}

document.querySelector(".filter-list").addEventListener("click", (event) => {
  const button = event.target.closest("[data-category]");
  if (!button) {
    return;
  }
  activeCategory = button.dataset.category;
  document.querySelectorAll(".filter-chip").forEach((chip) => {
    chip.classList.toggle("is-active", chip === button);
  });
  renderProducts();
});

searchInput.addEventListener("input", renderProducts);

productGrid.addEventListener("click", (event) => {
  const button = event.target.closest("[data-open-product]");
  if (button) {
    openProduct(button.dataset.openProduct);
  }
});

document.querySelector("#dialog-add").addEventListener("click", () => {
  if (selectedProductId) {
    addToCart(selectedProductId, document.querySelector("#size-select").value);
    productDialog.close();
    setCartOpen(true);
  }
});

document.querySelector("#checkout-button").addEventListener("click", () => {
  if (backendAvailable && Object.keys(cart).length > 0) {
    checkoutDialog.showModal();
  }
});

document.querySelector("#close-checkout").addEventListener("click", () => checkoutDialog.close());

document.querySelector("#checkout-form").addEventListener("submit", async (event) => {
  event.preventDefault();
  if (!backendAvailable) {
    showToast("Le serveur de la boutique n'est pas connecté.");
    return;
  }

  const form = event.currentTarget;
  const formData = new FormData(form);
  const submitButton = document.querySelector("#checkout-submit");
  const orderRequest = {
    customerName: formData.get("customerName"),
    phone: formData.get("phone"),
    deliveryCity: formData.get("deliveryCity"),
    deliveryAddress: formData.get("deliveryAddress"),
    paymentMethod: formData.get("paymentMethod"),
    items: Object.values(cart).map((item) => ({
      productId: item.productId,
      size: item.size,
      quantity: item.quantity,
    })),
  };

  submitButton.disabled = true;
  try {
    const response = await fetch("/api/orders", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(orderRequest),
    });
    const result = await response.json();
    if (!response.ok) {
      throw new Error(result.message || "La commande n'a pas pu être enregistrée.");
    }

    cart = {};
    saveCart();
    loadProducts();
    renderCart();
    form.reset();
    checkoutDialog.close();
    setCartOpen(false);
    showToast(`Demande #${result.id} enregistrée. Frais de livraison et paiement à confirmer avec la boutique.`);
  } catch (error) {
    showToast(error.message);
  } finally {
    submitButton.disabled = false;
  }
});

document.querySelector("#close-dialog").addEventListener("click", () => productDialog.close());
document.querySelector("#open-cart").addEventListener("click", () => setCartOpen(true));
document.querySelector("#close-cart").addEventListener("click", () => setCartOpen(false));
drawerScrim.addEventListener("click", () => setCartOpen(false));

document.querySelector("#continue-shopping").addEventListener("click", () => {
  setCartOpen(false);
  document.querySelector("#collection").scrollIntoView({ behavior: "smooth" });
});

cartItems.addEventListener("click", (event) => {
  const button = event.target.closest("[data-cart-action]");
  if (!button) {
    return;
  }
  const { cartAction, cartKey } = button.dataset;
  if (cartAction === "remove") {
    delete cart[cartKey];
    saveCart();
    renderCart();
  } else {
    updateQuantity(cartKey, cartAction === "increase" ? 1 : -1);
  }
});

document.querySelector("#current-year").textContent = new Date().getFullYear();
loadProducts();
