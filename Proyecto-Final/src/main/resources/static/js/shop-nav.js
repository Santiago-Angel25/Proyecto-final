let wishlistInicioProductos = [];

document.addEventListener("DOMContentLoaded", () => {
    document.querySelectorAll(".js-open-cart").forEach((button) => button.addEventListener("click", abrirCarritoInicio));
    document.querySelectorAll(".js-open-wishlist").forEach((button) => button.addEventListener("click", abrirWishlistInicio));
    document.getElementById("cerrarShopDrawer")?.addEventListener("click", cerrarDrawerInicio);
    document.getElementById("shopOverlay")?.addEventListener("click", cerrarDrawerInicio);
});

document.addEventListener("click", async (event) => {
    const qtyButton = event.target.closest("[data-cart-qty]");
    const removeButton = event.target.closest("[data-remove-cart]");
    const wishlistCartButton = event.target.closest("[data-wishlist-cart]");
    const removeWishButton = event.target.closest("[data-remove-wishlist]");

    if (qtyButton) {
        await cambiarCantidadInicio(qtyButton.dataset.productId, Number(qtyButton.dataset.cartQty), qtyButton.dataset.cartTalla || "");
    }

    if (removeButton) {
        await quitarCarritoInicio(removeButton.dataset.removeCart);
    }

    if (wishlistCartButton) {
        await moverWishlistAlCarritoInicio(wishlistCartButton.dataset.wishlistCart);
    }

    if (removeWishButton) {
        await fetch(`/api/wishlist/productos/${removeWishButton.dataset.removeWishlist}`, {method: "DELETE", headers: crearHeadersInicio()});
        await abrirWishlistInicio();
    }
});

async function abrirCarritoInicio() {
    abrirDrawerInicio("Carrito");
    await renderCarritoInicio();
}

async function renderCarritoInicio() {
    const body = document.getElementById("shopDrawerBody");
    body.innerHTML = `<p class="text-muted">Cargando carrito...</p>`;
    const carrito = await getJsonInicio("/api/carrito");
    const items = carrito?.detalles || carrito?.items || [];
    if (!items.length) {
        body.innerHTML = `<div class="drawer-empty">El carrito esta vacio</div><a class="btn btn-dark w-100" href="/catalogo">Ver productos</a>`;
        return;
    }

    const subtotal = items.reduce((total, item) => total + precioItemInicio(item) * Number(item.cantidad || 0), 0);
    const envio = subtotal > 0 && subtotal < 100000 ? 18600 : 0;
    body.innerHTML = `
        ${items.map(renderItemInicio).join("")}
        <div class="drawer-summary">
            <div class="summary-line"><span>Productos (${items.length})</span><strong>${moneyInicio(subtotal)}</strong></div>
            <div class="summary-line"><span>Envio</span><strong>${envio === 0 ? "Gratis" : moneyInicio(envio)}</strong></div>
            <div class="summary-line total"><span>Total</span><strong>${moneyInicio(subtotal + envio)}</strong></div>
            <a class="btn btn-primary w-100 mt-2" href="/checkout">Pagar</a>
            <a class="btn btn-outline-dark w-100 mt-2" href="/catalogo">Agregar mas productos</a>
        </div>
    `;
}

function renderItemInicio(item) {
    const producto = item.producto || {};
    const cantidad = Number(item.cantidad || 0);
    return `
        <article class="cart-item">
            <img src="${escapeHtmlInicio(producto.imagenUrl || "https://via.placeholder.com/200x200?text=Producto")}" alt="${escapeHtmlInicio(producto.nombreProducto || "Producto")}">
            <div>
                <h3>${escapeHtmlInicio(producto.nombreProducto || "Producto")}</h3>
                ${item.talla ? `<small class="text-muted">Talla: ${escapeHtmlInicio(item.talla)}</small>` : ""}
                <p>${moneyInicio(precioItemInicio(item))}</p>
                <div class="qty-control">
                    <button type="button" data-product-id="${producto.id}" data-cart-talla="${escapeHtmlInicio(item.talla || "")}" data-cart-qty="${cantidad - 1}">-</button>
                    <span>${cantidad}</span>
                    <button type="button" data-product-id="${producto.id}" data-cart-talla="${escapeHtmlInicio(item.talla || "")}" data-cart-qty="${cantidad + 1}">+</button>
                </div>
            </div>
            <button class="remove-item" type="button" data-remove-cart="${producto.id}"><i class="bi bi-trash"></i></button>
        </article>
    `;
}

