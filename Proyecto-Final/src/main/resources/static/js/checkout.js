let checkoutItems = [];
let direccion = "";
let metodoPago = "PSE";
let facturaPedidoId = null;
let coordenadasEntrega = {lat: 2.9273, lon: -75.2819};
let mapa;
let marcador;
const costoEnvioBase = 18600;
const envioGratisDesde = 100000;
const i18n = window.checkoutI18n || {};

document.addEventListener("DOMContentLoaded", async () => {
    document.getElementById("buscarDireccionBtn")?.addEventListener("click", buscarDireccion);
    document.getElementById("ubicacionActualBtn")?.addEventListener("click", usarUbicacionActual);
    document.getElementById("editarDireccion")?.addEventListener("click", () => document.getElementById("buscarDireccion").focus());
    document.getElementById("buscarDireccion")?.addEventListener("input", guardarDireccionEscrita);
    document.getElementById("buscarDireccion")?.addEventListener("keydown", (event) => {
        if (event.key === "Enter") {
            event.preventDefault();
            buscarDireccion();
        }
    });
    document.getElementById("confirmarPago")?.addEventListener("click", confirmarPago);
    document.getElementById("descargarFactura")?.addEventListener("click", descargarFacturaPdf);

    document.querySelectorAll("input[name='entrega']").forEach((input) => {
        input.addEventListener("change", () => seleccionarTarjetas("entrega"));
    });
    document.querySelectorAll("input[name='pago']").forEach((input) => {
        input.addEventListener("change", () => {
            metodoPago = input.value;
            seleccionarTarjetas("pago");
        });
    });

    cargarDireccionGuardada();
    iniciarMapa(coordenadasEntrega.lat, coordenadasEntrega.lon);
    await cargarCarrito();
});

async function cargarCarrito() {
    const response = await fetch("/api/carrito", {headers: crearHeaders(), credentials: "same-origin"});
    if (!response.ok) {
        mostrarModal(t("loadErrorTitle", "No se pudo cargar"), t("loadErrorText", "No fue posible cargar tu carrito."));
        return;
    }

    const carrito = await response.json();
    checkoutItems = carrito.detalles || carrito.items || [];
    if (!checkoutItems.length) {
        mostrarModal(t("emptyCartTitle", "Carrito vacio"), t("emptyCartText", "Agrega productos antes de pagar."));
        document.getElementById("confirmarPago").disabled = true;
    }
    renderResumen();
}

function renderResumen() {
    const subtotal = calcularSubtotal();
    const envio = calcularEnvio();
    document.getElementById("checkoutItems").innerHTML = checkoutItems.map((item) => {
        const producto = item.producto || {};
        const cantidad = Number(item.cantidad || 0);
        const talla = item.talla ? ` - ${t("size", "Talla")} ${escapeHtml(item.talla)}` : "";
        return `
            <div class="checkout-item">
                <span>${escapeHtml(producto.nombreProducto || t("product", "Producto"))}${talla} x ${cantidad}</span>
                <strong>${money(precioItem(item) * cantidad)}</strong>
            </div>
        `;
    }).join("");

    document.getElementById("subtotalCompra").textContent = money(subtotal);
    document.getElementById("envioCompra").textContent = envio === 0 && checkoutItems.length ? t("free", "Gratis") : money(envio);
    document.getElementById("envioDomicilio").textContent = envio === 0 && checkoutItems.length ? t("free", "Gratis") : money(envio);
    document.getElementById("totalCompra").textContent = money(subtotal + envio);
}

