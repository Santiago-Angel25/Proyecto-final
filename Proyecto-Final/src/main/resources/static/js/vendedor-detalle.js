document.addEventListener("DOMContentLoaded", cargarVendedor);

async function cargarVendedor() {
    const id = window.location.pathname.split("/").filter(Boolean).pop();
    const contenedor = document.getElementById("vendedorPerfil");
    const response = await fetch(`/api/vendedores/${id}/perfil`);
    if (!response.ok) {
        contenedor.innerHTML = `<p class="text-muted">No encontramos este vendedor.</p>`;
        return;
    }

    const data = await response.json();
    const vendedor = data.vendedor || {};
    const nombre = `${vendedor.nombre || ""} ${vendedor.apellido || ""}`.trim() || vendedor.correo || "Vendedor";
    contenedor.innerHTML = `
        <section class="store-hero">
            <div class="store-avatar">${vendedor.fotoTiendaUrl ? `<img src="${escapeHtml(vendedor.fotoTiendaUrl)}" alt="${escapeHtml(nombre)}">` : `<i class="bi bi-shop"></i>`}</div>
            <div>
                <span class="text-muted">Detalles del vendedor</span>
                <h1>${escapeHtml(nombre)}</h1>
                <p class="mb-0">Tienda deportiva con productos publicados en el catalogo.</p>
            </div>
        </section>
        <section class="store-stats">
            <article><span>Productos publicados</span><strong>${Number(data.productosPublicados || 0)}</strong></article>
            <article><span>Productos vendidos</span><strong>${Number(data.productosVendidos || 0)}</strong></article>
            <article><span>Calificacion</span><strong>${Number(data.promedio || 0).toFixed(1)} ${estrellas(Math.round(data.promedio || 0))}</strong></article>
        </section>
        <section class="store-section">
            <h2>Productos de la tienda</h2>
            <div class="store-products">
                ${(data.productos || []).map((producto) => `
                    <a class="store-product" href="/producto/${producto.id}">
                        <img src="${escapeHtml(producto.imagenUrl || "https://via.placeholder.com/300?text=Producto")}" alt="${escapeHtml(producto.nombreProducto || "Producto")}">
                        <div>
                            <strong>${escapeHtml(producto.nombreProducto || "Producto")}</strong>
                            <p class="mb-0">${money(producto.precio)}</p>
                        </div>
                    </a>
                `).join("") || `<p class="text-muted">Este vendedor no tiene productos activos.</p>`}
            </div>
        </section>
        <section class="store-section">
            <h2>Resenas de compradores</h2>
            ${(data.resenas || []).map((resena) => `
                <article class="review-card">
                    <strong>${estrellas(resena.calificacion)} ${escapeHtml(resena.producto?.nombreProducto || "")}</strong>
                    <p class="mb-0">${escapeHtml(resena.comentario || "")}</p>
                </article>
            `).join("") || `<p class="text-muted">Todavia no tiene resenas.</p>`}
        </section>
    `;
}

function estrellas(valor) {
    const rating = Math.max(0, Math.min(5, Number(valor || 0)));
    return "★".repeat(rating) + "☆".repeat(5 - rating);
}

function money(value) {
    return Number(value || 0).toLocaleString("es-CO", {style: "currency", currency: "COP", maximumFractionDigits: 0});
}

function escapeHtml(value) {
    return String(value || "").replaceAll("&", "&amp;").replaceAll("<", "&lt;").replaceAll(">", "&gt;").replaceAll('"', "&quot;").replaceAll("'", "&#039;");
}
