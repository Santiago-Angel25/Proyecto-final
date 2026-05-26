let productos = [];
const params = new URLSearchParams(window.location.search);

const filtros = {
    categorias: ["CALZADO", "MUJER", "HOMBRE", "NINOS", "DEPORTE", "OUTLET"],
    generos: ["HOMBRE", "MUJER", "NINOS"],
    tipos: [
        "CAMISETAS", "LEGGINGS", "SUDADERAS", "SHORTS", "FALDAS", "VESTIDOS", "TOPS",
        "CAMISETAS_EQUIPOS", "PANTALONES", "ESQUELETOS", "LICRAS", "CALZADO",
        "BOLSOS", "BOTELLAS", "GUANTES", "MEDIAS", "BANDAS_MUNEQUERAS", "GORRA",
        "CONJUNTOS_DEPORTIVOS", "UNIFORMES", "TENIS", "ESCOLARES", "DEPORTIVOS",
        "MOCHILAS", "GORRAS", "LONCHERAS", "GUAYOS", "ROPA_DEPORTIVA"
    ],
    actividades: ["RUNNING", "BALONCESTO", "GYM", "FUTBOL", "CASUAL", "SANDALIAS"],
    tallas: ["XS", "S", "M", "L", "XL", "0", "2", "4", "6", "8", "10", "28", "30", "32", "34", "36", "38", "40", "42", "44"]
};

document.addEventListener("DOMContentLoaded", async () => {
    document.getElementById("abrirFiltros")?.addEventListener("click", () => panelFiltros(true));
    document.getElementById("abrirFiltrosMobile")?.addEventListener("click", () => panelFiltros(true));
    document.getElementById("abrirMenuMobile")?.addEventListener("click", () => panelFiltros(true));
    document.getElementById("cerrarFiltros")?.addEventListener("click", () => panelFiltros(false));
    document.getElementById("mostrarArticulos")?.addEventListener("click", () => panelFiltros(false));
    document.getElementById("borrarFiltros")?.addEventListener("click", borrarFiltros);
    document.getElementById("formBuscar")?.addEventListener("submit", buscarDesdeNavbar);
    document.getElementById("filtroPrecioMax")?.addEventListener("input", moverFiltroPrecio);
    document.getElementById("filtroPrecioMax")?.addEventListener("change", aplicarFiltroPrecio);
    document.querySelectorAll(".js-open-cart").forEach((button) => button.addEventListener("click", abrirCarrito));
    document.querySelectorAll(".js-open-wishlist").forEach((button) => button.addEventListener("click", abrirWishlist));
    document.getElementById("cerrarShopDrawer")?.addEventListener("click", cerrarDrawer);
    document.getElementById("shopOverlay")?.addEventListener("click", cerrarDrawer);
    document.querySelectorAll("input[name='orden']").forEach((input) => {
        input.addEventListener("change", () => {
            setParam("orden", input.value);
            renderCatalogo();
        });
    });

    pintarOpcionesFiltro();
    sincronizarControles();
    await cargarProductos();
    await actualizarContadorCarrito();
});

document.addEventListener("keydown", (event) => {
    if (event.key === "Escape") {
        panelFiltros(false);
        cerrarDrawer();
    }
});

document.addEventListener("click", async (event) => {
    const cartButton = event.target.closest("[data-add-cart]");
    const wishlistButton = event.target.closest("[data-add-wishlist]");

    if (cartButton) {
        event.preventDefault();
        await agregarAlCarrito(cartButton.dataset.addCart);
    }

    if (wishlistButton) {
        event.preventDefault();
        await agregarAWishlist(wishlistButton.dataset.addWishlist);
    }

    const qtyButton = event.target.closest("[data-cart-qty]");
    const removeButton = event.target.closest("[data-remove-cart]");
    const wishlistCartButton = event.target.closest("[data-wishlist-cart]");
    const removeWishButton = event.target.closest("[data-remove-wishlist]");

    if (qtyButton) {
        await cambiarCantidadCarrito(qtyButton.dataset.productId, Number(qtyButton.dataset.cartQty), qtyButton.dataset.cartTalla || "");
    }

    if (removeButton) {
        await quitarDelCarrito(removeButton.dataset.removeCart);
    }

    if (wishlistCartButton) {
        await moverWishlistAlCarrito(wishlistCartButton.dataset.wishlistCart);
    }

    if (removeWishButton) {
        await quitarDeWishlist(removeWishButton.dataset.removeWishlist);
    }
});

async function cargarProductos() {
    try {
        const response = await fetch("/api/productos");
        productos = response.ok ? await response.json() : [];
    } catch (error) {
        productos = [];
    }

    configurarTitulo();
    renderCatalogo();
}

