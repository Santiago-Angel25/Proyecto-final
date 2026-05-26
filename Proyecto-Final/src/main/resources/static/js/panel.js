let productos = [];
let pedidosVendedor = [];
let devolucionesVendedor = [];
let productoPendienteEliminar = null;
let usuarioActual = null;
let productoEditando = null;
let tallasProducto = [];
let modoTallaAnterior = "";
const precioMinimoProducto = 1000;
const precioMaximoProducto = 2000000;

const tiposPorCategoria = {
  HOMBRE: ["CAMISETAS", "SUDADERAS", "SHORTS", "PANTALONES", "CAMISETAS_EQUIPOS", "ESQUELETOS", "LICRAS", "CALZADO", "BOLSOS", "BOTELLAS", "GUANTES", "MEDIAS", "BANDAS_MUNEQUERAS", "GORRA"],
  MUJER: ["CAMISETAS", "LEGGINGS", "SUDADERAS", "SHORTS", "FALDAS", "VESTIDOS", "TOPS", "CAMISETAS_EQUIPOS", "CALZADO", "BOLSOS", "BOTELLAS", "GUANTES", "MEDIAS", "BANDAS_MUNEQUERAS", "GORRA"],
  NINOS: ["CAMISETAS", "SUDADERAS", "PANTALONES", "SHORTS", "CONJUNTOS_DEPORTIVOS", "UNIFORMES", "TENIS", "ESCOLARES", "DEPORTIVOS", "FUTBOL", "SANDALIAS", "MOCHILAS", "GORRAS", "MEDIAS", "BOTELLAS", "LONCHERAS"],
  CALZADO: ["TENIS", "RUNNING", "BALONCESTO", "GYM", "FUTBOL", "CASUAL", "SANDALIAS"],
  DEPORTE: ["GUAYOS", "ROPA_DEPORTIVA", "GUANTES", "BOTELLAS", "MEDIAS"],
  OUTLET: ["CALZADO", "CAMISETAS", "LEGGINGS", "SUDADERAS", "SHORTS", "ACCESORIOS"]
};

const tallasCalzado = ["28", "30", "32", "34", "36", "38", "40", "42", "44"];
const tallasRopa = ["XS", "S", "M", "L", "XL"];
const tiposConTallaRopa = [
  "CAMISETAS", "SUDADERAS", "SHORTS", "PANTALONES", "CAMISETAS_EQUIPOS", "ESQUELETOS",
  "LICRAS", "LEGGINGS", "FALDAS", "VESTIDOS", "TOPS", "CONJUNTOS_DEPORTIVOS",
  "UNIFORMES", "ROPA_DEPORTIVA"
];
const tiposConTallaCalzado = [
  "CALZADO", "TENIS", "RUNNING", "BALONCESTO", "GYM", "FUTBOL", "CASUAL",
  "SANDALIAS", "GUAYOS", "ESCOLARES", "DEPORTIVOS"
];

async function agregarProducto() {
  const archivosImagenes = document.getElementById("archivoImagenProducto").files;
  let imagenUrl = document.getElementById("imagenProducto").value.trim();
  let imagenesUrl = [];

  if (productoEditando && archivosImagenes.length === 0) {
    imagenUrl = productoEditando.imagenUrl;
    imagenesUrl = productoEditando.imagenesUrl ? productoEditando.imagenesUrl.split(",") : [];
  }

  if (archivosImagenes.length > 0) {
    imagenesUrl = [];
    for (let i = 0; i < archivosImagenes.length; i++) {
      const formData = new FormData();
      formData.append("archivo", archivosImagenes[i]);

      const uploadResponse = await fetch("/api/productos/imagenes", {
        method: "POST",
        body: formData
      });

      if (!uploadResponse.ok) {
        const data = await parseResponse(uploadResponse);
        mostrarModalVendedor("No se pudo subir", data?.message || "No fue posible subir la imagen " + (i + 1));
        return;
      }

      const url = (await uploadResponse.json()).imagenUrl;
      imagenesUrl.push(url);
      if (i === 0 && !imagenUrl) {
        imagenUrl = url;
      }
    }
  }

  const producto = {
    nombreProducto: document.getElementById("nombreProducto").value.trim(),
    precio: Number(document.getElementById("precioProducto").value),
    stock: productoUsaTallas() ? calcularStockTotalTallas() : Number(document.getElementById("stockProducto").value),
    categoria: armarCategoriaProducto(),
    imagenUrl,
    imagenesUrl: imagenesUrl.join(","),
    descripcion: document.getElementById("descripcionProducto").value.trim(),
    tecnologia: document.getElementById("tecnologiaProducto")?.value.trim() || "",
    tallasStock: productoUsaTallas() ? tallasProducto : []
  };

  const faltantes = validarProducto(producto);
  if (faltantes.length) {
    mostrarModalVendedor("Faltan datos del producto", `Completa: ${faltantes.join(", ")}.`);
    return;
  }

  if (productoUsaTallas() && (!tallasProducto.length || producto.stock <= 0)) {
    mostrarModalVendedor("Faltan tallas", "Agrega al menos una talla con stock disponible.");
    return;
  }

  if (!productoUsaTallas() && producto.stock <= 0) {
    mostrarModalVendedor("Falta stock", "Coloca el stock disponible del producto.");
    return;
  }

  if (producto.precio < 1000) {
    mostrarModalVendedor("Precio invalido", "El precio minimo es $1.000.");
    return;
  }

  const url = productoEditando ? `/api/productos/${productoEditando.id}` : "/api/productos";
  const method = productoEditando ? "PUT" : "POST";

  const response = await fetch(url, {
    method,
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify(producto)
  });

  if (!response.ok) {
    const data = await parseResponse(response);
    mostrarModalVendedor("No se pudo guardar", data?.message || "No fue posible guardar el producto.");
    return;
  }

  limpiarFormulario();
  await cargarProductos();
  cambiarVistaVendedor("productos");
}

