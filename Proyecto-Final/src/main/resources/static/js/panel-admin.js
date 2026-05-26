const titulos = {
    resumen: ["Panel administrativo", "Control general del sistema."],
    solicitudes: ["Solicitudes", "Aprobacion y rechazo de vendedores."],
    usuarios: ["Usuarios", "Gestion y supervision de cuentas registradas."],
    productos: ["Productos", "Supervision del catalogo publicado."],
    pedidos: ["Pedidos", "Consulta y seguimiento de las compras realizadas."],
    devoluciones: ["Devoluciones", "Revision y estado de productos devueltos."],
    banners: ["Inicio visual", "Administracion de las imagenes principales."],
    footer: ["Footer", "Edicion del pie de pagina del sitio."]
};

let usuariosRegistrados = [];
let productosRegistrados = [];
let pedidosRegistrados = [];
let bannersRegistrados = [];
let devolucionesRegistradas = [];

document.addEventListener("DOMContentLoaded", async () => {
    prepararNavegacion();
    document.getElementById("formBanner")?.addEventListener("submit", guardarBanner);
    document.getElementById("formFooter")?.addEventListener("submit", guardarFooter);
    document.getElementById("cancelarEdicionBanner")?.addEventListener("click", limpiarFormularioBanner);
    document.getElementById("buscarUsuarios")?.addEventListener("input", renderUsuarios);
    document.getElementById("buscarProductos")?.addEventListener("input", renderProductos);
    document.getElementById("buscarPedidos")?.addEventListener("input", renderPedidos);
    document.getElementById("buscarBanners")?.addEventListener("input", renderBanners);
    await cargarUsuarioActual();
    await cargarTodo();
});

function prepararNavegacion() {
    document.querySelectorAll(".nav-tool[data-section]").forEach((button) => {
        button.addEventListener("click", () => mostrarSeccion(button.dataset.section));
    });

    const params = new URLSearchParams(window.location.search);
    const section = params.get("section");
    if (section && document.getElementById(section)) {
        mostrarSeccion(section);
    }
}

function mostrarSeccion(sectionId) {
    document.querySelectorAll(".nav-tool[data-section]").forEach((button) => {
        button.classList.toggle("active", button.dataset.section === sectionId);
    });

    document.querySelectorAll(".panel-section").forEach((section) => {
        section.classList.toggle("active", section.id === sectionId);
    });

    const activeButton = document.querySelector(`.nav-tool[data-section='${sectionId}']`);
    const [titulo, subtitulo] = activeButton?.dataset.title
        ? [activeButton.dataset.title, activeButton.dataset.subtitle || ""]
        : (titulos[sectionId] || titulos.resumen);
    document.getElementById("tituloSeccion").textContent = titulo;
    document.getElementById("subtituloSeccion").textContent = subtitulo;
}

async function cargarTodo() {
    await Promise.all([
        cargarEstadisticas(),
        cargarSolicitudes(),
        cargarUsuarios(),
        cargarProductos(),
        cargarPedidos(),
        cargarDevolucionesAdmin(),
        cargarBanners(),
        cargarFooterAdmin()
    ]);
}

async function cargarFooterAdmin() {
    const footer = await getJson("/api/admin/footer");
    document.getElementById("footerDescripcion").value = footer.descripcion || "";
    document.getElementById("footerHombreTitulo").value = footer.hombreTitulo || "";
    document.getElementById("footerHombreLinks").value = footer.hombreLinks || "";
    document.getElementById("footerMujerTitulo").value = footer.mujerTitulo || "";
    document.getElementById("footerMujerLinks").value = footer.mujerLinks || "";
    document.getElementById("footerNinosTitulo").value = footer.ninosTitulo || "";
    document.getElementById("footerNinosLinks").value = footer.ninosLinks || "";
    document.getElementById("footerAyudaTitulo").value = footer.ayudaTitulo || "";
    document.getElementById("footerAyudaLinks").value = footer.ayudaLinks || "";
    document.getElementById("footerColumnasExtra").value = footer.columnasExtra || "";
    document.getElementById("footerCopyright").value = footer.copyright || "";
    renderFooterPreview(footer);
}