function pintarOpcionesFiltro() {
    pintarBotones("filtroCategorias", filtros.categorias, "categoria");
    pintarBotones("filtroGeneros", filtros.generos, "genero");
    pintarBotones("filtroTipos", filtros.tipos, "tipo");
    pintarBotones("filtroActividades", filtros.actividades, "actividad");
    pintarBotones("filtroTallas", filtros.tallas, "talla");
}

function pintarBotones(contenedorId, opciones, parametro) {
    const contenedor = document.getElementById(contenedorId);
    if (!contenedor) {
        return;
    }

    contenedor.innerHTML = opciones.map((opcion) => `
        <button type="button" data-filter="${parametro}" data-value="${opcion}">
            ${escapeHtml(labelFiltro(opcion))}
        </button>
    `).join("");

    contenedor.querySelectorAll("button").forEach((button) => {
        button.addEventListener("click", () => {
            const activo = params.get(parametro) === button.dataset.value;
            setParam(parametro, activo ? "" : button.dataset.value);
            sincronizarControles();
            configurarTitulo();
            renderCatalogo();
        });
    });
}

function sincronizarControles() {
    document.querySelectorAll("[data-filter]").forEach((button) => {
        button.classList.toggle("active", params.get(button.dataset.filter) === button.dataset.value);
    });

    const orden = params.get("orden");
    if (orden) {
        const input = document.querySelector(`input[name='orden'][value='${cssEscape(orden)}']`);
        if (input) {
            input.checked = true;
        }
    }

    const inputBuscar = document.getElementById("inputBuscar");
    if (inputBuscar) {
        inputBuscar.value = params.get("q") || "";
    }

    const precioMax = params.get("precioMax") || "1000000";
    const filtroPrecio = document.getElementById("filtroPrecioMax");
    if (filtroPrecio) {
        filtroPrecio.value = precioMax;
        actualizarTextoPrecio(precioMax);
    }
}

function configurarTitulo() {
    const categoria = params.get("categoria");
    const etiqueta = categoria ? labelFiltro(categoria) : "Catalogo";
    document.getElementById("tituloCatalogo").textContent = etiqueta;
    document.getElementById("subtituloCatalogo").textContent = categoria
        ? `Productos filtrados por ${etiqueta}.`
        : "Todos los productos disponibles.";
    renderChips();
}

function renderCatalogo() {
    const orden = params.get("orden");
    let filtrados = productos.filter((producto) => coincideConFiltros(producto));

    if (orden === "precio_asc") {
        filtrados.sort((a, b) => Number(a.precio || 0) - Number(b.precio || 0));
    } else if (orden === "precio_desc") {
        filtrados.sort((a, b) => Number(b.precio || 0) - Number(a.precio || 0));
    } else if (orden === "novedades") {
        filtrados.sort((a, b) => new Date(b.fechaPublicacion || 0) - new Date(a.fechaPublicacion || 0));
    }

    document.getElementById("contadorProductos").textContent = `${filtrados.length} articulos encontrados`;
    document.getElementById("gridCatalogo").innerHTML = filtrados.map(renderProducto).join("")
        || `<p class="empty-products">No hay productos para este filtro.</p>`;
}

function coincideConFiltros(producto) {
    const categoria = params.get("categoria");
    const genero = params.get("genero");
    const tipo = params.get("tipo");
    const actividad = params.get("actividad");
    const talla = params.get("talla");
    const precioMax = Number(params.get("precioMax") || 1000000);
    const q = params.get("q");
    const texto = normalizar([
        producto.nombreProducto,
        producto.descripcion,
        producto.categoria?.nombreCategoria
    ].join(" "));
    const categoriaProducto = normalizar(producto.categoria?.nombreCategoria || "");

    if (categoria && !categoriaProducto.includes(normalizar(categoria))) {
        return false;
    }

    if (genero && !texto.includes(normalizar(genero))) {
        return false;
    }

    if (tipo && !coincideTexto(texto, tipo)) {
        return false;
    }

    if (actividad && !coincideTexto(texto, actividad)) {
        return false;
    }

    if (talla && !productoTieneTalla(producto, talla)) {
        return false;
    }

    if (Number(producto.precio || 0) > precioMax) {
        return false;
    }

    return !q || texto.includes(normalizar(q));
}

function coincideTexto(texto, filtro) {
    const limpio = normalizar(filtro).replaceAll("_", " ");
    return texto.includes(limpio) || limpio.split(" ").some((parte) => parte.length > 2 && texto.includes(parte));
}