function mostrarProductos() {
  const contenedor = document.getElementById("listaProductos");
  if (!contenedor) {
    return;
  }

  contenedor.innerHTML = "";

  contenedor.innerHTML = productos.map(producto => {
    const imagen = escapeHtml(producto.imagenUrl || "https://via.placeholder.com/600x450?text=Producto");
    const nombre = escapeHtml(producto.nombreProducto);
    const categoria = escapeHtml(producto.categoria?.nombreCategoria || "Sin categoria");
    const descripcion = escapeHtml(producto.descripcion || "");
    const tallas = Array.isArray(producto.tallasStock) ? producto.tallasStock : [];
    const asignado = Boolean(producto.vendedor?.id);
    return `
      <article class="seller-product-card">
        <img src="${imagen}" alt="${nombre}">
        <div class="seller-product-body">
          <small class="text-muted fw-bold">${categoria}</small>
          <h3 class="h5 mb-0">${nombre}</h3>
          <strong>${money(producto.precio)}</strong>
          <span class="text-muted">Stock: ${producto.stock}</span>
          ${tallas.length ? `<div class="seller-size-summary">${tallas.map((item) => `<span>${escapeHtml(item.talla)}: ${Number(item.stock || 0)}</span>`).join("")}</div>` : ""}
          <p class="mb-1">${descripcion}</p>
          <div class="seller-product-actions">
            <a class="btn btn-sm btn-outline-dark" href="/producto/${producto.id}"><i class="bi bi-eye"></i> Ver</a>
            <button class="btn btn-sm btn-outline-success" type="button" onclick="editarProducto(${producto.id})"><i class="bi bi-pencil"></i> Editar</button>
            <button class="btn btn-sm btn-outline-primary" type="button" onclick="verResenasProducto(${producto.id})"><i class="bi bi-star"></i> Resenas</button>
            <button class="btn btn-sm btn-danger" type="button" onclick="pedirConfirmacionEliminar(${producto.id}, '${nombre.replaceAll("'", "&#039;")}', ${asignado})"><i class="bi bi-trash"></i> Eliminar</button>
          </div>
        </div>
      </article>
    `;
  }).join("") || `<div class="seller-card p-4 text-muted">Todavia no tienes productos publicados.</div>`;
}

function pedirConfirmacionEliminar(id, nombre, asignado) {
  if (!asignado) {
    mostrarModalVendedor("No puedes quitarlo", "Solo puedes quitar productos asignados a tu vendedor.");
    return;
  }

  productoPendienteEliminar = id;
  document.getElementById("textoConfirmarEliminar").textContent = `Vas a quitar "${decodeHtml(nombre)}" del catalogo.`;
  bootstrap.Modal.getOrCreateInstance(document.getElementById("modalConfirmarEliminar")).show();
}

async function eliminarProducto(id) {
  const response = await fetch(`/api/productos/${id}`, {
    method: "DELETE"
  });

  if (!response.ok) {
    const data = await parseResponse(response);
    mostrarModalVendedor("No se pudo eliminar", data?.message || "No fue posible eliminar el producto.");
    return;
  }

  await cargarProductos();
}

function limpiarFormulario() {
  document.getElementById("nombreProducto").value = "";
  setPrecioProducto(precioMinimoProducto);
  document.getElementById("stockProducto").value = "";
  document.getElementById("stockProducto").readOnly = false;
  document.getElementById("categoriaProducto").value = "";
  document.getElementById("grupoCategoriaProducto").value = "";
  document.getElementById("tipoProducto").innerHTML = `<option value="">Tipo de producto</option>`;
  document.getElementById("actividadProducto").value = "";
  document.getElementById("imagenProducto").value = "";
  document.getElementById("archivoImagenProducto").value = "";
  document.getElementById("descripcionProducto").value = "";
  document.getElementById("tecnologiaProducto").value = "";
  document.getElementById("vistaPreviewImagenes").innerHTML = "";
  tallasProducto = [];
  renderTallasProducto();
  actualizarOpcionesTalla();
  actualizarPreviewProducto();
  productoEditando = null;
  document.querySelector("#view-nuevo h2").textContent = "Guardar producto";
}