async function buscarDireccion() {
    const query = document.getElementById("buscarDireccion").value.trim();
    if (!query) {
        mostrarModal(t("missingAddressTitle", "Falta la direccion"), t("missingAddressText", "Escribe una direccion para buscarla en el mapa."));
        return;
    }

    const contenedor = document.getElementById("resultadosDireccion");
    contenedor.innerHTML = `<p class="text-muted">${escapeHtml(t("searchingAddress", "Buscando direccion..."))}</p>`;

    try {
        const url = `https://nominatim.openstreetmap.org/search?format=json&limit=5&q=${encodeURIComponent(query + ", Colombia")}`;
        const response = await fetch(url, {headers: {"Accept": "application/json"}});
        const resultados = response.ok ? await response.json() : [];

        if (!resultados.length) {
            guardarDireccionEscrita();
            contenedor.innerHTML = `<p class="text-muted">${escapeHtml(t("addressNotFound", "No encontramos esa direccion exacta, pero dejamos guardado el texto que escribiste. Puedes mover el marcador para ajustar el punto."))}</p>`;
            return;
        }

        contenedor.innerHTML = resultados.map((item, index) => `
            <button class="address-result" type="button" data-address-index="${index}">
                ${escapeHtml(item.display_name)}
            </button>
        `).join("");

        contenedor.querySelectorAll("[data-address-index]").forEach((button) => {
            button.addEventListener("click", () => {
                const item = resultados[Number(button.dataset.addressIndex)];
                establecerDireccion(item.display_name, Number(item.lat), Number(item.lon));
                moverMarcador(Number(item.lat), Number(item.lon));
                contenedor.innerHTML = "";
            });
        });

        if (resultados.length === 1) {
            const item = resultados[0];
            establecerDireccion(item.display_name, Number(item.lat), Number(item.lon));
            moverMarcador(Number(item.lat), Number(item.lon));
        }
    } catch (error) {
        guardarDireccionEscrita();
        mostrarModal(t("addressSavedTitle", "Direccion guardada"), t("addressSavedText", "No fue posible consultar OpenStreetMap, pero dejamos guardada la direccion escrita."));
    }
}

function usarUbicacionActual() {
    if (!navigator.geolocation) {
        mostrarModal(t("locationUnavailableTitle", "Ubicacion no disponible"), t("locationUnavailableText", "Tu navegador no permite obtener la ubicacion actual."));
        return;
    }

    const boton = document.getElementById("ubicacionActualBtn");
    if (boton) {
        boton.disabled = true;
        boton.innerHTML = `<span class="spinner-border spinner-border-sm"></span> ${escapeHtml(t("gettingLocation", "Obteniendo ubicacion..."))}`;
    }

    navigator.geolocation.getCurrentPosition(async (position) => {
        const lat = position.coords.latitude;
        const lon = position.coords.longitude;
        let textoDireccion = `${t("currentLocation", "Ubicacion actual")} (${lat.toFixed(5)}, ${lon.toFixed(5)})`;

        try {
            const url = `https://nominatim.openstreetmap.org/reverse?format=json&lat=${encodeURIComponent(lat)}&lon=${encodeURIComponent(lon)}`;
            const response = await fetch(url, {headers: {"Accept": "application/json"}});
            if (response.ok) {
                const data = await response.json();
                textoDireccion = data.display_name || textoDireccion;
            }
        } catch (error) {
            // La ubicacion funciona aunque el nombre de la direccion no se pueda consultar.
        }

        document.getElementById("buscarDireccion").value = textoDireccion;
        establecerDireccion(textoDireccion, lat, lon);
        moverMarcador(lat, lon);
        mostrarModal(t("locationSavedTitle", "Ubicacion guardada"), t("locationSavedText", "Usaremos tu ubicacion actual como punto de entrega."));
        restaurarBotonUbicacion();
    }, () => {
        mostrarModal(t("locationPermissionTitle", "Permiso de ubicacion"), t("locationPermissionText", "No pudimos obtener tu ubicacion. Revisa el permiso del navegador o escribe la direccion."));
        restaurarBotonUbicacion();
    }, {
        enableHighAccuracy: true,
        timeout: 10000,
        maximumAge: 60000
    });
}

function restaurarBotonUbicacion() {
    const boton = document.getElementById("ubicacionActualBtn");
    if (!boton) return;
    boton.disabled = false;
    boton.innerHTML = `<i class="bi bi-geo-alt"></i> ${escapeHtml(t("useCurrentLocation", "Usar ubicacion actual"))}`;
}

