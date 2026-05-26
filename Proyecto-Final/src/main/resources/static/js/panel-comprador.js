let pedidosComprador = [];
let devolucionesComprador = [];
let filtroEstadoCompras = "";
let pedidoSeleccionadoId = null;

function tBuyer(key, fallback) {
    return window.buyerPanelI18n?.[key] || fallback;
}

document.addEventListener("DOMContentLoaded", async () => {
    prepararPanelComprador();
    await cargarPerfilComprador();
    document.getElementById("buscarCompras")?.addEventListener("input", renderPedidosComprador);
    await cargarPedidos();
    await cargarDevolucionesComprador();
    setInterval(cargarPedidosSilencioso, 15000);
});

function prepararPanelComprador() {
    document.querySelectorAll("[data-buyer-view]").forEach((button) => {
        button.addEventListener("click", () => mostrarVistaComprador(button.dataset.buyerView));
    });
    document.querySelectorAll("[data-order-filter]").forEach((button) => {
        button.addEventListener("click", () => {
            filtroEstadoCompras = button.dataset.orderFilter;
            document.querySelectorAll("[data-order-filter]").forEach((item) => item.classList.toggle("active", item === button));
            renderPedidosComprador();
        });
    });
}

function mostrarVistaComprador(view) {
    document.querySelectorAll("[data-buyer-view]").forEach((button) => button.classList.toggle("active", button.dataset.buyerView === view));
    document.querySelectorAll(".buyer-view").forEach((section) => section.classList.remove("active"));
    if (view === "orders") {
        document.getElementById("buyerOrdersView").classList.add("active");
        document.querySelector(".order-detail").classList.add("active");
        document.querySelector(".buyer-hero h1").textContent = tBuyer("myOrders", "Mis compras");
        document.querySelector(".buyer-hero p").textContent = tBuyer("breadcrumbOrders", "Home > Mi cuenta > Mis compras");
    } else if (view === "profile") {
        document.getElementById("buyerProfileView").classList.add("active");
        document.querySelector(".buyer-hero h1").textContent = tBuyer("personalInfo", "Informacion personal");
        document.querySelector(".buyer-hero p").textContent = tBuyer("breadcrumbProfile", "Home > Mi cuenta > Informacion personal");
    } else if (view === "returns") {
        document.getElementById("buyerReturnsView").classList.add("active");
        document.querySelector(".buyer-hero h1").textContent = "Devoluciones";
        document.querySelector(".buyer-hero p").textContent = "Home > Mi cuenta > Devoluciones";
        renderDevolucionesComprador();
    } else if (view === "password") {
        document.getElementById("buyerPasswordView").classList.add("active");
        document.querySelector(".buyer-hero h1").textContent = tBuyer("changePassword", "Cambiar contrasena");
        document.querySelector(".buyer-hero p").textContent = tBuyer("breadcrumbPassword", "Home > Mi cuenta > Cambiar contrasena");
    }
}

async function cargarDevolucionesComprador() {
    const response = await fetch("/api/devoluciones/mis-devoluciones");
    devolucionesComprador = response.ok ? await response.json() : [];
    renderDevolucionesComprador();
}

function renderDevolucionesComprador() {
    const contenedor = document.getElementById("listaDevolucionesComprador");
    if (!contenedor) {
        return;
    }
    contenedor.innerHTML = devolucionesComprador.map((devolucion) => {
        const detalle = devolucion.detallePedido || {};
        const producto = detalle.producto || {};
        return `
            <article class="return-card">
                <img src="${escapeHtml(producto.imagenUrl || "https://via.placeholder.com/120?text=Producto")}" alt="${escapeHtml(producto.nombreProducto || "Producto")}">
                <div>
                    <div class="d-flex align-items-center gap-2 flex-wrap">
                        <strong>${escapeHtml(producto.nombreProducto || "Producto")}</strong>
                        ${estadoDevolucionBadge(devolucion.estado)}
                    </div>
                    <p class="mb-1 text-muted">Pedido #${escapeHtml(detalle.pedido?.id || "")} ${detalle.talla ? `- Talla ${escapeHtml(detalle.talla)}` : ""}</p>
                    <p class="mb-1">${escapeHtml(devolucion.motivo || "")}</p>
                    <small class="text-muted">${devolucion.fechaSolicitud ? new Date(devolucion.fechaSolicitud).toLocaleString("es-CO") : ""}</small>
                </div>
            </article>
        `;
    }).join("") || `
        <div class="empty-order-card">
            <h2>No tienes devoluciones.</h2>
            <p class="mb-0 text-muted">Cuando un pedido este entregado, podras solicitar devolucion desde sus detalles.</p>
        </div>
    `;
}