function editarProducto(id) {
  const producto = productos.find(p => p.id === id);
  if (!producto) return;

  productoEditando = producto;

  document.getElementById("nombreProducto").value = producto.nombreProducto;
  setPrecioProducto(producto.precio);
  document.getElementById("stockProducto").value = producto.stock;
  document.getElementById("descripcionProducto").value = producto.descripcion;
  document.getElementById("tecnologiaProducto").value = producto.tecnologia || "";
  document.getElementById("imagenProducto").value = producto.imagenUrl || "";
  tallasProducto = Array.isArray(producto.tallasStock)
    ? producto.tallasStock.map((item) => ({talla: item.talla, stock: Number(item.stock || 0)}))
    : [];

  if (producto.categoria?.nombreCategoria) {
    const partes = producto.categoria.nombreCategoria.split(" ");
    if (partes.length > 0) {
      document.getElementById("grupoCategoriaProducto").value = partes[0];
      cargarTiposProducto();
      if (partes.length > 1) {
        setTimeout(() => {
          document.getElementById("tipoProducto").value = partes[1];
          if (partes.length > 2) {
            document.getElementById("actividadProducto").value = partes[2];
          }
          modoTallaAnterior = tipoTallaProducto();
          sincronizarCategoriaProducto();
        }, 100);
      }
    }
  }

  cambiarVistaVendedor("nuevo");
  renderTallasProducto();
  actualizarPreviewProducto();
  document.querySelector("#view-nuevo h2").textContent = "Editar producto";
}

function mostrarVistaPreviewImagenes() {
  const archivos = document.getElementById("archivoImagenProducto").files;
  const contenedor = document.getElementById("vistaPreviewImagenes");
  const galeria = document.getElementById("previewProductoImagenes");
  contenedor.innerHTML = "";
  if (galeria) {
    galeria.innerHTML = "";
    galeria.className = `preview-gallery preview-count-${Math.min(archivos.length || 1, 4)}`;
  }

  if (archivos.length === 0) {
    actualizarPreviewProducto();
    return;
  }

  Array.from(archivos).forEach((archivo, index) => {
    const reader = new FileReader();
    reader.onload = (e) => {
      const div = document.createElement("div");
      div.className = "image-preview-item";
      div.innerHTML = `
        <img src="${e.target.result}" alt="Preview ${index + 1}">
        <span class="preview-badge">${index + 1}</span>
      `;
      contenedor.appendChild(div);
      if (galeria) {
        const preview = document.createElement("img");
        preview.src = e.target.result;
        preview.alt = `Imagen ${index + 1}`;
        galeria.appendChild(preview);
      }
    };
    reader.readAsDataURL(archivo);
  });
  actualizarPreviewProducto();
}