function iniciarMapa(lat, lon) {
    if (!window.L) {
        return;
    }

    mapa = L.map("mapaDireccion").setView([lat, lon], 14);
    L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
        maxZoom: 19,
        attribution: "&copy; OpenStreetMap"
    }).addTo(mapa);
    marcador = L.marker([lat, lon], {draggable: true}).addTo(mapa);
    mapa.on("click", (event) => {
        const punto = event.latlng;
        moverMarcador(punto.lat, punto.lng);
        establecerDireccion(direccion || document.getElementById("buscarDireccion").value.trim() || `${t("selectedPoint", "Punto seleccionado")} ${punto.lat.toFixed(5)}, ${punto.lng.toFixed(5)}`, punto.lat, punto.lng);
    });
    marcador.on("dragend", () => {
        const punto = marcador.getLatLng();
        establecerDireccion(direccion || document.getElementById("buscarDireccion").value.trim() || `${t("selectedPoint", "Punto seleccionado")} ${punto.lat.toFixed(5)}, ${punto.lng.toFixed(5)}`, punto.lat, punto.lng);
    });
    setTimeout(() => mapa.invalidateSize(), 250);
}

function moverMarcador(lat, lon) {
    coordenadasEntrega = {lat, lon};
    if (!mapa || !marcador) {
        return;
    }
    mapa.setView([lat, lon], 16);
    marcador.setLatLng([lat, lon]);
    setTimeout(() => mapa.invalidateSize(), 100);
}

function guardarDireccionEscrita() {
    const value = document.getElementById("buscarDireccion").value.trim();
    if (value) {
        establecerDireccion(value, coordenadasEntrega.lat, coordenadasEntrega.lon);
    }
}

function establecerDireccion(value, lat, lon) {
    direccion = value;
    coordenadasEntrega = {lat, lon};
    document.getElementById("direccionSeleccionada").textContent = direccion;
    localStorage.setItem("checkoutDireccion", JSON.stringify({direccion, coordenadasEntrega}));
}

function cargarDireccionGuardada() {
    try {
        const guardada = JSON.parse(localStorage.getItem("checkoutDireccion") || "null");
        if (guardada?.direccion) {
            direccion = guardada.direccion;
            coordenadasEntrega = guardada.coordenadasEntrega || coordenadasEntrega;
            document.getElementById("buscarDireccion").value = direccion;
            document.getElementById("direccionSeleccionada").textContent = direccion;
        }
    } catch (error) {
        localStorage.removeItem("checkoutDireccion");
    }
}

async function confirmarPago() {
    const entrega = validarCheckoutParaPago();
    if (!entrega) {
        return;
    }

    if (metodoPago === "Tarjeta") {
        abrirPagoTarjeta(entrega);
        return;
    }

    if (metodoPago === "PSE") {
        abrirPagoPse(entrega);
        return;
    }

    await crearPedido(entrega);
}

function validarCheckoutParaPago() {
    if (!checkoutItems.length) {
        mostrarModal(t("emptyCartTitle", "Carrito vacio"), t("emptyCartText", "Agrega productos antes de pagar."));
        return "";
    }
    const entrega = document.querySelector("input[name='entrega']:checked")?.value || "domicilio";
    if (entrega === "domicilio" && !direccion) {
        mostrarModal(t("missingAddressTitle", "Falta el domicilio"), t("missingAddressText", "Busca y selecciona una direccion de entrega."));
        return "";
    }
    return entrega;
}