function abrirSolicitudDevolucion(detalleId) {
    document.getElementById("devolucionDetalleId").value = detalleId;
    document.getElementById("devolucionMotivo").value = "";
    bootstrap.Modal.getOrCreateInstance(document.getElementById("modalSolicitarDevolucion")).show();
}

async function enviarSolicitudDevolucion() {
    const detallePedidoId = Number(document.getElementById("devolucionDetalleId").value);
    const motivo = document.getElementById("devolucionMotivo").value.trim();
    if (!detallePedidoId || !motivo) {
        mostrarAvisoComprador("Escribe el motivo de la devolucion.");
        return;
    }
    const response = await fetch("/api/devoluciones", {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify({detallePedidoId, motivo})
    });
    if (!response.ok) {
        const data = await parseResponse(response);
        mostrarAvisoComprador(data?.message || "No fue posible crear la devolucion.");
        return;
    }
    bootstrap.Modal.getOrCreateInstance(document.getElementById("modalSolicitarDevolucion")).hide();
    await cargarPedidos();
    await cargarDevolucionesComprador();
    mostrarVistaComprador("returns");
}

document.addEventListener("submit", async (event) => {
    const form = event.target.closest("[data-review-form]");
    if (!form) {
        return;
    }

    event.preventDefault();
    await enviarComentario(form);
});

async function cargarPedidos() {
    const response = await fetch("/api/pedidos/mis-pedidos");
    const contenedor = document.getElementById("listaPedidos");

    if (!response.ok) {
        mostrarSinCompras();
        return;
    }

    pedidosComprador = await response.json();
    if (!pedidosComprador.length) {
        mostrarSinCompras();
        return;
    }

    renderPedidosComprador();
}

async function cargarPedidosSilencioso() {
    const response = await fetch("/api/pedidos/mis-pedidos");
    if (!response.ok) {
        return;
    }
    pedidosComprador = await response.json();
    renderPedidosComprador();
}

function renderPedidosComprador() {
    const contenedor = document.getElementById("listaPedidos");
    const busqueda = normalizar(document.getElementById("buscarCompras")?.value || "");
    const visibles = pedidosComprador.filter((pedido) => {
        const texto = normalizar([
            pedido.id,
            pedido.direccionEntrega,
            pedido.estadoEnvio,
            ...(pedido.detalles || []).map((item) => item.producto?.nombreProducto)
        ].join(" "));
        return (!filtroEstadoCompras || (pedido.estadoEnvio || "") === filtroEstadoCompras) && (!busqueda || texto.includes(busqueda));
    });

    contenedor.innerHTML = visibles.map((pedido) => renderPedidoCard(pedido, pedidosComprador.indexOf(pedido))).join("")
        || `<div class="empty-order-card"><h2>${escapeHtml(tBuyer("noSearch", "No hay compras con esa busqueda."))}</h2></div>`;
    contenedor.querySelectorAll("[data-pedido-index]").forEach((button) => {
        button.addEventListener("click", () => mostrarDetallePedido(Number(button.dataset.pedidoIndex)));
    });
    if (visibles.length) {
        const seleccionado = pedidoSeleccionadoId
            ? visibles.find((pedido) => Number(pedido.id) === Number(pedidoSeleccionadoId))
            : visibles[0];
        mostrarDetallePedido(pedidosComprador.indexOf(seleccionado || visibles[0]));
    }
}