function productoTieneTalla(producto, talla) {
    const tallaFiltro = normalizar(talla);
    const tallas = Array.isArray(producto.tallasStock) ? producto.tallasStock : [];
    return tallas.some((item) => normalizar(item.talla) === tallaFiltro && Number(item.stock || 0) > 0);
}

function renderProducto(producto) {
    const id = producto.id;
    const nombre = escapeHtml(producto.nombreProducto);
    const categoria = escapeHtml(producto.categoria?.nombreCategoria || "Sin categoria");
    const imagen = escapeHtml(producto.imagenUrl || "https://via.placeholder.com/600x450?text=Producto");
    const stock = Number(producto.stock || 0);

    return `
        <article class="catalog-product">
            <div class="product-media">
                <a href="/producto/${id}" aria-label="Ver detalle de ${nombre}">
                    <img src="${imagen}" alt="${nombre}">
                </a>
                <button class="wishlist-button" type="button" data-add-wishlist="${id}" aria-label="Agregar a wishlist">
                    <i class="bi bi-heart"></i>
                </button>
            </div>
            <div class="product-info">
                <p class="product-category">${categoria}</p>
                <h3>${nombre}</h3>
                <strong>${money(producto.precio)}</strong>
                <div class="product-actions">
                    <button class="btn btn-dark" type="button" data-add-cart="${id}" ${stock <= 0 ? "disabled" : ""}>
                        <i class="bi bi-bag-plus"></i>
                        ${stock <= 0 ? "Sin stock" : "Anadir al carrito"}
                    </button>
                </div>
            </div>
        </article>
    `;
}

function renderChips() {
    const chips = document.getElementById("chipsFiltros");
    const activos = ["categoria", "genero", "tipo", "actividad", "talla", "precioMax", "q", "orden"]
        .map((key) => ({ key, value: params.get(key) }))
        .filter((item) => item.value);

    chips.innerHTML = activos.length
        ? activos.map((item) => `
            <button class="chip" type="button" data-remove-filter="${item.key}">
                <i class="bi bi-x-lg"></i>${escapeHtml(labelFiltro(item.value, item.key))}
            </button>
        `).join("")
        : `<span class="text-muted">Sin filtros aplicados</span>`;

    chips.querySelectorAll("[data-remove-filter]").forEach((chip) => {
        chip.addEventListener("click", () => {
            setParam(chip.dataset.removeFilter, "");
            sincronizarControles();
            configurarTitulo();
            renderCatalogo();
        });
    });
}

function buscarDesdeNavbar(event) {
    event.preventDefault();
    setParam("q", document.getElementById("inputBuscar")?.value.trim() || "");
    configurarTitulo();
    renderCatalogo();
}

function moverFiltroPrecio(event) {
    actualizarTextoPrecio(event.target.value);
}

function aplicarFiltroPrecio(event) {
    setParam("precioMax", event.target.value);
    renderCatalogo();
}

function actualizarTextoPrecio(value) {
    const label = document.getElementById("precioFiltroTexto");
    if (label) {
        label.textContent = `max. ${money(value)}`;
    }
}

async function agregarAlCarrito(productoId) {
    const ok = await postJson("/api/carrito/items", {
        productoId: Number(productoId),
        cantidad: 1,
        talla: primeraTallaDisponible(productoId)
    });
    if (ok) {
        await actualizarContadorCarrito();
        avisar("Producto agregado al carrito");
    }
}

async function abrirCarrito() {
    abrirDrawer("Carrito");
    await renderCarrito();
}

async function renderCarrito() {
    const body = document.getElementById("shopDrawerBody");
    body.innerHTML = `<p class="text-muted">Cargando carrito...</p>`;

    const carrito = await getJsonSeguro("/api/carrito");
    const items = carrito?.detalles || carrito?.items || [];
    if (!items.length) {
        body.innerHTML = `
            <div class="drawer-empty">El carrito esta vacio</div>
            <a class="btn btn-dark w-100" href="/catalogo">Ver productos</a>
        `;
        return;
    }

    const subtotal = items.reduce((total, item) => total + precioItem(item) * Number(item.cantidad || 0), 0);
    const envio = subtotal > 0 && subtotal < 100000 ? 18600 : 0;

    body.innerHTML = `
        ${items.map(renderItemCarrito).join("")}
        <div class="drawer-summary">
            <div class="summary-line"><span>Productos (${items.length})</span><strong>${money(subtotal)}</strong></div>
            <div class="summary-line"><span>Envio</span><strong>${envio === 0 ? "Gratis" : money(envio)}</strong></div>
            <div class="summary-line total"><span>Total</span><strong>${money(subtotal + envio)}</strong></div>
            <a class="btn btn-primary w-100 mt-2" href="/checkout">Pagar</a>
            <a class="btn btn-outline-dark w-100 mt-2" href="/catalogo">Agregar mas productos</a>
        </div>
    `;
}