function abrirPagoTarjeta(entrega) {
    document.getElementById("modalPagoTitulo").textContent = t("paymentCardTitle", "Pago seguro con tarjeta");
    document.getElementById("modalPagoBody").innerHTML = `
        <div class="payment-card-preview mb-3">
            <div class="d-flex justify-content-between align-items-start">
                <div class="payment-chip"></div>
                <strong id="cardBrand">VISA</strong>
            </div>
            <div id="cardNumberPreview" class="payment-card-number">•••• •••• •••• ••••</div>
            <div class="d-flex justify-content-between">
                <small id="cardNamePreview">NOMBRE APELLIDO</small>
                <small id="cardExpPreview">MM/AA</small>
            </div>
        </div>
        <form id="formPagoTarjeta" class="payment-form">
            <input id="cardNumber" class="form-control" inputmode="numeric" maxlength="19" placeholder="${escapeHtml(t("cardNumber", "Numero de tarjeta"))}">
            <input id="cardName" class="form-control" maxlength="32" placeholder="${escapeHtml(t("cardName", "Nombre del titular"))}">
            <div class="row g-2">
                <div class="col"><input id="cardExp" class="form-control" maxlength="5" placeholder="MM/AA"></div>
                <div class="col"><input id="cardCvv" class="form-control" inputmode="numeric" maxlength="4" placeholder="CVV"></div>
            </div>
            <div id="cardError" class="text-danger small"></div>
            <button class="btn btn-primary w-100" type="submit">${escapeHtml(t("authorizePayment", "Autorizar pago"))} ${money(calcularSubtotal() + calcularEnvio())}</button>
        </form>
    `;
    bootstrap.Modal.getOrCreateInstance(document.getElementById("modalPagoSimulado")).show();
    prepararFormularioTarjeta(entrega);
}

function prepararFormularioTarjeta(entrega) {
    const numero = document.getElementById("cardNumber");
    const nombre = document.getElementById("cardName");
    const vence = document.getElementById("cardExp");
    const cvv = document.getElementById("cardCvv");
    numero.addEventListener("input", () => {
        numero.value = numero.value.replace(/\D/g, "").slice(0, 16).replace(/(.{4})/g, "$1 ").trim();
        document.getElementById("cardNumberPreview").textContent = numero.value || "•••• •••• •••• ••••";
        document.getElementById("cardBrand").textContent = numero.value.startsWith("5") ? "MASTERCARD" : "VISA";
    });
    nombre.addEventListener("input", () => document.getElementById("cardNamePreview").textContent = nombre.value.toUpperCase() || "NOMBRE APELLIDO");
    vence.addEventListener("input", () => {
        vence.value = vence.value.replace(/\D/g, "").slice(0, 4).replace(/(\d{2})(\d)/, "$1/$2");
        document.getElementById("cardExpPreview").textContent = vence.value || "MM/AA";
    });
    cvv.addEventListener("input", () => cvv.value = cvv.value.replace(/\D/g, "").slice(0, 4));
    document.getElementById("formPagoTarjeta").addEventListener("submit", async (event) => {
        event.preventDefault();
        const error = validarTarjeta(numero.value, nombre.value, vence.value, cvv.value);
        if (error) {
            document.getElementById("cardError").textContent = error;
            return;
        }
        await simularProcesamientoPago(t("validatingCard", "Validando tarjeta..."), entrega);
    });
}

function abrirPagoPse(entrega) {
    document.getElementById("modalPagoTitulo").textContent = t("paymentPseTitle", "Pago con PSE");
    document.getElementById("modalPagoBody").innerHTML = `
        <form id="formPagoPse" class="payment-form">
            <select id="pseBanco" class="form-select">
                <option value="">${escapeHtml(t("selectBank", "Selecciona tu banco"))}</option>
                <option>Bancolombia</option>
                <option>Davivienda</option>
                <option>Banco de Bogotá</option>
                <option>Nequi</option>
            </select>
            <input id="pseCorreo" class="form-control" type="email" placeholder="${escapeHtml(t("bankEmail", "Correo registrado en el banco"))}">
            <div class="pse-bank-list">
                <label><input type="radio" name="psePersona" value="Natural" checked> ${escapeHtml(t("naturalPerson", "Persona natural"))}</label>
                <label><input type="radio" name="psePersona" value="Juridica"> ${escapeHtml(t("legalPerson", "Persona juridica"))}</label>
            </div>
            <div id="pseError" class="text-danger small"></div>
            <button class="btn btn-primary w-100" type="submit">${escapeHtml(t("continuePse", "Continuar con PSE"))} ${money(calcularSubtotal() + calcularEnvio())}</button>
        </form>
    `;
    bootstrap.Modal.getOrCreateInstance(document.getElementById("modalPagoSimulado")).show();
    document.getElementById("formPagoPse").addEventListener("submit", async (event) => {
        event.preventDefault();
        if (!document.getElementById("pseBanco").value || !document.getElementById("pseCorreo").value.includes("@")) {
            document.getElementById("pseError").textContent = t("pseError", "Selecciona banco y escribe un correo valido.");
            return;
        }
        await simularProcesamientoPago(t("connectingPse", "Conectando con PSE..."), entrega);
    });
}