function mostrarSinCompras() {
    document.getElementById("listaPedidos").innerHTML = `
        <div class="empty-order-card">
            <h2>${escapeHtml(tBuyer("noOrders", "Todavia no tienes compras registradas."))}</h2>
            <p class="mb-0 text-muted">${escapeHtml(tBuyer("noOrdersText", "Cuando compres algo, aqui vas a ver el seguimiento del pedido."))}</p>
        </div>
    `;
    document.getElementById("detallePedido").innerHTML = `
        <div class="detail-empty">
            ${escapeHtml(tBuyer("noTracking", "Aun no hay pedidos para rastrear."))}
        </div>
    `;
}

async function cargarPerfilComprador() {
    const response = await fetch("/api/usuarios/actual");
    if (!response.ok || response.status === 204) {
        return;
    }
    const usuario = await response.json();
    document.getElementById("buyerName").textContent = `${usuario.nombre || ""} ${usuario.apellido || ""}`.trim() || "Comprador";
    document.getElementById("buyerAvatar").src = usuario.fotoPerfilUrl || "/css/assets/lgo.png";
    document.getElementById("buyerPerfilNombre").value = usuario.nombre || "";
    document.getElementById("buyerPerfilApellido").value = usuario.apellido || "";
    document.getElementById("buyerPerfilTelefono").value = usuario.telefono || "";
    document.getElementById("buyerPerfilFotoUrl").value = usuario.fotoPerfilUrl || "";
    const rolNormalizado = String(usuario.rol || "").replace("ROLE_", "").toUpperCase();
    const sellerPanelLink = document.getElementById("buyerSellerPanelLink");
    if (sellerPanelLink) {
        sellerPanelLink.classList.toggle("d-none", rolNormalizado !== "VENDEDOR");
    }
}

async function guardarPerfilComprador() {
    const fotoUrl = await subirImagenComprador("buyerPerfilFotoArchivo", document.getElementById("buyerPerfilFotoUrl").value.trim());
    const response = await fetch("/api/usuarios/actual", {
        method: "PUT",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify({
            nombre: document.getElementById("buyerPerfilNombre").value.trim(),
            apellido: document.getElementById("buyerPerfilApellido").value.trim(),
            telefono: document.getElementById("buyerPerfilTelefono").value.trim(),
            fotoPerfilUrl: fotoUrl
        })
    });
    mostrarAvisoComprador(response.ok ? "Informacion actualizada" : "No se pudo actualizar");
    if (response.ok) {
        await cargarPerfilComprador();
    }
}

async function subirImagenComprador(inputId, fallback) {
    const archivo = document.getElementById(inputId)?.files[0];
    if (!archivo) {
        return fallback;
    }
    const formData = new FormData();
    formData.append("archivo", archivo);
    const response = await fetch("/api/usuarios/actual/foto", {method: "POST", body: formData});
    return response.ok ? (await response.json()).imagenUrl : fallback;
}

async function cambiarPasswordComprador() {
    const passwordNueva = document.getElementById("buyerPasswordNueva").value;
    const error = validarPassword(passwordNueva);
    if (error) {
        mostrarAvisoComprador(error);
        return;
    }
    const response = await fetch("/api/usuarios/actual/password", {
        method: "PUT",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify({
            passwordActual: document.getElementById("buyerPasswordActual").value,
            passwordNueva
        })
    });
    mostrarAvisoComprador(response.ok ? "Contrasena actualizada" : "No se pudo cambiar la contrasena");
}

