let imagenesInicio = {};

document.addEventListener("DOMContentLoaded", async () => {
    document.getElementById("logoutButtonEditor")?.addEventListener("click", cerrarSesion);
    document.getElementById("formEditarImagen")?.addEventListener("submit", guardarImagen);
    bloquearNavegacionPreview();
    document.querySelectorAll("[data-edit-key]").forEach((button) => {
        button.addEventListener("click", () => abrirEditor(button.dataset.editKey));
    });

    await ejecutarSeguro(cargarBannersEditor);
    await ejecutarSeguro(cargarImagenes);
    await ejecutarSeguro(cargarProductosNuevos);
    bloquearNavegacionPreview();
});

async function ejecutarSeguro(tarea) {
    try {
        await tarea();
    } catch (error) {
        console.error(error);
    }
}

function bloquearNavegacionPreview() {
    document.querySelectorAll("main a, .hero-content a, .section-heading a").forEach((link) => {
        if (link.classList.contains("edit-button")) {
            return;
        }
        link.addEventListener("click", (event) => event.preventDefault());
        link.removeAttribute("href");
        link.classList.add("editor-disabled-action");
    });
}

async function cargarBannersEditor() {
    const inner = document.getElementById("carouselHeroInner");
    let response = await fetch("/api/admin/banners");
    if (!response.ok) {
        response = await fetch("/api/banners");
    }
    if (!response.ok) {
        if (inner?.dataset.serverRendered !== "true") {
            await cargarHeroDesdeImagenesInicio();
        }
        return;
    }

    const banners = (await response.json()).filter((banner) => banner.imagenUrl && banner.activo !== false);
    if (!banners.length) {
        if (inner?.dataset.serverRendered !== "true") {
            await cargarHeroDesdeImagenesInicio();
        }
        return;
    }

    inner.innerHTML = banners.map((banner, index) => `
        <div class="carousel-item ${index === 0 ? "active" : ""}">
            <div class="hero-slide editor-banner-slide" style="background-image: url('${escapeAttribute(banner.imagenUrl)}');">
                <div class="hero-content">
                    <h1>${escapeHtml(banner.titulo || "Nueva coleccion")}</h1>
                    <button type="button" class="btn btn-light editor-disabled-action">${escapeHtml(banner.textoBoton || "Comprar ahora")} -></button>
                </div>
            </div>
        </div>
    `).join("");

    document.querySelectorAll(".carousel-control-prev, .carousel-control-next").forEach((button) => {
        button.classList.toggle("d-none", banners.length < 2);
    });
}

async function cargarHeroDesdeImagenesInicio() {
    const response = await fetch("/api/imagenes-inicio");
    if (!response.ok) {
        return;
    }

    const heroes = (await response.json()).filter((imagen) => imagen.clave?.startsWith("hero_") && imagen.imagenUrl);
    if (!heroes.length) {
        return;
    }

    const inner = document.getElementById("carouselHeroInner");
    inner.innerHTML = heroes.map((imagen, index) => `
        <div class="carousel-item ${index === 0 ? "active" : ""}">
            <div class="hero-slide editor-banner-slide" style="background-image: url('${escapeAttribute(imagen.imagenUrl)}');">
                <div class="hero-content">
                    <h1>${escapeHtml(imagen.titulo || "Inicio")}</h1>
                    <button type="button" class="btn btn-light editor-disabled-action">Comprar ahora -></button>
                </div>
            </div>
        </div>
    `).join("");
}

async function cargarImagenes() {
    const response = await fetch("/api/imagenes-inicio");
    if (!response.ok) {
        return;
    }

    const imagenes = await response.json();
    imagenesInicio = Object.fromEntries(imagenes.map((imagen) => [imagen.clave, imagen]));
    aplicarImagenes();
}

function aplicarImagenes() {
    document.querySelectorAll("[data-image-key]").forEach((element) => {
        const imagen = imagenesInicio[element.dataset.imageKey];
        if (!imagen?.imagenUrl) {
            return;
        }

        if (element.tagName === "IMG") {
            element.src = imagen.imagenUrl;
            return;
        }

        const img = element.querySelector("img");
        if (img) {
            img.src = imagen.imagenUrl;
            return;
        }

        element.style.backgroundImage = `url('${imagen.imagenUrl}')`;
    });
}