async function abrirWishlistInicio() {
    abrirDrawerInicio("Lista de deseos");
    const body = document.getElementById("shopDrawerBody");
    body.innerHTML = `<p class="text-muted">Cargando favoritos...</p>`;
    const wishlist = await getJsonInicio("/api/wishlist");
    const productos = wishlist?.productos || [];
    wishlistInicioProductos = productos;
    body.innerHTML = productos.length ? productos.map((producto) => `
        <article class="wishlist-item">
            <img src="${escapeHtmlInicio(producto.imagenUrl || "https://via.placeholder.com/200x200?text=Producto")}" alt="${escapeHtmlInicio(producto.nombreProducto || "Producto")}">
            <div>
                <h3>${escapeHtmlInicio(producto.nombreProducto || "Producto")}</h3>
                <p>${moneyInicio(producto.precio)}</p>
                <button class="btn btn-sm btn-dark mt-2" type="button" data-wishlist-cart="${producto.id}">Agregar al carrito</button>
            </div>
            <button class="remove-item" type="button" data-remove-wishlist="${producto.id}"><i class="bi bi-trash"></i></button>
        </article>
    `).join("") : `<div class="drawer-empty">Tu lista de deseos esta vacia</div><a class="btn btn-dark w-100" href="/catalogo">Ver productos</a>`;
}

async function cambiarCantidadInicio(productoId, cantidad, talla = "") {
    if (cantidad <= 0) {
        await quitarCarritoInicio(productoId);
        return;
    }
    await fetch(`/api/carrito/items/${productoId}`, {
        method: "PUT",
        headers: crearHeadersInicio({"Content-Type": "application/json"}),
        body: JSON.stringify({productoId: Number(productoId), cantidad, talla})
    });
    await renderCarritoInicio();
}

async function quitarCarritoInicio(productoId) {
    await fetch(`/api/carrito/items/${productoId}`, {method: "DELETE", headers: crearHeadersInicio()});
    await renderCarritoInicio();
}

async function moverWishlistAlCarritoInicio(productoId) {
    const response = await postJsonInicio("/api/carrito/items", {
        productoId: Number(productoId),
        cantidad: 1,
        talla: primeraTallaDisponibleInicio(productoId)
    });
    if (!response?.ok) {
        return;
    }

    await fetch(`/api/wishlist/productos/${productoId}`, {method: "DELETE", headers: crearHeadersInicio()});
    await abrirCarritoInicio();
}

function primeraTallaDisponibleInicio(productoId) {
    const producto = wishlistInicioProductos.find((item) => Number(item.id) === Number(productoId));
    const talla = producto?.tallasStock?.find((item) => Number(item.stock || 0) > 0);
    return talla?.talla || "";
}

function abrirDrawerInicio(titulo) {
    document.getElementById("shopDrawerTitle").textContent = titulo;
    document.getElementById("shopOverlay").hidden = false;
    document.getElementById("shopDrawer").classList.add("open");
}

function cerrarDrawerInicio() {
    document.getElementById("shopOverlay")?.setAttribute("hidden", "");
    document.getElementById("shopDrawer")?.classList.remove("open");
}

async function getJsonInicio(url) {
    const response = await fetch(url, {headers: crearHeadersInicio()});
    if (requiereLoginInicio(response)) {
        irALoginInicio();
        return null;
    }
    return response.ok ? response.json() : null;
}

async function postJsonInicio(url, body) {
    const response = await fetch(url, {
        method: "POST",
        headers: crearHeadersInicio({"Content-Type": "application/json"}),
        body: JSON.stringify(body)
    });

    if (requiereLoginInicio(response)) {
        irALoginInicio();
    }

    return response;
}

function crearHeadersInicio(base = {}) {
    return {...base};
}

function requiereLoginInicio(response) {
    return response.status === 401
        || response.status === 403
        || response.redirected
        || response.url.includes("/login")
        || response.url.includes("/sesion")
        || response.url.includes("/sin-permiso");
}

function irALoginInicio() {
    window.location.href = `/sesion?redirect=${encodeURIComponent(window.location.pathname + window.location.search)}`;
}

function precioItemInicio(item) {
    return Number(item.precioUnitario || item.producto?.precio || 0);
}

function moneyInicio(value) {
    return Number(value || 0).toLocaleString("es-CO", {style: "currency", currency: "COP", maximumFractionDigits: 0});
}

function escapeHtmlInicio(value) {
    return String(value || "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}