function validarPassword(value) {
    if (value.length < 8) {
        return "La contrasena debe tener minimo 8 caracteres.";
    }
    if (!/[A-Z]/.test(value)) {
        return "Falta una letra mayuscula.";
    }
    if (!/[a-z]/.test(value)) {
        return "Falta una letra minuscula.";
    }
    if (!/\d/.test(value)) {
        return "Falta un numero.";
    }
    if (!/[!@#$%^&*(),.?\":{}|<>_\-+=]/.test(value)) {
        return "Falta un caracter especial.";
    }
    return "";
}

function mostrarAvisoComprador(mensaje) {
    const modal = document.getElementById("modalRastreoComprador");
    document.querySelector("#modalRastreoComprador .modal-title").textContent = "Aviso";
    document.getElementById("modalRastreoBody").innerHTML = `<p class="mb-0">${escapeHtml(mensaje)}</p>`;
    bootstrap.Modal.getOrCreateInstance(modal).show();
}

function renderPedidoCard(pedido, index) {
    const primerDetalle = pedido.detalles?.[0] || {};
    const producto = primerDetalle.producto || {};
    const totalItems = (pedido.detalles || []).reduce((total, item) => total + Number(item.cantidad || 0), 0);

    return `
        <button class="order-card" type="button" data-pedido-index="${index}">
            <img src="${escapeHtml(producto.imagenUrl || "https://via.placeholder.com/180?text=Pedido")}" alt="${escapeHtml(producto.nombreProducto || "Pedido")}">
            <div>
                <span class="order-state">${escapeHtml(labelEstado(pedido.estadoEnvio || pedido.estado))}</span>
                <h2>${escapeHtml(tBuyer("order", "Pedido"))} #${pedido.id}</h2>
                <p class="mb-1">${escapeHtml(producto.nombreProducto || "Compra")} ${totalItems > 1 ? `y ${totalItems - 1} mas` : ""}</p>
                <small>${new Date(pedido.fechaPedido).toLocaleString("es-CO")}</small>
            </div>
            <strong>${money(pedido.total)}</strong>
        </button>
    `;
}

function mostrarDetallePedido(index) {
    document.querySelectorAll("[data-pedido-index]").forEach((card) => {
        card.classList.toggle("active", Number(card.dataset.pedidoIndex) === index);
    });

    const pedido = pedidosComprador[index];
    pedidoSeleccionadoId = pedido?.id || null;
    const detalle = document.getElementById("detallePedido");
    const estado = pedido.estadoEnvio || "PREPARANDO";
    const pasos = pasosPedido(pedido);
    const visibles = pasos.filter((paso) => paso.visible);
    const ultimoVisible = visibles.length - 1;
    const estadoClase = normalizarClaseEstado(estado);

    detalle.innerHTML = `
        <div class="tracking-status tracking-status-${estadoClase}">
            <i class="bi bi-check-circle-fill"></i>
            ${escapeHtml(labelEstado(estado))}
        </div>
        <div class="delivery-card delivery-card-${estadoClase}">
            <div class="delivery-head"><i class="bi bi-check-lg"></i> ${escapeHtml(labelEstado(estado))}</div>
            <div class="delivery-body">
                <h2>${escapeHtml(estado === "ENTREGADO" ? tBuyer("deliveredToCustomer", "Entregado al cliente") : tBuyer("packageTracking", "Seguimiento del paquete"))}</h2>
                <p class="text-muted">${escapeHtml(tBuyer("order", "Pedido"))} #${pedido.id} - ${new Date(pedido.fechaPedido).toLocaleString("es-CO")}</p>
                <div class="delivery-actions">
                    <button class="btn btn-outline-dark" type="button" onclick="abrirRastreoComprador(${index})"><i class="bi bi-clock-history"></i> ${escapeHtml(tBuyer("viewFullStatus", "Ver estado completo"))}</button>
                    <a class="btn btn-outline-dark" href="/catalogo"><i class="bi bi-search"></i> ${escapeHtml(tBuyer("searchMoreProducts", "Buscar mas productos"))}</a>
                </div>
            </div>
        </div>
        <div class="timeline">
            ${visibles.map((paso, pasoIndex) => `
                <div class="timeline-item ${pasoIndex === ultimoVisible ? "current" : "done"}">
                    <strong>${paso.titulo}</strong>
                    <span>${paso.texto}</span>
                    <small>${formatearFecha(paso.fecha)}</small>
                </div>
            `).join("")}
        </div>
        <div class="detail-products">
            <h3>${escapeHtml(tBuyer("orderDetails", "Detalles del pedido"))}</h3>
            ${(pedido.detalles || []).map((item) => {
                const producto = item.producto || {};
                return `
                    <div class="detail-product">
                        <img src="${escapeHtml(producto.imagenUrl || "https://via.placeholder.com/100?text=Producto")}" alt="${escapeHtml(producto.nombreProducto || "Producto")}">
                        <span><a href="/producto/${producto.id}" target="_blank">${escapeHtml(producto.nombreProducto || "Producto")}</a> x ${item.cantidad}</span>
                        <strong>${money(item.subtotal)}</strong>
                    </div>
                    ${renderAccionDevolucion(item, estado)}
                    ${estado === "ENTREGADO" ? renderFormularioComentario(producto) : ""}
                `;
            }).join("")}
            <div class="d-flex justify-content-between mt-3"><span>${escapeHtml(tBuyer("shipping", "Envio"))}</span><strong>${money(pedido.costoEnvio || 0)}</strong></div>
            <div class="d-flex justify-content-between fs-5 fw-bold"><span>${escapeHtml(tBuyer("total", "Total"))}</span><strong>${money(pedido.total)}</strong></div>
            <p class="mt-3 mb-0"><strong>${escapeHtml(tBuyer("address", "Direccion"))}:</strong> ${escapeHtml(pedido.direccionEntrega || tBuyer("noAddress", "Sin direccion registrada"))}</p>
        </div>
    `;
}

function renderAccionDevolucion(item, estadoPedido) {
    if (estadoPedido !== "ENTREGADO" || !item?.id) {
        return "";
    }
    if (item.devolucion) {
        return `<div class="return-inline">${estadoDevolucionBadge(item.devolucion.estado)} <span>${escapeHtml(item.devolucion.motivo || "")}</span></div>`;
    }
    return `
        <div class="return-inline">
            <button class="btn btn-sm btn-outline-danger" type="button" onclick="abrirSolicitudDevolucion(${Number(item.id)})">
                <i class="bi bi-arrow-counterclockwise"></i> Solicitar devolucion
            </button>
        </div>
    `;
}

function estadoDevolucionBadge(estado) {
    const value = String(estado || "SOLICITADA").toUpperCase();
    const color = value === "APROBADA" || value === "RECIBIDA" ? "success"
        : value === "RECHAZADA" ? "danger"
            : "warning";
    return `<span class="badge text-bg-${color}">${escapeHtml(labelEstado(value))}</span>`;
}

function abrirRastreoComprador(index) {
    const pedido = pedidosComprador[index];
    const estado = pedido.estadoEnvio || "PREPARANDO";
    const visibles = pasosPedido(pedido).filter((paso) => paso.visible);
    const ultimoVisible = visibles.length - 1;
    document.getElementById("modalRastreoBody").innerHTML = `
        <div class="timeline">
            ${visibles.map((paso, pasoIndex) => `
                <div class="timeline-item ${pasoIndex === ultimoVisible ? "current" : "done"}">
                    <strong>${paso.titulo}</strong>
                    <span>${paso.texto}</span>
                    <small>${formatearFecha(paso.fecha)}</small>
                </div>
            `).join("")}
        </div>
    `;
    bootstrap.Modal.getOrCreateInstance(document.getElementById("modalRastreoComprador")).show();
}

function pasosPedido(pedido) {
    const estado = pedido.estadoEnvio || "PREPARANDO";
    const orden = ["PAGADO", "PREPARANDO", "EN_CAMINO", "ENTREGADO"];
    const indiceActual = Math.max(1, orden.indexOf(estado));
    const fechaPedido = pedido.fechaPedido;
    return [
        {
            codigo: "PAGADO",
            titulo: tBuyer("paymentConfirmed", "Pago confirmado"),
            texto: tBuyer("paymentConfirmedText", "Recibimos tu pago."),
            fecha: pedido.fechaPago || fechaPedido
        },
        {
            codigo: "PREPARANDO",
            titulo: tBuyer("packagePreparing", "Preparando paquete"),
            texto: tBuyer("packagePreparingText", "El vendedor esta alistando los productos."),
            fecha: pedido.fechaPreparando || fechaPedido
        },
        {
            codigo: "EN_CAMINO",
            titulo: tBuyer("packageOnWay", "Paquete en ruta"),
            texto: tBuyer("packageOnWayText", "El paquete va hacia tu ubicacion de entrega."),
            fecha: pedido.fechaEnCamino
        },
        {
            codigo: "ENTREGADO",
            titulo: tBuyer("packageDelivered", "Entregado"),
            texto: tBuyer("packageDeliveredText", "Paquete entregado a cliente final."),
            fecha: pedido.fechaEntregado
        }
    ].map((paso, index) => ({
        ...paso,
        visible: index <= indiceActual && (index < 2 || Boolean(paso.fecha) || index === indiceActual)
    }));
}

function formatearFecha(value) {
    return value ? new Date(value).toLocaleString("es-CO") : "";
}

function normalizarClaseEstado(value) {
    return String(value || "").toLowerCase().replaceAll("_", "-");
}

function renderFormularioComentario(producto) {
    if (!producto?.id) {
        return "";
    }

    return `
        <form class="review-form" data-review-form data-producto-id="${producto.id}">
            <label>Califica este producto</label>
            <div class="review-grid">
                <select class="form-select form-select-sm" name="calificacion" required>
                    <option value="5">5 estrellas</option>
                    <option value="4">4 estrellas</option>
                    <option value="3">3 estrellas</option>
                    <option value="2">2 estrellas</option>
                    <option value="1">1 estrella</option>
                </select>
                <button class="btn btn-sm btn-dark" type="submit">Comentar</button>
            </div>
            <textarea class="form-control form-control-sm mt-2" name="comentario" rows="2" minlength="3" maxlength="500" placeholder="Cuenta como te fue con el producto" required></textarea>
            <small class="review-message text-muted"></small>
        </form>
    `;
}

async function enviarComentario(form) {
    const payload = {
        productoId: Number(form.dataset.productoId),
        calificacion: Number(form.elements.calificacion.value),
        comentario: form.elements.comentario.value.trim()
    };

    const response = await fetch("/api/comentarios", {
        method: "POST",
        credentials: "same-origin",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify(payload)
    });

    const message = form.querySelector(".review-message");
    if (response.ok) {
        form.reset();
        message.textContent = "Gracias, tu resena quedo publicada.";
        return;
    }

    const data = await parseResponse(response);
    message.textContent = data?.message || "No fue posible publicar la resena.";
}

async function parseResponse(response) {
    const raw = await response.text();
    if (!raw) {
        return null;
    }
    try {
        return JSON.parse(raw);
    } catch (error) {
        return {message: raw};
    }
}

function labelEstado(estado) {
    return String(estado || "PREPARANDO")
        .replaceAll("_", " ")
        .toLowerCase()
        .replace(/\b\w/g, (letter) => letter.toUpperCase());
}

function money(value) {
    return Number(value || 0).toLocaleString("es-CO", {
        style: "currency",
        currency: "COP",
        maximumFractionDigits: 0
    });
}

function escapeHtml(value) {
    return String(value || "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}

function normalizar(value) {
    return String(value || "")
        .normalize("NFD")
        .replace(/[\u0300-\u036f]/g, "")
        .toUpperCase();
}