async function guardarFooter(event) {
    event.preventDefault();
    const payload = {
        descripcion: document.getElementById("footerDescripcion").value.trim(),
        hombreTitulo: document.getElementById("footerHombreTitulo").value.trim(),
        hombreLinks: document.getElementById("footerHombreLinks").value.trim(),
        mujerTitulo: document.getElementById("footerMujerTitulo").value.trim(),
        mujerLinks: document.getElementById("footerMujerLinks").value.trim(),
        ninosTitulo: document.getElementById("footerNinosTitulo").value.trim(),
        ninosLinks: document.getElementById("footerNinosLinks").value.trim(),
        ayudaTitulo: document.getElementById("footerAyudaTitulo").value.trim(),
        ayudaLinks: document.getElementById("footerAyudaLinks").value.trim(),
        columnasExtra: document.getElementById("footerColumnasExtra").value.trim(),
        copyright: document.getElementById("footerCopyright").value.trim()
    };

    const response = await fetch("/api/admin/footer", {
        method: "PUT",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify(payload)
    });
    if (!response.ok) {
        mostrarModalAdmin("No se pudo guardar", "El footer no se pudo actualizar.");
        return;
    }
    const footer = await response.json();
    renderFooterPreview(footer);
    mostrarModalAdmin("Footer guardado", "El pie de pagina del sitio fue actualizado.");
}

function renderFooterPreview(footer) {
    const preview = document.getElementById("footerPreview");
    if (!preview) {
        return;
    }

    const columnas = [
        [footer.hombreTitulo, footer.hombreLinks],
        [footer.mujerTitulo, footer.mujerLinks],
        [footer.ninosTitulo, footer.ninosLinks],
        [footer.ayudaTitulo, footer.ayudaLinks],
        ...String(footer.columnasExtra || "").split("\n").filter(Boolean).map((line) => [line.split(":")[0], line.split(":").slice(1).join(":")])
    ];

    preview.innerHTML = `
        <div class="footer-preview-grid">
            <div>
                <img src="/css/assets/lgo.png" alt="Logo">
                <p>${escapeHtml(footer.descripcion || "")}</p>
            </div>
            ${columnas.map(([titulo, links]) => `
                <div>
                    <h4>${escapeHtml(titulo || "")}</h4>
                    ${String(links || "").split("|").filter(Boolean).map((link) => `<a href="#">${escapeHtml(link.trim())}</a>`).join("")}
                </div>
            `).join("")}
        </div>
        <div class="footer-preview-copy"><small>${escapeHtml(footer.copyright || "")}</small></div>
    `;
}

async function cargarUsuarioActual() {
    const response = await fetch("/api/usuarios/actual");
    if (!response.ok || response.status === 204) {
        return;
    }

    const usuario = await response.json();
    document.getElementById("adminNombre").textContent = `${usuario.nombre || ""} ${usuario.apellido || ""}`.trim() || "Administrador";
}

async function cargarEstadisticas() {
    const data = await getJson("/api/admin/estadisticas");
    document.getElementById("statUsuarios").textContent = data.usuarios ?? 0;
    document.getElementById("statProductos").textContent = data.productos ?? 0;
    document.getElementById("statPedidos").textContent = data.pedidos ?? 0;
    document.getElementById("statVentas").textContent = money(data.totalVentas ?? 0);

    const tbody = document.getElementById("tablaVentasVendedor");
    tbody.innerHTML = "";
    (data.ventasPorVendedor || []).forEach((fila) => {
        tbody.innerHTML += `
            <tr>
                <td>${fila[0]}</td>
                <td>${fila[1]}</td>
                <td>${money(fila[2])}</td>
            </tr>
        `;
    });
    if (!tbody.innerHTML) {
        tbody.innerHTML = `<tr><td colspan="3" class="text-muted">Todavia no hay ventas registradas.</td></tr>`;
    }
}

async function cargarSolicitudes() {
    const solicitudes = (await getJson("/api/solicitudes-vendedor"))
        .filter((solicitud) => solicitud.estado === "PENDIENTE")
        .sort((a, b) => Number(b.id || 0) - Number(a.id || 0));
    const tbody = document.getElementById("tablaSolicitudes");
    tbody.innerHTML = "";

    solicitudes.forEach((solicitud) => {
        const pendiente = solicitud.estado === "PENDIENTE";
        tbody.innerHTML += `
            <tr>
                <td>${escapeHtml(solicitud.nombreTienda || "")}</td>
                <td>${escapeHtml(solicitud.categoriaTienda || "")}</td>
                <td>${escapeHtml(solicitud.usuario?.correo || "")}</td>
                <td>${estadoBadge(solicitud.estado)}</td>
                <td>
                    <button class="btn btn-sm btn-success" ${pendiente ? "" : "disabled"} onclick="aprobarSolicitud(${solicitud.id})">
                        Aprobar
                    </button>
                    <button class="btn btn-sm btn-outline-danger" ${pendiente ? "" : "disabled"} onclick="rechazarSolicitud(${solicitud.id})">
                        Rechazar
                    </button>
                </td>
            </tr>
        `;
    });

    if (!tbody.innerHTML) {
        tbody.innerHTML = `<tr><td colspan="5" class="text-muted">No hay peticiones pendientes recientes.</td></tr>`;
    }
}