function renderItemCarrito(item) {
    const producto = item.producto || {};
    const cantidad = Number(item.cantidad || 0);
    return `
        <article class="cart-item">
            <img src="${escapeHtml(producto.imagenUrl || "https://via.placeholder.com/200x200?text=Producto")}" alt="${escapeHtml(producto.nombreProducto || "Producto")}">
            <div>
                <h3>${escapeHtml(producto.nombreProducto || "Producto")}</h3>
                ${item.talla ? `<small class="text-muted">Talla: ${escapeHtml(item.talla)}</small>` : ""}
                <p>${money(precioItem(item))}</p>
                <div class="qty-control">
                    <button type="button" data-product-id="${producto.id}" data-cart-talla="${escapeHtml(item.talla || "")}" data-cart-qty="${cantidad - 1}">-</button>
                    <span>${cantidad}</span>
                    <button type="button" data-product-id="${producto.id}" data-cart-talla="${escapeHtml(item.talla || "")}" data-cart-qty="${cantidad + 1}">+</button>
                </div>
            </div>
            <button class="remove-item" type="button" data-remove-cart="${producto.id}" aria-label="Quitar">
                <i class="bi bi-trash"></i>
            </button>
        </article>
    `;
}

async function cambiarCantidadCarrito(productoId, cantidad, talla = "") {
    if (cantidad <= 0) {
        await quitarDelCarrito(productoId);
        return;
    }

    const ok = await putJson(`/api/carrito/items/${productoId}`, { productoId: Number(productoId), cantidad, talla });
    if (ok) {
        await actualizarContadorCarrito();
        await renderCarrito();
    }
}

async function quitarDelCarrito(productoId) {
    const response = await fetch(`/api/carrito/items/${productoId}`, {
        method: "DELETE",
        credentials: "same-origin",
        headers: crearHeaders()
    });
    if (response.ok) {
        await actualizarContadorCarrito();
        await renderCarrito();
    }
}

async function abrirWishlist() {
    abrirDrawer("Lista de deseos");
    const body = document.getElementById("shopDrawerBody");
    body.innerHTML = `<p class="text-muted">Cargando favoritos...</p>`;
    const wishlist = await getJsonSeguro("/api/wishlist");
    const productosWish = wishlist?.productos || [];

    body.innerHTML = productosWish.length ? productosWish.map((producto) => `
        <article class="wishlist-item">
            <img src="${escapeHtml(producto.imagenUrl || "https://via.placeholder.com/200x200?text=Producto")}" alt="${escapeHtml(producto.nombreProducto || "Producto")}">
            <div>
                <h3>${escapeHtml(producto.nombreProducto || "Producto")}</h3>
                <p>${money(producto.precio)}</p>
                <button class="btn btn-sm btn-dark mt-2" type="button" data-wishlist-cart="${producto.id}">Agregar al carrito</button>
            </div>
            <button class="remove-item" type="button" data-remove-wishlist="${producto.id}" aria-label="Quitar">
                <i class="bi bi-trash"></i>
            </button>
        </article>
    `).join("") : `
        <div class="drawer-empty">Tu lista de deseos esta vacia</div>
        <a class="btn btn-dark w-100" href="/catalogo">Ver productos</a>
    `;
}

async function quitarDeWishlist(productoId) {
    const response = await fetch(`/api/wishlist/productos/${productoId}`, {
        method: "DELETE",
        credentials: "same-origin",
        headers: crearHeaders()
    });
    if (response.ok) {
        await abrirWishlist();
    }
}

async function moverWishlistAlCarrito(productoId) {
    const ok = await postJson("/api/carrito/items", {
        productoId: Number(productoId),
        cantidad: 1,
        talla: primeraTallaDisponible(productoId)
    });
    if (!ok) {
        return;
    }

    await fetch(`/api/wishlist/productos/${productoId}`, {
        method: "DELETE",
        credentials: "same-origin",
        headers: crearHeaders()
    });
    await actualizarContadorCarrito();
    await abrirCarrito();
    avisar("Producto movido al carrito");
}

function primeraTallaDisponible(productoId) {
    const producto = productos.find((item) => Number(item.id) === Number(productoId));
    const talla = producto?.tallasStock?.find((item) => Number(item.stock || 0) > 0);
    return talla?.talla || "";
}

