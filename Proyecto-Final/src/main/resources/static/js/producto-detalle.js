let productoDetalle = null;

document.addEventListener("DOMContentLoaded", async () => {
    document.getElementById("detalleBuscar")?.addEventListener("submit", (event) => {
        event.preventDefault();
        const q = event.currentTarget.querySelector("input")?.value.trim();
        window.location.href = q ? `/catalogo?q=${encodeURIComponent(q)}` : "/catalogo";
    });

    await cargarDetalleProducto();
});

document.addEventListener("click", async (event) => {
    const addCart = event.target.closest("[data-add-cart]");
    const addWish = event.target.closest("[data-add-wishlist]:not(.js-open-wishlist)");
    const size = event.target.closest("[data-size]");

    if (addCart) {
        const talla = document.querySelector("[data-size].active")?.dataset.size || "";
        await postJson("/api/carrito/items", {productoId: Number(addCart.dataset.addCart), cantidad: 1, talla});
    }

    if (addWish) {
        await postJson(`/api/wishlist/productos/${addWish.dataset.addWishlist}`);
    }

    if (size) {
        document.querySelectorAll("[data-size]").forEach((button) => button.classList.toggle("active", button === size));
    }
});

async function cargarDetalleProducto() {
    const id = window.location.pathname.split("/").filter(Boolean).pop();
    const contenedor = document.getElementById("detalleProducto");
    const response = await fetch(`/api/productos/${id}`);

    if (!response.ok) {
        contenedor.innerHTML = `<div class="detail-loading">No encontramos este producto.</div>`;
        return;
    }

    productoDetalle = await response.json();
    const comentarios = await cargarComentarios(productoDetalle.id);
    contenedor.innerHTML = renderDetalle(productoDetalle, comentarios);
}

async function cargarComentarios(productoId) {
    const response = await fetch(`/api/comentarios/producto/${productoId}`);
    return response.ok ? response.json() : [];
}

function renderDetalle(producto, comentarios) {
    const imagen = escapeHtml(producto.imagenUrl || "https://via.placeholder.com/900x700?text=Producto");
    const imagenes = obtenerImagenesProducto(producto, imagen);
    const nombre = escapeHtml(producto.nombreProducto || "Producto");
    const categoria = escapeHtml(producto.categoria?.nombreCategoria || "Catalogo");
    const promedio = promedioComentarios(comentarios);
    const tallasGuardadas = Array.isArray(producto.tallasStock) ? producto.tallasStock.filter((item) => Number(item.stock || 0) > 0) : [];
    const stockDisponible = tallasGuardadas.length
        ? tallasGuardadas.reduce((total, item) => total + Number(item.stock || 0), 0)
        : Number(producto.stock || 0);
    const categoriaNormalizada = normalizar(categoria);
    const esSinTalla = ["BOLSOS", "BOTELLAS", "GUANTES", "BANDAS", "GORRA", "MOCHILAS", "LONCHERAS", "ACCESORIOS"].some((texto) => categoriaNormalizada.includes(texto));
    const esCalzado = ["CALZADO", "TENIS", "RUNNING", "BALONCESTO", "FUTBOL", "SANDALIAS", "CASUAL", "GUAYOS"].some((texto) => categoriaNormalizada.includes(texto));
    const usaTallas = tallasGuardadas.length || (!esSinTalla && (esCalzado || ["CAMISETAS", "SUDADERAS", "SHORTS", "PANTALONES", "LEGGINGS", "LICRAS", "VESTIDOS", "TOPS", "UNIFORMES"].some((texto) => categoriaNormalizada.includes(texto))));
    const tallas = tallasGuardadas.length
        ? tallasGuardadas.map((item) => item.talla)
        : esCalzado
            ? ["28", "30", "32", "34", "36", "38", "40", "42", "44"]
            : ["XS", "S", "M", "L", "XL"];

    return `
        <section class="product-gallery gallery-count-${Math.min(imagenes.length, 4)}">
            ${imagenes.slice(0, 4).map((src) => `
                <figure class="gallery-tile"><img src="${src}" alt="${nombre}"></figure>
            `).join("")}
        </section>
        <aside class="product-side">
            <div class="crumbs"><a href="/catalogo">Inicio</a><span>/</span><a href="/catalogo?categoria=${encodeURIComponent(categoria)}">${categoria}</a></div>
            <div class="rating-row">
                <span>${categoria.replaceAll(" ", " • ")}</span>
                <span>${promedio.toFixed(1)} <span class="stars">${estrellas(Math.round(promedio))}</span> (${comentarios.length})</span>
            </div>
            <div class="tag-row"><span>Nuevo</span><span>Envio gratis</span></div>
            <h1>${nombre}</h1>
            <strong class="detail-price">${money(producto.precio)}</strong>
            <p>Hasta 12 cuotas disponibles segun el metodo de pago.</p>
            <p class="stock-note ${stockDisponible <= 5 ? "last-units" : ""}">
                ${stockDisponible <= 5 ? `Ultimas ${stockDisponible} prendas disponibles` : `Stock disponible: ${stockDisponible}`}
            </p>
            ${usaTallas ? `
                <h2 class="h6 fw-bold mt-4">Tallas</h2>
                <div class="size-grid">
                    ${tallas.map((talla, index) => `<button type="button" data-size="${talla}" class="${index === 0 ? "active" : ""}">${talla}</button>`).join("")}
                </div>
            ` : `<p class="text-muted mt-4">Stock disponible: ${Number(producto.stock || 0)}</p>`}
            <div class="detail-actions">
                <button class="btn btn-dark" type="button" data-add-cart="${producto.id}">Anadir al carrito <i class="bi bi-bag-plus float-end"></i></button>
                <button class="btn btn-outline-dark" type="button" data-add-wishlist="${producto.id}" aria-label="Agregar a favoritos"><i class="bi bi-heart"></i></button>
            </div>
            <div class="detail-accordion">
                <details class="detail-section" open>
                    <summary>Valoraciones (${comentarios.length}) <span class="stars">${estrellas(Math.round(promedio))}</span></summary>
                    <div class="review-list">${renderComentarios(comentarios)}</div>
                </details>
                <details class="detail-section" open>
                    <summary>Descripcion</summary>
                    <p>${escapeHtml(producto.descripcion || "Sin descripcion.")}</p>
                </details>
                <details class="detail-section">
                    <summary>Detalles</summary>
                    <p>Stock disponible: ${Number(producto.stock || 0)}. <a href="/vendedor/${producto.vendedor?.id || ""}">Detalles del vendedor</a></p>
                </details>
                <details class="detail-section">
                    <summary>Tecnologia</summary>
                    <p>${escapeHtml(producto.tecnologia || "Producto publicado para uso deportivo, entrenamiento o estilo casual segun su categoria.")}</p>
                </details>
            </div>
        </aside>
    `;
}