async function cargarProductosNuevos() {
    const contenedor = document.getElementById("editorProductosNuevos");
    const response = await fetch("/api/productos");
    if (!response.ok) {
        contenedor.innerHTML = `<div class="col-12 text-muted">No fue posible cargar productos.</div>`;
        return;
    }

    const productos = (await response.json()).slice(0, 8);
    if (!productos.length) {
        contenedor.innerHTML = `<div class="col-12 text-muted">Todavia no hay productos publicados.</div>`;
        return;
    }

    contenedor.innerHTML = productos.map((producto) => `
        <div class="col-6 col-md-4 col-lg-3">
            <div class="card product-card h-100">
                <img src="${escapeHtml(producto.imagenUrl || "https://via.placeholder.com/600x400?text=Producto")}" class="card-img-top" alt="${escapeHtml(producto.nombreProducto)}">
                <div class="card-body">
                    <h6 class="card-title">${escapeHtml(producto.nombreProducto)}</h6>
                    <p class="text-muted mb-1">${escapeHtml(producto.categoria?.nombreCategoria || "Sin categoria")}</p>
                    <p class="price">${money(producto.precio)}</p>
                    <button class="btn btn-dark w-100 editor-disabled-action" type="button">Ver</button>
                </div>
            </div>
        </div>
    `).join("");
}

function abrirEditor(key) {
    const imagen = imagenesInicio[key] || {};
    document.getElementById("editImageKey").value = key;
    document.getElementById("editImageUrl").value = imagen.imagenUrl || "";
    document.getElementById("editImageFile").value = "";
    document.getElementById("editImageTitle").value = imagen.titulo || "";
    bootstrap.Modal.getOrCreateInstance(document.getElementById("modalEditarImagen")).show();
}

async function guardarImagen(event) {
    event.preventDefault();
    const key = document.getElementById("editImageKey").value;
    const archivo = document.getElementById("editImageFile").files[0];
    let imagenUrl = document.getElementById("editImageUrl").value.trim();

    if (archivo) {
        const formData = new FormData();
        formData.append("archivo", archivo);

        const uploadResponse = await fetch(`/api/admin/imagenes-inicio/${encodeURIComponent(key)}/archivo`, {
            method: "POST",
            body: formData
        });

        if (!uploadResponse.ok) {
            mostrarModalEditor("No se pudo subir la imagen", "Revisa que el archivo sea una imagen valida e intenta nuevamente.");
            return;
        }

        imagenUrl = (await uploadResponse.json()).imagenUrl;
    }

    if (!imagenUrl) {
        mostrarModalEditor("Falta la imagen", "Selecciona una imagen o pega una URL para poder guardarla.");
        return;
    }

    const payload = {
        titulo: document.getElementById("editImageTitle").value.trim(),
        imagenUrl
    };

    const response = await fetch(`/api/admin/imagenes-inicio/${encodeURIComponent(key)}`, {
        method: "PUT",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify(payload)
    });

    if (!response.ok) {
        mostrarModalEditor("No se pudo guardar", "No fue posible guardar la imagen. Revisa los datos e intenta de nuevo.");
        return;
    }

    imagenesInicio[key] = await response.json();
    aplicarImagenes();
    bootstrap.Modal.getOrCreateInstance(document.getElementById("modalEditarImagen")).hide();
}

async function cerrarSesion() {
    await fetch("/logout", {method: "POST"});
    window.location.href = "/";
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

function escapeAttribute(value) {
    return escapeHtml(value).replaceAll("`", "&#096;");
}

function mostrarModalEditor(titulo, texto) {
    document.getElementById("modalMensajeEditorTitulo").textContent = titulo;
    document.getElementById("modalMensajeEditorTexto").textContent = texto;
    bootstrap.Modal.getOrCreateInstance(document.getElementById("modalMensajeEditor")).show();
}