async function cargarUsuarios() {
    usuariosRegistrados = await getJson("/api/admin/usuarios");
    renderUsuarios();
}

function renderUsuarios() {
    const tbody = document.getElementById("tablaUsuarios");
    const busqueda = normalizarTexto(document.getElementById("buscarUsuarios")?.value || "");
    tbody.innerHTML = "";

    usuariosRegistrados
        .filter((usuario) => {
            const nombre = `${usuario.nombre || ""} ${usuario.apellido || ""}`;
            const texto = normalizarTexto(`${nombre} ${usuario.correo || ""}`);
            return !busqueda || texto.includes(busqueda);
        })
        .forEach((usuario) => {
        tbody.innerHTML += `
            <tr>
                <td>${escapeHtml(`${usuario.nombre || ""} ${usuario.apellido || ""}`.trim())}</td>
                <td>${escapeHtml(usuario.correo || "")}</td>
                <td>${escapeHtml(usuario.telefono || "")}</td>
                <td>${rolBadge(usuario.rol || "COMPRADOR")}</td>
            </tr>
        `;
    });

    if (!tbody.innerHTML) {
        tbody.innerHTML = `<tr><td colspan="4" class="text-muted">No hay usuarios que coincidan con la busqueda.</td></tr>`;
    }
}

async function cargarProductos() {
    productosRegistrados = await getJson("/api/admin/productos");
    renderProductos();
}

function renderProductos() {
    const tbody = document.getElementById("tablaProductos");
    const busqueda = normalizarTexto(document.getElementById("buscarProductos")?.value || "");
    tbody.innerHTML = "";

    productosRegistrados
        .filter((producto) => {
            const texto = normalizarTexto(`${producto.nombreProducto || ""} ${producto.vendedor?.correo || ""} ${producto.categoria?.nombreCategoria || ""}`);
            return !busqueda || texto.includes(busqueda);
        })
        .forEach((producto) => {
        tbody.innerHTML += `
            <tr>
                <td>${escapeHtml(producto.nombreProducto || "")}</td>
                <td>${escapeHtml(producto.vendedor?.correo || "")}</td>
                <td>${money(producto.precio || 0)}</td>
                <td>${producto.stock ?? 0}</td>
                <td>${estadoBadge(producto.estado ? "ACTIVO" : "INACTIVO")}</td>
            </tr>
        `;
    });

    if (!tbody.innerHTML) {
        tbody.innerHTML = `<tr><td colspan="5" class="text-muted">No hay productos que coincidan con la busqueda.</td></tr>`;
    }
}

async function cargarPedidos() {
    pedidosRegistrados = await getJson("/api/admin/pedidos");
    renderPedidos();
}

function renderPedidos() {
    const tbody = document.getElementById("tablaPedidos");
    if (!tbody) {
        return;
    }

    const busqueda = normalizarTexto(document.getElementById("buscarPedidos")?.value || "");
    tbody.innerHTML = "";

    pedidosRegistrados
        .filter((pedido) => {
            const comprador = `${pedido.usuario?.nombre || ""} ${pedido.usuario?.apellido || ""} ${pedido.usuario?.correo || ""}`;
            const texto = normalizarTexto(`#${pedido.id} ${comprador} ${pedido.direccionEntrega || ""} ${pedido.estadoEnvio || ""}`);
            return !busqueda || texto.includes(busqueda);
        })
        .forEach((pedido) => {
            tbody.innerHTML += `
                <tr>
                    <td>#${pedido.id}</td>
                    <td>${escapeHtml(nombreUsuario(pedido.usuario))}</td>
                    <td class="text-truncate" style="max-width: 320px;">${escapeHtml(pedido.direccionEntrega || "Sin direccion")}</td>
                    <td>${money(pedido.total || 0)}</td>
                    <td>${estadoBadge(pedido.estadoEnvio || pedido.estado || "CREADO")} ${pedidoTieneDevolucion(pedido) ? estadoBadge("DEVOLUCION") : ""}</td>
                    <td>
                        <button class="btn btn-sm btn-outline-dark" type="button" onclick="verPedidoAdmin(${pedido.id})">
                            Ver datos
                        </button>
                    </td>
                </tr>
            `;
        });

    if (!tbody.innerHTML) {
        tbody.innerHTML = `<tr><td colspan="6" class="text-muted">No hay pedidos que coincidan con la busqueda.</td></tr>`;
    }
}