function obtenerImagenesProducto(producto, imagenPrincipal) {
    const imagenes = [];
    if (producto.imagenesUrl) {
        String(producto.imagenesUrl)
            .split(",")
            .map((url) => url.trim())
            .filter(Boolean)
            .forEach((url) => imagenes.push(escapeHtml(url)));
    }
    if (!imagenes.length && producto.imagenUrl) {
        imagenes.push(imagenPrincipal);
    }
    return imagenes.length ? imagenes : [imagenPrincipal];
}

function renderComentarios(comentarios) {
    return comentarios.length ? comentarios.map((comentario) => `
        <article class="review-card">
            <div class="d-flex justify-content-between">
                <strong>${escapeHtml(`${comentario.usuario?.nombre || ""} ${comentario.usuario?.apellido || ""}`.trim() || "Comprador")}</strong>
                <span class="stars">${estrellas(comentario.calificacion)}</span>
            </div>
            <p class="mb-0">${escapeHtml(comentario.comentario || "")}</p>
        </article>
    `).join("") : `<p class="text-muted">Este producto todavia no tiene valoraciones.</p>`;
}

async function postJson(url, body) {
    const response = await fetch(url, {
        method: "POST",
        credentials: "same-origin",
        headers: body ? {"Content-Type": "application/json"} : {},
        body: body ? JSON.stringify(body) : undefined
    });

    if (response.status === 401 || response.status === 403 || response.redirected) {
        window.location.href = `/sesion?redirect=${encodeURIComponent(window.location.pathname)}`;
        return;
    }

    if (response.ok) {
        if (url.includes("/api/carrito")) {
            avisar("Producto agregado al carrito");
            document.querySelector(".js-open-cart")?.click();
        } else {
            avisar("Producto agregado a favoritos");
        }
        return true;
    }
    avisar("No se pudo completar la accion");
    return false;
}

function promedioComentarios(comentarios) {
    if (!comentarios.length) {
        return 0;
    }
    return comentarios.reduce((total, item) => total + Number(item.calificacion || 0), 0) / comentarios.length;
}

function estrellas(valor) {
    const rating = Math.max(0, Math.min(5, Number(valor || 0)));
    return "★".repeat(rating) + "☆".repeat(5 - rating);
}

function avisar(mensaje) {
    const alerta = document.createElement("div");
    alerta.className = "position-fixed bottom-0 end-0 m-4 bg-dark text-white px-3 py-2";
    alerta.style.zIndex = "80";
    alerta.textContent = mensaje;
    document.body.appendChild(alerta);
    setTimeout(() => alerta.remove(), 2200);
}

function money(value) {
    return Number(value || 0).toLocaleString("es-CO", {
        style: "currency",
        currency: "COP",
        maximumFractionDigits: 0
    });
}

function normalizar(value) {
    return String(value || "")
        .normalize("NFD")
        .replace(/[\u0300-\u036f]/g, "")
        .toUpperCase()
        .trim();
}

function escapeHtml(value) {
    return String(value || "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}