async function cargarProductos() {
  const response = await fetch("/api/productos/mis-productos");

  if (!response.ok) {
    const data = await parseResponse(response);
    mostrarModalVendedor("No se pudo cargar", data?.message || "No fue posible cargar tus productos.");
    return;
  }

  productos = await response.json();
  mostrarProductos();
  actualizarResumenVendedor();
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

function validarProducto(producto) {
  const faltantes = [];
  if (!producto.nombreProducto) faltantes.push("nombre");
  if (!Number.isFinite(producto.precio) || producto.precio < precioMinimoProducto) faltantes.push("precio minimo $1.000");
  if (!producto.categoria) faltantes.push("categoria");
  if (!producto.descripcion) faltantes.push("descripcion");
  if (productoUsaTallas()) {
    if (!tallasProducto.length) faltantes.push("tallas");
    if (calcularStockTotalTallas() <= 0) faltantes.push("stock por talla");
  } else if (!Number.isFinite(producto.stock) || producto.stock <= 0) {
    faltantes.push("stock");
  }
  return faltantes;
}

async function cargarPedidosVendedor() {
  const response = await fetch("/api/pedidos/vendedor");
  const tbody = document.getElementById("tablaPedidosVendedor");
  if (!tbody) {
    return;
  }

  if (!response.ok) {
    tbody.innerHTML = `<tr><td colspan="5" class="text-muted">No fue posible cargar pedidos.</td></tr>`;
    return;
  }

  pedidosVendedor = await response.json();
  const busqueda = normalizar(document.getElementById("buscarPedidosVendedor")?.value || "");
  const visibles = pedidosVendedor.filter((pedido) => {
    const texto = normalizar([
      pedido.id,
      pedido.usuario?.nombre,
      pedido.usuario?.apellido,
      pedido.usuario?.correo,
      ...(pedido.detalles || []).map((item) => item.producto?.nombreProducto)
    ].join(" "));
    return !busqueda || texto.includes(busqueda);
  });

  tbody.innerHTML = visibles.map((pedido, index) => `
    <tr>
      <td>#${pedido.id}</td>
      <td>${escapeHtml(`${pedido.usuario?.nombre || ""} ${pedido.usuario?.apellido || ""}`.trim() || pedido.usuario?.correo || "")}</td>
      <td>${money(pedido.total)}</td>
      <td>
        <select class="form-select form-select-sm" id="estadoPedidoVendedor${pedido.id}" ${pedido.estadoEnvio === "ENTREGADO" ? "disabled" : ""}>
          ${estadosPermitidosVendedor(pedido.estadoEnvio).map((estado) => `
            <option value="${estado}" ${pedido.estadoEnvio === estado ? "selected" : ""}>${labelEstado(estado)}</option>
          `).join("")}
        </select>
      </td>
      <td>
        <button class="btn btn-sm btn-outline-primary" type="button" onclick="actualizarEstadoPedidoVendedor(${pedido.id})" ${pedido.estadoEnvio === "ENTREGADO" ? "disabled" : ""}><i class="bi bi-arrow-clockwise"></i> Actualizar</button>
        <button class="btn btn-sm btn-outline-dark" type="button" onclick="verPedidoVendedorPorId(${pedido.id})">Ver datos</button>
      </td>
    </tr>
  `).join("") || `<tr><td colspan="5" class="text-muted">Todavia no tienes pedidos.</td></tr>`;
  actualizarResumenVendedor();
}

async function cargarDevolucionesVendedor() {
  const tbody = document.getElementById("tablaDevolucionesVendedor");
  if (!tbody) {
    return;
  }
  const response = await fetch("/api/devoluciones/vendedor");
  if (!response.ok) {
    tbody.innerHTML = `<tr><td colspan="7" class="text-muted">No fue posible cargar devoluciones.</td></tr>`;
    return;
  }
  devolucionesVendedor = await response.json();
  tbody.innerHTML = devolucionesVendedor.map((devolucion) => {
    const detalle = devolucion.detallePedido || {};
    const producto = detalle.producto || {};
    const pedido = pedidosVendedor.find((item) => (item.detalles || []).some((detallePedido) => Number(detallePedido.id) === Number(detalle.id)));
    return `
      <tr>
        <td>#${devolucion.id}<br><small class="text-muted">${devolucion.fechaSolicitud ? new Date(devolucion.fechaSolicitud).toLocaleString("es-CO") : ""}</small></td>
        <td>${pedido ? `#${pedido.id}` : "Pedido"}</td>
        <td>${escapeHtml(producto.nombreProducto || "Producto")} ${detalle.talla ? `<br><small class="text-muted">Talla ${escapeHtml(detalle.talla)}</small>` : ""}</td>
        <td>${escapeHtml(nombreCompradorPedido(pedido))}</td>
        <td class="text-break" style="max-width: 260px;">${escapeHtml(devolucion.motivo || "")}</td>
        <td>${estadoDevolucionBadge(devolucion.estado)}</td>
        <td>
          <div class="d-flex gap-2 flex-wrap">
            <select class="form-select form-select-sm" id="estadoDevolucionVendedor${devolucion.id}" style="width: 150px;" ${devolucionFinalizada(devolucion.estado) ? "disabled" : ""}>
              ${opcionesEstadoDevolucion(devolucion.estado)}
            </select>
            <button class="btn btn-sm btn-outline-primary" type="button" onclick="actualizarDevolucionVendedor(${devolucion.id})" ${devolucionFinalizada(devolucion.estado) ? "disabled" : ""}>Actualizar</button>
          </div>
        </td>
      </tr>
    `;
  }).join("") || `<tr><td colspan="7" class="text-muted">Todavia no tienes solicitudes de devolucion.</td></tr>`;
}

async function actualizarDevolucionVendedor(id) {
  const estado = document.getElementById(`estadoDevolucionVendedor${id}`)?.value;
  if (!estado) {
    mostrarModalVendedor("Falta estado", "Selecciona el estado de la devolucion.");
    return;
  }
  const response = await fetch(`/api/devoluciones/vendedor/${id}/estado`, {
    method: "PATCH",
    headers: {"Content-Type": "application/json"},
    body: JSON.stringify({estado})
  });
  if (!response.ok) {
    const data = await parseResponse(response);
    mostrarModalVendedor("No se pudo actualizar", data?.message || "No fue posible actualizar la devolucion.");
    return;
  }
  await cargarDevolucionesVendedor();
}

function nombreCompradorPedido(pedido) {
  return pedido ? `${pedido.usuario?.nombre || ""} ${pedido.usuario?.apellido || ""}`.trim() || pedido.usuario?.correo || "" : "";
}

function opcionesEstadoDevolucion(actual) {
  const estados = estadosPermitidosDevolucion(actual);
  return estados.map((estado) => `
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

function estadoDevolucionBadge(estado) {
  const value = String(estado || "SOLICITADA").toUpperCase();
  const color = value === "APROBADA" || value === "RECIBIDA" ? "success"
    : value === "RECHAZADA" ? "danger"
      : "warning";
  return `<span class="badge text-bg-${color}">${escapeHtml(labelEstado(value))}</span>`;
}

function estadosPermitidosVendedor(estadoActual) {
  const estados = ["PREPARANDO", "EN_CAMINO", "ENTREGADO"];
  const indice = Math.max(0, estados.indexOf(estadoActual || "PREPARANDO"));
  return estados.slice(indice);
}

async function actualizarEstadoPedidoVendedor(id) {
  const estadoEnvio = document.getElementById(`estadoPedidoVendedor${id}`)?.value;
  if (!estadoEnvio) {
    mostrarModalVendedor("Falta estado", "Selecciona el estado del pedido.");
    return;
  }

  const response = await fetch(`/api/pedidos/vendedor/${id}/estado-envio`, {
    method: "PATCH",
    headers: {"Content-Type": "application/json"},
    body: JSON.stringify({estadoEnvio})
  });

  if (!response.ok) {
    mostrarModalVendedor("No se pudo actualizar", "No fue posible actualizar el estado.");
    await cargarPedidosVendedor();
    return;
  }
  mostrarModalVendedor("Estado actualizado", "El comprador vera el nuevo seguimiento del pedido.");
  await cargarPedidosVendedor();
}

function verPedidoVendedor(index) {
  const pedido = pedidosVendedor[index];
  document.getElementById("modalPedidoVendedorTitulo").textContent = `Pedido #${pedido.id}`;
  document.getElementById("modalPedidoVendedorBody").innerHTML = renderDetallePedido(pedido);
  bootstrap.Modal.getOrCreateInstance(document.getElementById("modalPedidoVendedor")).show();
}

function verPedidoVendedorPorId(id) {
  const index = pedidosVendedor.findIndex((pedido) => Number(pedido.id) === Number(id));
  if (index >= 0) {
    verPedidoVendedor(index);
  }
}

async function verResenasProducto(productoId) {
  const producto = productos.find((item) => Number(item.id) === Number(productoId));
  document.getElementById("modalResenasTitulo").textContent = `Resenas: ${producto?.nombreProducto || "Producto"}`;
  const body = document.getElementById("modalResenasBody");
  body.innerHTML = `<p class="text-muted">Cargando resenas...</p>`;
  bootstrap.Modal.getOrCreateInstance(document.getElementById("modalResenasProducto")).show();

  const response = await fetch(`/api/comentarios/producto/${productoId}`);
  const resenas = response.ok ? await response.json() : [];
  body.innerHTML = resenas.length ? resenas.map((resena) => `
    <article class="review-item">
      <div class="d-flex justify-content-between gap-3">
        <strong>${escapeHtml(`${resena.usuario?.nombre || ""} ${resena.usuario?.apellido || ""}`.trim() || "Comprador")}</strong>
        <span class="review-stars">${"★".repeat(Number(resena.calificacion || 0))}${"☆".repeat(5 - Number(resena.calificacion || 0))}</span>
      </div>
      <p class="mb-1">${escapeHtml(resena.comentario || "")}</p>
      <small class="text-muted">${resena.fechaComentario ? new Date(resena.fechaComentario).toLocaleString("es-CO") : ""}</small>
    </article>
  `).join("") : `<p class="text-muted mb-0">Este producto todavia no tiene resenas.</p>`;
}

function renderDetallePedido(pedido) {
  return `
    <p><strong>Comprador:</strong> ${escapeHtml(`${pedido.usuario?.nombre || ""} ${pedido.usuario?.apellido || ""}`.trim())}</p>
    <p><strong>Correo:</strong> ${escapeHtml(pedido.usuario?.correo || "")}</p>
    <p><strong>Telefono:</strong> ${escapeHtml(pedido.usuario?.telefono || "")}</p>
    <p><strong>Direccion:</strong> ${escapeHtml(pedido.direccionEntrega || "Sin direccion")}</p>
    <p><strong>Metodo de pago:</strong> ${escapeHtml(pedido.metodoPago || "")}</p>
    <p><strong>Estado envio:</strong> ${escapeHtml(labelEstado(pedido.estadoEnvio || ""))}</p>
    <hr>
    ${(pedido.detalles || []).map((item) => `
      <div class="d-flex justify-content-between gap-3 mb-2">
        <span>${escapeHtml(item.producto?.nombreProducto || "Producto")} x ${item.cantidad}
          ${item.devolucion ? `<br>${estadoDevolucionBadge(item.devolucion.estado)} <small class="text-muted">${escapeHtml(item.devolucion.motivo || "")}</small>` : ""}
        </span>
        <strong>${money(item.subtotal)}</strong>
      </div>
    `).join("")}
    <hr>
    <div class="d-flex justify-content-between"><span>Envio</span><strong>${money(pedido.costoEnvio || 0)}</strong></div>
    <div class="d-flex justify-content-between fs-5"><span>Total</span><strong>${money(pedido.total)}</strong></div>
  `;
}

function labelEstado(value) {
  return String(value || "")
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

function cambiarVistaVendedor(view) {
  document.querySelectorAll(".seller-view").forEach((section) => section.classList.toggle("active", section.id === `view-${view}`));
  document.querySelectorAll("[data-seller-view]").forEach((button) => button.classList.toggle("active", button.dataset.sellerView === view));
  const title = view === "ventas" ? "Ventas" : view === "productos" ? "Productos" : view === "devoluciones" ? "Devoluciones" : view === "configuracion" ? "Configuracion" : "Guardar producto";
  document.querySelector(".seller-topbar h1").textContent = title;
}

function cargarTiposProducto() {
  const grupo = document.getElementById("grupoCategoriaProducto").value;
  const tipo = document.getElementById("tipoProducto");
  tipo.innerHTML = `<option value="">Tipo de producto</option>${(tiposPorCategoria[grupo] || []).map((opcion) => `
    <option value="${opcion}">${labelEstado(opcion)}</option>
  `).join("")}`;
  sincronizarCategoriaProducto();
  actualizarOpcionesTalla();
  actualizarPreviewProducto();
}

function sincronizarCategoriaProducto() {
  document.getElementById("categoriaProducto").value = armarCategoriaProducto();
  actualizarOpcionesTalla();
  actualizarPreviewProducto();
}

function armarCategoriaProducto() {
  return [
    document.getElementById("grupoCategoriaProducto")?.value,
    document.getElementById("tipoProducto")?.value,
    document.getElementById("actividadProducto")?.value
  ].filter(Boolean).join(" ");
}

function esCategoriaCalzado() {
  return tipoTallaProducto() === "CALZADO";
}

function tipoTallaProducto() {
  const grupo = normalizar(document.getElementById("grupoCategoriaProducto")?.value || "");
  const tipo = normalizar(document.getElementById("tipoProducto")?.value || "");

  if (!tipo) {
    return "";
  }

  if (grupo === "CALZADO" || tiposConTallaCalzado.includes(tipo)) {
    return "CALZADO";
  }

  if (tiposConTallaRopa.includes(tipo)) {
    return "ROPA";
  }

  return "SIN_TALLA";
}

function productoUsaTallas() {
  return ["CALZADO", "ROPA"].includes(tipoTallaProducto());
}

function opcionesTallaActuales() {
  return esCategoriaCalzado() ? tallasCalzado : tallasRopa;
}

function actualizarOpcionesTalla() {
  const select = document.getElementById("tallaProducto");
  const panel = document.getElementById("panelTallasProducto");
  const stockInput = document.getElementById("stockProducto");
  if (!select) return;
  const modoTalla = tipoTallaProducto();
  if (modoTalla !== modoTallaAnterior) {
    tallasProducto = [];
    modoTallaAnterior = modoTalla;
  }

  if (panel) {
    panel.hidden = !productoUsaTallas();
  }

  if (stockInput) {
    stockInput.readOnly = productoUsaTallas();
    stockInput.placeholder = productoUsaTallas() ? "Stock total automatico" : "Stock disponible";
    if (productoUsaTallas()) {
      stockInput.value = calcularStockTotalTallas();
    }
  }

  if (!modoTalla) {
    select.innerHTML = `<option value="">Primero elige tipo de producto</option>`;
    return;
  }

  if (modoTalla === "SIN_TALLA") {
    select.innerHTML = `<option value="">Este producto solo necesita stock</option>`;
    tallasProducto = [];
    renderTallasProducto();
    return;
  }

  const opciones = opcionesTallaActuales();
  const disponibles = opciones.filter((talla) => !tallasProducto.some((item) => item.talla === talla));
  select.innerHTML = `<option value="">Selecciona talla</option>${disponibles.map((talla) => `<option value="${talla}">${talla}</option>`).join("")}`;
}

function agregarTallaProducto() {
  const talla = document.getElementById("tallaProducto").value;
  const stock = Number(document.getElementById("stockTallaProducto").value);

  if (!talla) {
    mostrarModalVendedor("Falta la talla", "Selecciona una talla.");
    return;
  }

  if (!Number.isFinite(stock) || stock <= 0) {
    mostrarModalVendedor("Stock invalido", "Coloca un stock mayor a 0 para esa talla.");
    return;
  }

  tallasProducto.push({talla, stock});
  document.getElementById("stockTallaProducto").value = "";
  renderTallasProducto();
  actualizarOpcionesTalla();
  actualizarPreviewProducto();
}

function quitarTallaProducto(talla) {
  tallasProducto = tallasProducto.filter((item) => item.talla !== talla);
  renderTallasProducto();
  actualizarOpcionesTalla();
  actualizarPreviewProducto();
}

function calcularStockTotalTallas() {
  return tallasProducto.reduce((total, item) => total + Number(item.stock || 0), 0);
}

function renderTallasProducto() {
  const contenedor = document.getElementById("listaTallasProducto");
  const stockInput = document.getElementById("stockProducto");
  if (stockInput && productoUsaTallas()) {
    stockInput.value = calcularStockTotalTallas();
  }
  if (!contenedor) return;
  contenedor.innerHTML = tallasProducto.length ? tallasProducto.map((item) => `
    <div class="size-stock-item">
      <strong>${escapeHtml(item.talla)}</strong>
      <span>${Number(item.stock || 0)} unidades</span>
      <button type="button" onclick="quitarTallaProducto('${escapeHtml(item.talla)}')" aria-label="Quitar talla"><i class="bi bi-x-lg"></i></button>
    </div>
  `).join("") : `<p class="text-muted mb-0">Agrega tallas para calcular el stock total.</p>`;
}

function actualizarPreviewProducto() {
  document.getElementById("previewProductoNombre") && (document.getElementById("previewProductoNombre").textContent = document.getElementById("nombreProducto").value.trim() || "Nombre del producto");
  document.getElementById("previewProductoCategoria") && (document.getElementById("previewProductoCategoria").textContent = armarCategoriaProducto() || "Categoria");
  document.getElementById("previewProductoPrecio") && (document.getElementById("previewProductoPrecio").textContent = money(document.getElementById("precioProducto").value || 0));
  document.getElementById("previewProductoDescripcion") && (document.getElementById("previewProductoDescripcion").textContent = document.getElementById("descripcionProducto").value.trim() || "Descripcion del producto.");
  document.getElementById("previewProductoTecnologia") && (document.getElementById("previewProductoTecnologia").textContent = document.getElementById("tecnologiaProducto")?.value.trim() || "");

  const tallas = document.getElementById("previewProductoTallas");
  if (tallas) {
    if (!productoUsaTallas()) {
      tallas.innerHTML = `<span>Stock <small>${Number(document.getElementById("stockProducto")?.value || 0)}</small></span>`;
    } else {
      tallas.innerHTML = tallasProducto.length
        ? tallasProducto.map((item) => `<span>${escapeHtml(item.talla)} <small>${Number(item.stock || 0)}</small></span>`).join("")
        : `<span>${opcionesTallaActuales()[0]}</span><span>${opcionesTallaActuales()[1]}</span><span>${opcionesTallaActuales()[2]}</span>`;
    }
  }

  const galeria = document.getElementById("previewProductoImagenes");
  if (!galeria) return;
  const archivos = document.getElementById("archivoImagenProducto")?.files || [];
  const url = document.getElementById("imagenProducto")?.value.trim();
  if (archivos.length || url) {
    if (url && !archivos.length) {
      galeria.className = "preview-gallery preview-count-1";
      galeria.innerHTML = `<img src="${escapeHtml(url)}" alt="Vista previa">`;
    }
    return;
  }
  if (productoEditando?.imagenUrl) {
    const imagenesEditando = productoEditando.imagenesUrl
      ? productoEditando.imagenesUrl.split(",").map((item) => item.trim()).filter(Boolean)
      : [productoEditando.imagenUrl];
    galeria.className = `preview-gallery preview-count-${Math.min(imagenesEditando.length || 1, 4)}`;
    galeria.innerHTML = imagenesEditando.slice(0, 4).map((src) => `<img src="${escapeHtml(src)}" alt="Vista previa">`).join("");
    return;
  }
  galeria.className = "preview-gallery";
  galeria.innerHTML = `<div class="preview-placeholder">Vista previa</div>`;
}

function setPrecioProducto(value) {
  const normalizado = normalizarPrecioProducto(value);
  const input = document.getElementById("precioProducto");
  const slider = document.getElementById("precioProductoSlider");
  const texto = document.getElementById("precioProductoTexto");

  if (input) {
    input.value = normalizado;
  }
  if (slider) {
    slider.value = normalizado;
  }
  if (texto) {
    texto.textContent = money(normalizado);
  }
  actualizarPreviewProducto();
}

function normalizarPrecioProducto(value) {
  const numero = Number(value || precioMinimoProducto);
  const acotado = Math.min(precioMaximoProducto, Math.max(precioMinimoProducto, Number.isFinite(numero) ? numero : precioMinimoProducto));
  return Math.round(acotado / 1000) * 1000;
}

function actualizarResumenVendedor() {
  document.getElementById("ventasPorResolver").textContent = `${pedidosVendedor.filter((p) => (p.estadoEnvio || "") === "PREPARANDO").length} pedidos`;
  document.getElementById("ventasSeguimiento").textContent = `${pedidosVendedor.filter((p) => (p.estadoEnvio || "") === "EN_CAMINO").length} pedidos`;
  document.getElementById("ventasFinalizadas").textContent = `${pedidosVendedor.filter((p) => (p.estadoEnvio || "") === "ENTREGADO").length} pedidos`;
}

function normalizar(value) {
  return String(value || "")
    .normalize("NFD")
    .replace(/[\u0300-\u036f]/g, "")
    .toUpperCase()
    .trim();
}

function decodeHtml(value) {
  const textarea = document.createElement("textarea");
  textarea.innerHTML = value;
  return textarea.value;
}

function escapeHtml(value) {
  return String(value || "")
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;")
    .replaceAll("'", "&#039;");
}

document.addEventListener("DOMContentLoaded", async () => {
  document.querySelectorAll("[data-seller-view]").forEach((button) => {
    button.addEventListener("click", (event) => {
      if (button.tagName === "BUTTON") {
        event.preventDefault();
        cambiarVistaVendedor(button.dataset.sellerView);
      }
    });
  });
  document.getElementById("grupoCategoriaProducto")?.addEventListener("change", cargarTiposProducto);
  document.getElementById("tipoProducto")?.addEventListener("change", sincronizarCategoriaProducto);
  document.getElementById("actividadProducto")?.addEventListener("change", sincronizarCategoriaProducto);
  document.getElementById("btnAgregarTalla")?.addEventListener("click", agregarTallaProducto);
  document.getElementById("buscarPedidosVendedor")?.addEventListener("input", cargarPedidosVendedor);
  document.getElementById("archivoImagenProducto")?.addEventListener("change", mostrarVistaPreviewImagenes);
  document.getElementById("precioProductoSlider")?.addEventListener("input", (event) => setPrecioProducto(event.target.value));
  document.getElementById("precioProducto")?.addEventListener("input", (event) => setPrecioProducto(event.target.value));
  document.getElementById("precioProducto")?.addEventListener("blur", (event) => setPrecioProducto(event.target.value));
  ["nombreProducto", "stockProducto", "imagenProducto", "descripcionProducto", "tecnologiaProducto"].forEach((id) => {
    document.getElementById(id)?.addEventListener("input", actualizarPreviewProducto);
  });
  setPrecioProducto(document.getElementById("precioProducto")?.value || precioMinimoProducto);
  document.getElementById("btnConfirmarEliminar")?.addEventListener("click", async () => {
    if (productoPendienteEliminar) {
      await eliminarProducto(productoPendienteEliminar);
      productoPendienteEliminar = null;
      bootstrap.Modal.getOrCreateInstance(document.getElementById("modalConfirmarEliminar")).hide();
    }
  });
  await cargarPerfilUsuario();
  await cargarProductos();
  await cargarPedidosVendedor();
  await cargarDevolucionesVendedor();
});

async function cargarPerfilUsuario() {
  const response = await fetch("/api/usuarios/actual");
  if (!response.ok || response.status === 204) {
    return;
  }
  usuarioActual = await response.json();
  const sellerProfile = document.getElementById("sellerProfileName");
  const saludo = sellerProfile?.dataset.hello || "Hola,";
  sellerProfile.textContent = `${saludo} ${usuarioActual.nombre || "vendedor"}`;
  document.getElementById("perfilNombre").value = usuarioActual.nombre || "";
  document.getElementById("perfilApellido").value = usuarioActual.apellido || "";
  document.getElementById("perfilTelefono").value = usuarioActual.telefono || "";
  document.getElementById("perfilFotoUrl").value = usuarioActual.fotoPerfilUrl || "";
  document.getElementById("tiendaFotoUrl").value = usuarioActual.fotoTiendaUrl || "";
}

async function guardarPerfilUsuario() {
  const perfilFoto = await subirImagenPerfil("perfilFotoArchivo", document.getElementById("perfilFotoUrl").value.trim());
  const tiendaFoto = await subirImagenPerfil("tiendaFotoArchivo", document.getElementById("tiendaFotoUrl").value.trim());
  const response = await fetch("/api/usuarios/actual", {
    method: "PUT",
    headers: {"Content-Type": "application/json"},
    body: JSON.stringify({
      nombre: document.getElementById("perfilNombre").value.trim(),
      apellido: document.getElementById("perfilApellido").value.trim(),
      telefono: document.getElementById("perfilTelefono").value.trim(),
      fotoPerfilUrl: perfilFoto,
      fotoTiendaUrl: tiendaFoto
    })
  });
  mostrarAvisoVendedor(response.ok ? "Informacion guardada" : "No se pudo guardar la informacion");
  if (response.ok) {
    await cargarPerfilUsuario();
  }
}

async function subirImagenPerfil(inputId, fallback) {
  const archivo = document.getElementById(inputId)?.files[0];
  if (!archivo) {
    return fallback;
  }
  const formData = new FormData();
  formData.append("archivo", archivo);
  const response = await fetch("/api/usuarios/actual/foto", {method: "POST", body: formData});
  return response.ok ? (await response.json()).imagenUrl : fallback;
}

async function cambiarPasswordUsuario() {
  const passwordNueva = document.getElementById("passwordNueva").value;
  const error = validarPassword(passwordNueva);
  if (error) {
    mostrarAvisoVendedor(error);
    return;
  }
  const response = await fetch("/api/usuarios/actual/password", {
    method: "PUT",
    headers: {"Content-Type": "application/json"},
    body: JSON.stringify({
      passwordActual: document.getElementById("passwordActual").value,
      passwordNueva
    })
  });
  mostrarAvisoVendedor(response.ok ? "Contrasena actualizada" : "No se pudo cambiar la contrasena");
  if (response.ok) {
    document.getElementById("passwordActual").value = "";
    document.getElementById("passwordNueva").value = "";
  }
}

function validarPassword(value) {
  if (value.length < 8) return "La contrasena debe tener minimo 8 caracteres.";
  if (!/[A-Z]/.test(value)) return "Falta una letra mayuscula.";
  if (!/[a-z]/.test(value)) return "Falta una letra minuscula.";
  if (!/\d/.test(value)) return "Falta un numero.";
  if (!/[!@#$%^&*(),.?\":{}|<>_\-+=]/.test(value)) return "Falta un caracter especial.";
  return "";
}

function mostrarAvisoVendedor(mensaje) {
  mostrarModalVendedor("Aviso", mensaje);
}

function mostrarModalVendedor(titulo, mensaje) {
  const tituloEl = document.getElementById("modalMensajeVendedorTitulo");
  const textoEl = document.getElementById("modalMensajeVendedorTexto");
  const modalEl = document.getElementById("modalMensajeVendedor");
  if (!tituloEl || !textoEl || !modalEl) {
    return;
  }
  tituloEl.textContent = titulo;
  textoEl.textContent = mensaje;
  bootstrap.Modal.getOrCreateInstance(modalEl).show();
}