function abrirPagoPse(entrega) {
    document.getElementById("modalPagoTitulo").textContent = t("paymentPseTitle", "Pago con PSE");
    document.getElementById("modalPagoBody").innerHTML = `
        <form id="formPagoPse" class="payment-form">
            <select id="pseBanco" class="form-select">
                <option value="">${escapeHtml(t("selectBank", "Selecciona tu banco"))}</option>
                <option>Bancolombia</option>
                <option>Davivienda</option>
                <option>Banco de Bogota</option>
                <option>Banco Popular</option>
                <option>Nequi</option>
            </select>
            <p id="pseHelp" class="text-muted small mb-0">${escapeHtml(t("pseBankHelp", "Selecciona banco, documento y correo registrado."))}</p>
            <div class="pse-bank-list">
                <label><input type="radio" name="psePersona" value="Natural" checked> ${escapeHtml(t("naturalPerson", "Persona natural"))}</label>
                <label><input type="radio" name="psePersona" value="Juridica"> ${escapeHtml(t("legalPerson", "Persona juridica"))}</label>
            </div>
            <div id="pseBankFields" class="payment-form">
                <select id="pseTipoDocumento" class="form-select">
                    <option value="CEDULA">Cedula</option>
                    <option value="PASAPORTE">Pasaporte</option>
                    <option value="NIT">NIT</option>
                </select>
                <input id="pseDocumento" class="form-control" inputmode="numeric" placeholder="${escapeHtml(t("documentNumber", "Numero de documento"))}">
                <input id="pseCorreo" class="form-control" type="email" placeholder="${escapeHtml(t("bankEmail", "Correo registrado en el banco"))}">
            </div>
            <div id="pseNequiFields" class="payment-form d-none">
                <input id="pseCelular" class="form-control" inputmode="numeric" maxlength="10" placeholder="${escapeHtml(t("phoneNumber", "Numero de celular"))}">
            </div>
            <div id="pseError" class="text-danger small"></div>
            <button class="btn btn-primary w-100" type="submit">${escapeHtml(t("continuePse", "Continuar con PSE"))} ${money(calcularSubtotal() + calcularEnvio())}</button>
        </form>
    `;
    bootstrap.Modal.getOrCreateInstance(document.getElementById("modalPagoSimulado")).show();
    document.getElementById("pseBanco").addEventListener("change", actualizarCamposPse);
    document.getElementById("pseCelular")?.addEventListener("input", (event) => {
        event.target.value = event.target.value.replace(/\D/g, "").slice(0, 10);
    });
    document.getElementById("pseDocumento")?.addEventListener("input", (event) => {
        event.target.value = event.target.value.replace(/[^\dA-Za-z-]/g, "").slice(0, 20);
    });
    document.getElementById("formPagoPse").addEventListener("submit", async (event) => {
        event.preventDefault();
        const banco = document.getElementById("pseBanco").value;
        if (banco === "Nequi") {
            if (!/^\d{10}$/.test(document.getElementById("pseCelular").value)) {
                document.getElementById("pseError").textContent = t("pseNequiError", "Escribe un numero de celular valido para Nequi.");
                return;
            }
        } else if (!banco || document.getElementById("pseDocumento").value.trim().length < 5 || !document.getElementById("pseCorreo").value.includes("@")) {
            document.getElementById("pseError").textContent = t("pseError", "Selecciona banco, documento y correo valido.");
            return;
        }
        await simularProcesamientoPago(t("connectingPse", "Conectando con PSE..."), entrega);
    });
}