function abrirDrawer(titulo) {
    document.getElementById("shopDrawerTitle").textContent = titulo;
    document.getElementById("shopOverlay").hidden = false;
    document.getElementById("shopDrawer").classList.add("open");
    document.getElementById("shopDrawer").setAttribute("aria-hidden", "false");
}

function cerrarDrawer() {
    document.getElementById("shopOverlay")?.setAttribute("hidden", "");
    document.getElementById("shopDrawer")?.classList.remove("open");
    document.getElementById("shopDrawer")?.setAttribute("aria-hidden", "true");
}

async function agregarAWishlist(productoId) {
    const ok = await postJson(`/api/wishlist/productos/${productoId}`);
    if (ok) {
        avisar("Producto agregado a wishlist");
    }
}

async function postJson(url, body) {
    const response = await fetch(url, {
        method: "POST",
        credentials: "same-origin",
        headers: crearHeaders(body ? { "Content-Type": "application/json" } : {}),
        body: body ? JSON.stringify(body) : undefined
    });

    if (requiereLogin(response)) {
        irALogin();
        return false;
    }

    if (!response.ok) {
        avisar("No se pudo completar la accion");
        return false;
    }

    return true;
}

async function putJson(url, body) {
    const response = await fetch(url, {
        method: "PUT",
        credentials: "same-origin",
        headers: crearHeaders({ "Content-Type": "application/json" }),
        body: JSON.stringify(body)
    });

    if (!response.ok) {
        avisar("No se pudo actualizar el carrito");
        return false;
    }

    return true;
}

async function getJsonSeguro(url) {
    const response = await fetch(url, {
        credentials: "same-origin",
        headers: crearHeaders()
    });

    if (requiereLogin(response)) {
        irALogin();
        return null;
    }

    return response.ok ? response.json() : null;
}

function precioItem(item) {
    return Number(item.precioUnitario || item.producto?.precio || 0);
}

function irALogin() {
    const regreso = encodeURIComponent(window.location.pathname + window.location.search);
    window.location.href = `/sesion?redirect=${regreso}`;
}

async function actualizarContadorCarrito() {
    try {
        const response = await fetch("/api/carrito", {
            credentials: "same-origin",
            headers: crearHeaders()
        });
        if (!response.ok) {
            return;
        }

        const carrito = await response.json();
        const items = carrito.detalles || carrito.items || [];
        const cantidad = items.reduce((total, item) => total + Number(item.cantidad || 0), 0);
        document.querySelectorAll("#contadorCarritoDesktop, #contadorCarritoMobile").forEach((badge) => {
            badge.textContent = cantidad;
            badge.classList.toggle("d-none", cantidad <= 0);
        });
    } catch (error) {
        // El contador es decorativo si el usuario aun no inicio sesion.
    }
}

function crearHeaders(base = {}) {
    return {...base};
}

function requiereLogin(response) {
    return response.status === 401
        || response.status === 403
        || response.redirected
        || response.url.includes("/login")
        || response.url.includes("/sesion")
        || response.url.includes("/sin-permiso");
}

function borrarFiltros() {
    window.location.href = "/catalogo";
}

function panelFiltros(open) {
    document.getElementById("panelFiltros")?.classList.toggle("open", open);
}

function setParam(key, value) {
    if (value) {
        params.set(key, value);
    } else {
        params.delete(key);
    }

    const query = params.toString();
    const url = query ? `${window.location.pathname}?${query}` : window.location.pathname;
    window.history.replaceState({}, "", url);
    renderChips();
}

function avisar(mensaje) {
    const alerta = document.createElement("div");
    alerta.className = "catalog-toast";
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

function labelFiltro(value, key = "") {
    if (key === "precioMax") {
        return `Max. ${money(value)}`;
    }

    return String(value || "")
        .replaceAll("_", " ")
        .toLowerCase()
        .replace(/\b\w/g, (letter) => letter.toUpperCase());
}

function normalizar(value) {
    const limpio = String(value || "")
        .replaceAll("Ñ", "N")
        .replaceAll("ñ", "n")
        .replaceAll("ú", "u")
        .replaceAll("é", "e")
        .replaceAll("á", "a")
        .replaceAll("í", "i")
        .replaceAll("ó", "o");

    return limpio
        .normalize("NFD")
        .replace(/[\u0300-\u036f]/g, "")
        .replace(/Ñ/g, "N")
        .replace(/ñ/g, "n")
        .toUpperCase()
        .replace(/\s+/g, " ")
        .trim();
}

function cssEscape(value) {
    return String(value || "").replace(/'/g, "\\'");
}

function escapeHtml(value) {
    return String(value || "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}