async function cargarDevolucionesAdmin() {
    const tbody = document.getElementById("tablaDevolucionesAdmin");
    if (!tbody) {
        return;
    }
    devolucionesRegistradas = await getJson("/api/devoluciones/admin");
    renderDevolucionesAdmin();
}

function renderDevolucionesAdmin() {
    const tbody = document.getElementById("tablaDevolucionesAdmin");
    if (!tbody) {
        return;
    }
    tbody.innerHTML = devolucionesRegistradas.map((devolucion) => {
        const detalle = devolucion.detallePedido || {};
        const producto = detalle.producto || {};
        const pedido = pedidosRegistrados.find((item) => (item.detalles || []).some((detallePedido) => Number(detallePedido.id) === Number(detalle.id)));
        return `
            <tr>
                <td>#${devolucion.id}<br><small class="text-muted">${devolucion.fechaSolicitud ? new Date(devolucion.fechaSolicitud).toLocaleString("es-CO") : ""}</small></td>
                <td>${pedido ? `#${pedido.id}` : "Pedido"}</td>
                <td>${escapeHtml(nombreUsuario(pedido?.usuario))}</td>
                <td>${escapeHtml(producto.nombreProducto || "Producto")} ${detalle.talla ? `<br><small class="text-muted">Talla ${escapeHtml(detalle.talla)}</small>` : ""}</td>
                <td>${escapeHtml(producto.vendedor?.correo || "")}</td>
                <td class="text-break" style="max-width: 240px;">${escapeHtml(devolucion.motivo || "")}</td>
                <td>${estadoBadge(devolucion.estado)}</td>
                <td>
                    <div class="d-flex gap-2 flex-wrap">
                        <select class="form-select form-select-sm" id="estadoDevolucionAdmin${devolucion.id}" style="width: 150px;" ${devolucionFinalizada(devolucion.estado) ? "disabled" : ""}>
                            ${opcionesEstadoDevolucion(devolucion.estado)}
                        </select>
                        <button class="btn btn-sm btn-outline-primary" type="button" onclick="actualizarDevolucionAdmin(${devolucion.id})" ${devolucionFinalizada(devolucion.estado) ? "disabled" : ""}>Actualizar</button>
                    </div>
                </td>
            </tr>
        `;
    }).join("") || `<tr><td colspan="8" class="text-muted">No hay solicitudes de devolucion registradas.</td></tr>`;
}

async function actualizarDevolucionAdmin(id) {
    const estado = document.getElementById(`estadoDevolucionAdmin${id}`)?.value;
    const response = await fetch(`/api/devoluciones/admin/${id}/estado`, {
        method: "PATCH",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify({estado})
    });
    if (!response.ok) {
        const data = await parseResponse(response);
        mostrarModalAdmin("No se pudo actualizar", data?.message || "No fue posible actualizar la devolucion.");
        return;
    }
    await cargarDevolucionesAdmin();
    await cargarPedidos();
}

async function actualizarEstadoPedidoAdmin(id, estadoEnvio) {
    const response = await fetch(`/api/admin/pedidos/${id}/estado-envio`, {
        method: "PATCH",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify({estadoEnvio})
    });

    if (!response.ok) {
        mostrarModalAdmin("No se pudo actualizar", "El estado del pedido no pudo cambiarse. Intenta de nuevo.");
        await cargarPedidos();
        return;
    }

    const actualizado = await response.json();
    pedidosRegistrados = pedidosRegistrados.map((pedido) => Number(pedido.id) === Number(id) ? actualizado : pedido);
    renderPedidos();
}

function verPedidoAdmin(id) {
    const pedido = pedidosRegistrados.find((item) => Number(item.id) === Number(id));
    if (!pedido) {
        return;
    }

    document.getElementById("modalDetallePedidoAdminTitulo").textContent = `Pedido #${pedido.id}`;
    document.getElementById("modalDetallePedidoAdminBody").innerHTML = renderDetallePedidoAdmin(pedido);
    bootstrap.Modal.getOrCreateInstance(document.getElementById("modalDetallePedidoAdmin")).show();
}

function renderDetallePedidoAdmin(pedido) {
    return `
        <div class="row g-3">
            <div class="col-md-6">
                <p class="mb-1"><strong>Comprador:</strong> ${escapeHtml(nombreUsuario(pedido.usuario))}</p>
                <p class="mb-1"><strong>Correo:</strong> ${escapeHtml(pedido.usuario?.correo || "")}</p>
                <p class="mb-1"><strong>Telefono:</strong> ${escapeHtml(pedido.usuario?.telefono || "")}</p>
            </div>
            <div class="col-md-6">
                <p class="mb-1"><strong>Estado:</strong> ${escapeHtml(labelEstado(pedido.estadoEnvio || ""))}</p>
                <p class="mb-1"><strong>Entrega:</strong> ${escapeHtml(labelEstado(pedido.tipoEntrega || ""))}</p>
                <p class="mb-1"><strong>Pago:</strong> ${escapeHtml(pedido.metodoPago || "")}</p>
            </div>
        </div>
        <p class="mt-3"><strong>Direccion:</strong> ${escapeHtml(pedido.direccionEntrega || "Sin direccion")}</p>
        <hr>
        ${(pedido.detalles || []).map((item) => `
            <div class="d-flex justify-content-between gap-3 mb-2">
                <div>
                    <strong>${escapeHtml(item.producto?.nombreProducto || "Producto")}</strong>
                    <span class="text-muted">x ${item.cantidad}</span>
                    <div class="small text-muted">Vendedor: ${escapeHtml(item.producto?.vendedor?.correo || "Sin vendedor")}</div>
                    ${item.devolucion ? `<div class="mt-1">${estadoBadge(item.devolucion.estado)} <span class="small text-muted">${escapeHtml(item.devolucion.motivo || "")}</span></div>` : ""}
                </div>
                <strong>${money(item.subtotal || 0)}</strong>
            </div>
        `).join("")}
        <hr>
        <div class="d-flex justify-content-between"><span>Subtotal</span><strong>${money(pedido.subtotalProductos || 0)}</strong></div>
        <div class="d-flex justify-content-between"><span>Envio</span><strong>${money(pedido.costoEnvio || 0)}</strong></div>
        <div class="d-flex justify-content-between fs-5"><span>Total</span><strong>${money(pedido.total || 0)}</strong></div>
    `;
}

async function cargarBanners() {
    bannersRegistrados = await getJson("/api/admin/banners");
    renderBanners();
}

function renderBanners() {
    const tbody = document.getElementById("tablaBanners");
    const busqueda = normalizarTexto(document.getElementById("buscarBanners")?.value || "");
    tbody.innerHTML = "";

    const bannersFiltrados = bannersRegistrados.filter((banner) => {
        const texto = normalizarTexto(`${banner.titulo || ""} ${banner.imagenUrl || ""} ${banner.enlace || ""}`);
        return !busqueda || texto.includes(busqueda);
    });

    bannersFiltrados.forEach((banner) => {
        tbody.innerHTML += `
            <tr>
                <td>${escapeHtml(banner.titulo || "")}</td>
                <td class="text-truncate" style="max-width: 360px;">${escapeHtml(banner.imagenUrl || "")}</td>
                <td class="text-truncate" style="max-width: 240px;">${escapeHtml(banner.enlace || "/")}</td>
                <td>${escapeHtml(banner.textoBoton || "Comprar ahora")}</td>
                <td>${estadoBadge(banner.activo ? "ACTIVO" : "INACTIVO")}</td>
                <td class="banner-actions">
                    <button class="btn btn-sm btn-outline-dark" type="button" onclick="editarBanner(${banner.id})">
                        <i class="bi bi-pencil-square"></i>
                        Editar
                    </button>
                    <button class="btn btn-sm btn-outline-danger" type="button" onclick="eliminarBanner(${banner.id})">
                        <i class="bi bi-trash"></i>
                        Borrar
                    </button>
                </td>
            </tr>
        `;
    });

    if (!tbody.innerHTML) {
        tbody.innerHTML = `<tr><td colspan="6" class="text-muted">No hay imagenes que coincidan con la busqueda.</td></tr>`;
    }

    renderPreviewBanners();
}

function renderPreviewBanners() {
    const inner = document.getElementById("adminCarouselInner");
    const preview = document.getElementById("adminCarouselPreview");
    if (!inner || !preview) {
        return;
    }

    const activos = bannersRegistrados.filter((banner) => banner.activo && banner.imagenUrl);
    preview.classList.toggle("is-empty", !activos.length);

    if (!activos.length) {
        inner.innerHTML = `
            <div class="carousel-item active">
                <div class="admin-preview-empty">Agrega una imagen para ver la vista previa del inicio.</div>
            </div>
        `;
        return;
    }

    inner.innerHTML = activos.map((banner, index) => `
        <div class="carousel-item ${index === 0 ? "active" : ""}">
            <div class="admin-preview-slide" style="background-image: url('${escapeAttribute(banner.imagenUrl)}');">
                <div class="admin-preview-content">
                    <h3>${escapeHtml(banner.titulo || "Sin titulo")}</h3>
                    <a class="btn btn-light btn-sm" href="${escapeAttribute(banner.enlace || "#")}" onclick="event.preventDefault();">
                        ${escapeHtml(banner.textoBoton || "Comprar ahora")}
                    </a>
                </div>
            </div>
        </div>
    `).join("");

    preview.querySelectorAll(".carousel-control-prev, .carousel-control-next").forEach((button) => {
        button.classList.toggle("d-none", activos.length < 2);
    });
}

async function aprobarSolicitud(id) {
    await fetch(`/api/solicitudes-vendedor/${id}/aprobar`, {method: "PATCH"});
    await cargarSolicitudes();
    await cargarUsuarios();
}

async function rechazarSolicitud(id) {
    await fetch(`/api/solicitudes-vendedor/${id}/rechazar`, {
        method: "PATCH",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify({observacion: "Solicitud rechazada por administracion."})
    });
    await cargarSolicitudes();
}

async function guardarBanner(event) {
    event.preventDefault();
    const bannerId = document.getElementById("bannerId").value;
    const bannerActual = bannerId
        ? bannersRegistrados.find((item) => Number(item.id) === Number(bannerId))
        : null;
    const archivo = document.getElementById("bannerArchivo").files[0];
    let imagenUrl = document.getElementById("bannerImagen").value.trim() || bannerActual?.imagenUrl || "";

    if (archivo) {
        const formData = new FormData();
        formData.append("archivo", archivo);

        const uploadResponse = await fetch("/api/admin/uploads", {
            method: "POST",
            body: formData
        });

        if (!uploadResponse.ok) {
            mostrarModalAdmin("No se pudo subir la imagen", "Revisa que el archivo sea una imagen valida e intenta nuevamente.");
            return;
        }

        imagenUrl = (await uploadResponse.json()).imagenUrl;
    }

    const payload = {
        titulo: document.getElementById("bannerTitulo").value.trim(),
        imagenUrl,
        enlace: document.getElementById("bannerEnlace").value.trim() || "/",
        textoBoton: document.getElementById("bannerTextoBoton").value.trim() || "Comprar ahora",
        activo: document.getElementById("bannerActivo").checked
    };

    if (!payload.imagenUrl) {
        mostrarModalAdmin("Falta la imagen", "Selecciona una imagen o pega una URL para poder guardarla.");
        return;
    }

    const response = await fetch(bannerId ? `/api/admin/banners/${bannerId}` : "/api/admin/banners", {
        method: bannerId ? "PUT" : "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify(payload)
    });

    if (!response.ok) {
        mostrarModalAdmin("No se pudo guardar", "No fue posible guardar la imagen. Revisa los datos e intenta de nuevo.");
        return;
    }

    limpiarFormularioBanner();
    await cargarBanners();
}

function editarBanner(id) {
    const banner = bannersRegistrados.find((item) => Number(item.id) === Number(id));
    if (!banner) {
        return;
    }

    document.getElementById("bannerId").value = banner.id;
    document.getElementById("bannerTitulo").value = banner.titulo || "";
    document.getElementById("bannerImagen").value = banner.imagenUrl || "";
    document.getElementById("bannerArchivo").value = "";
    document.getElementById("bannerEnlace").value = banner.enlace || "";
    document.getElementById("bannerTextoBoton").value = banner.textoBoton || "Comprar ahora";
    document.getElementById("bannerActivo").checked = banner.activo !== false;
    document.getElementById("bannerSubmitText").textContent = "Guardar";
    document.getElementById("cancelarEdicionBanner").classList.remove("d-none");
    document.getElementById("bannerTitulo").focus();
}

function limpiarFormularioBanner() {
    document.getElementById("formBanner")?.reset();
    document.getElementById("bannerId").value = "";
    document.getElementById("bannerActivo").checked = true;
    document.getElementById("bannerSubmitText").textContent = "Agregar";
    document.getElementById("cancelarEdicionBanner").classList.add("d-none");
}

async function eliminarBanner(id) {
    if (!confirm("Quieres borrar esta imagen del inicio?")) {
        return;
    }

    const response = await fetch(`/api/admin/banners/${id}`, {method: "DELETE"});
    if (!response.ok) {
        mostrarModalAdmin("No se pudo borrar", "No fue posible borrar la imagen seleccionada.");
        return;
    }

    await cargarBanners();
}

function mostrarModalAdmin(titulo, texto) {
    document.getElementById("modalMensajeAdminTitulo").textContent = titulo;
    document.getElementById("modalMensajeAdminTexto").textContent = texto;
    bootstrap.Modal.getOrCreateInstance(document.getElementById("modalMensajeAdmin")).show();
}

async function getJson(url) {
    const response = await fetch(url);
    if (!response.ok) {
        throw new Error(`Error consultando ${url}`);
    }
    return response.json();
}

function estadoBadge(estado) {
    const value = escapeHtml(estado || "");
    const color = value === "APROBADA" || value === "ACTIVO" || value === "ADMIN" ? "success"
        : value === "PENDIENTE" || value === "SOLICITADA" || value === "DEVOLUCION" ? "warning"
            : value === "RECHAZADA" || value === "INACTIVO" ? "danger"
                : value === "RECIBIDA" ? "info"
                : "secondary";
    return `<span class="badge text-bg-${color} badge-state">${value}</span>`;
}

function pedidoTieneDevolucion(pedido) {
    return (pedido.detalles || []).some((item) => Boolean(item.devolucion));
}

function opcionesEstadoDevolucion(actual) {
    return estadosPermitidosDevolucion(actual).map((estado) => `
        <option value="${estado}" ${actual === estado ? "selected" : ""}>${labelEstado(estado)}</option>
    `).join("");
}

function estadosPermitidosDevolucion(actual) {
    const value = String(actual || "SOLICITADA").toUpperCase();
    if (value === "SOLICITADA") {
        return ["SOLICITADA", "APROBADA", "RECHAZADA"];
    }
    if (value === "APROBADA") {
        return ["APROBADA", "RECIBIDA"];
    }
    return [value];
}

function devolucionFinalizada(estado) {
    return ["RECHAZADA", "RECIBIDA"].includes(String(estado || "").toUpperCase());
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

function rolBadge(rol) {
    const value = escapeHtml((rol || "COMPRADOR").replace("ROLE_", "").toUpperCase());
    const className = value === "VENDEDOR" ? "badge-role seller"
        : value === "COMPRADOR" ? "badge-role buyer"
            : value === "ADMIN" || value === "ADMINISTRADOR" ? "badge-role admin"
                : "badge-role";
    return `<span class="${className}">${value}</span>`;
}

function normalizarTexto(value) {
    return String(value || "")
        .normalize("NFD")
        .replace(/[\u0300-\u036f]/g, "")
        .toLowerCase()
        .trim();
}

function money(value) {
    return Number(value || 0).toLocaleString("es-CO", {
        style: "currency",
        currency: "COP",
        maximumFractionDigits: 0
    });
}

function opcionesEstadoEnvio(actual) {
    return ["PREPARANDO", "EN_CAMINO", "ENTREGADO"].map((estado) => `
        <option value="${estado}" ${actual === estado ? "selected" : ""}>${labelEstado(estado)}</option>
    `).join("");
}

function labelEstado(value) {
    return String(value || "")
        .replaceAll("_", " ")
        .toLowerCase()
        .replace(/\b\w/g, (letter) => letter.toUpperCase());
}

function nombreUsuario(usuario) {
    const nombre = `${usuario?.nombre || ""} ${usuario?.apellido || ""}`.trim();
    return nombre || usuario?.correo || "Sin usuario";
}

function escapeHtml(value) {
    return String(value)
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}

function escapeAttribute(value) {
    return escapeHtml(value).replaceAll("`", "&#096;");
}