function actualizarCamposPse() {
    const esNequi = document.getElementById("pseBanco").value === "Nequi";
    document.getElementById("pseBankFields").classList.toggle("d-none", esNequi);
    document.getElementById("pseNequiFields").classList.toggle("d-none", !esNequi);
    document.querySelector(".pse-bank-list")?.classList.toggle("d-none", esNequi);
    document.getElementById("pseHelp").textContent = esNequi
        ? t("pseNequiHelp", "Nequi confirma el pago con tu numero de celular.")
        : t("pseBankHelp", "Selecciona banco, documento y correo registrado.");
    document.getElementById("pseError").textContent = "";
}

function validarTarjeta(numero, nombre, vence, cvv) {
    const limpio = numero.replace(/\D/g, "");
    if (limpio.length < 16) return "El número de tarjeta debe tener 16 dígitos.";
    if (nombre.trim().length < 5) return "Escribe el nombre del titular.";
    if (!/^(0[1-9]|1[0-2])\/\d{2}$/.test(vence)) return "La fecha debe tener formato MM/AA.";
    if (cvv.replace(/\D/g, "").length < 3) return "El CVV debe tener 3 o 4 dígitos.";
    return "";
}

async function simularProcesamientoPago(texto, entrega) {
    document.getElementById("modalPagoBody").innerHTML = `
        <div class="payment-processing">
            <div class="spinner-border text-primary"></div>
            <strong>${texto}</strong>
            <p class="text-muted mb-0">${escapeHtml(t("simulationText", "Simulacion de pasarela segura. No se realiza ningun cobro real."))}</p>
        </div>
    `;
    await new Promise((resolve) => setTimeout(resolve, 1400));
    await crearPedido(entrega);
}

async function crearPedido(entrega) {
    const response = await fetch("/api/pedidos", {
        method: "POST",
        headers: crearHeaders({"Content-Type": "application/json"}),
        credentials: "same-origin",
        body: JSON.stringify({
            direccionEntrega: entrega === "domicilio" ? `${direccion} (${coordenadasEntrega.lat.toFixed(5)}, ${coordenadasEntrega.lon.toFixed(5)})` : "Agencia deportiva - Calle 50 #20-05",
            metodoPago,
            tipoEntrega: entrega,
            costoEnvio: calcularEnvio()
        })
    });

    if (!response.ok) {
        const error = await parseResponse(response);
        mostrarModal(t("paymentFailedTitle", "No se pudo pagar"), error?.message || t("paymentFailedText", "No fue posible generar el pedido. Revisa el stock o intenta de nuevo."));
        await cargarCarrito();
        return;
    }

    const pedido = await response.json();
    bootstrap.Modal.getOrCreateInstance(document.getElementById("modalPagoSimulado"))?.hide();
    renderFactura(pedido, entrega);
    bootstrap.Modal.getOrCreateInstance(document.getElementById("modalFactura")).show();
    document.getElementById("modalFactura").addEventListener("hidden.bs.modal", () => {
        window.location.href = "/panel-comprador";
    }, {once: true});
}

function renderFactura(pedido, entrega) {
    facturaPedidoId = pedido.id;
    const envio = calcularEnvio();
    const total = calcularSubtotal() + envio;
    const destino = entrega === "domicilio" ? direccion : "Agencia deportiva - Calle 50 #20-05";
    document.getElementById("facturaContenido").innerHTML = `
        <h2>${escapeHtml(t("invoice", "Factura"))} #${escapeHtml(pedido.id || Date.now())}</h2>
        <p class="text-muted">${escapeHtml(t("simulatedPayment", "Pago simulado con"))} ${escapeHtml(metodoPago)} - ${new Date().toLocaleString("es-CO")}</p>
        <p><strong>${escapeHtml(t("delivery", "Entrega"))}:</strong> ${escapeHtml(destino)}</p>
        ${checkoutItems.map((item) => {
            const producto = item.producto || {};
            const cantidad = Number(item.cantidad || 0);
            const talla = item.talla ? ` - ${t("size", "Talla")} ${escapeHtml(item.talla)}` : "";
            return `
                <div class="invoice-line">
                    <span>${escapeHtml(producto.nombreProducto || t("product", "Producto"))}${talla} x ${cantidad}</span>
                    <strong>${money(precioItem(item) * cantidad)}</strong>
                </div>
            `;
        }).join("")}
        <div class="invoice-line"><span>${escapeHtml(t("shipping", "Envio"))}</span><strong>${money(envio)}</strong></div>
        <div class="invoice-line"><span>${escapeHtml(t("paidTotal", "Total pagado"))}</span><strong>${money(total)}</strong></div>
    `;
}

function descargarFacturaPdf() {
    if (facturaPedidoId) {
        window.location.href = `/api/pedidos/${facturaPedidoId}/factura/pdf`;
        return;
    }

    const texto = document.getElementById("facturaContenido").innerText;
    const pdf = crearPdfSimple(texto);
    const blob = new Blob([pdf], {type: "application/pdf"});
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = `factura-${Date.now()}.pdf`;
    link.click();
    URL.revokeObjectURL(url);
}

function crearPdfSimple(texto) {
    const lines = texto.split("\n").flatMap((line) => dividirLinea(line.trim(), 80)).slice(0, 44);
    const content = [
        "BT",
        "/F1 12 Tf",
        "50 780 Td",
        ...lines.flatMap((line, index) => [
            index === 0 ? "" : "0 -18 Td",
            `(${pdfEscape(line)}) Tj`
        ]),
        "ET"
    ].filter(Boolean).join("\n");

    const objects = [
        "<< /Type /Catalog /Pages 2 0 R >>",
        "<< /Type /Pages /Kids [3 0 R] /Count 1 >>",
        "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] /Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>",
        "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>",
        `<< /Length ${content.length} >>\nstream\n${content}\nendstream`
    ];

    let pdf = "%PDF-1.4\n";
    const offsets = [0];
    objects.forEach((obj, index) => {
        offsets.push(pdf.length);
        pdf += `${index + 1} 0 obj\n${obj}\nendobj\n`;
    });
    const xref = pdf.length;
    pdf += `xref\n0 ${objects.length + 1}\n0000000000 65535 f \n`;
    offsets.slice(1).forEach((offset) => {
        pdf += `${String(offset).padStart(10, "0")} 00000 n \n`;
    });
    pdf += `trailer\n<< /Size ${objects.length + 1} /Root 1 0 R >>\nstartxref\n${xref}\n%%EOF`;
    return pdf;
}

function seleccionarTarjetas(nombre) {
    document.querySelectorAll(`input[name='${nombre}']`).forEach((input) => {
        input.closest("label")?.classList.toggle("active", input.checked);
    });
}

function calcularSubtotal() {
    return checkoutItems.reduce((total, item) => total + precioItem(item) * Number(item.cantidad || 0), 0);
}

function calcularEnvio() {
    const subtotal = calcularSubtotal();
    if (!checkoutItems.length || subtotal >= envioGratisDesde) {
        return 0;
    }
    return costoEnvioBase;
}

function precioItem(item) {
    return Number(item.precioUnitario || item.producto?.precio || 0);
}

function crearHeaders(base = {}) {
    return {...base};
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

function mostrarModal(titulo, texto) {
    document.getElementById("modalCheckoutTitulo").textContent = titulo;
    document.getElementById("modalCheckoutTexto").textContent = texto;
    bootstrap.Modal.getOrCreateInstance(document.getElementById("modalCheckoutMensaje")).show();
}

function money(value) {
    return Number(value || 0).toLocaleString("es-CO", {
        style: "currency",
        currency: "COP",
        maximumFractionDigits: 0
    });
}

function t(key, fallback) {
    return i18n[key] || fallback;
}

function dividirLinea(line, size) {
    if (!line) {
        return [""];
    }
    const chunks = [];
    for (let i = 0; i < line.length; i += size) {
        chunks.push(line.slice(i, i + size));
    }
    return chunks;
}

function pdfEscape(value) {
    return String(value || "").replace(/[()\\]/g, "\\$&");
}

function escapeHtml(value) {
    return String(value || "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}
