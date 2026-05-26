document.querySelectorAll(".dropdown").forEach(function (dropdown) {
    let timeout;

    dropdown.addEventListener("mouseenter", function () {
        clearTimeout(timeout);
        const menu = this.querySelector(".dropdown-menu");
        if (menu) {
            menu.classList.add("show");
        }
    });

    dropdown.addEventListener("mouseleave", function () {
        const menu = this.querySelector(".dropdown-menu");

        timeout = setTimeout(() => {
            if (menu) {
                menu.classList.remove("show");
            }
        }, 200);
    });
});

document.addEventListener("click", (event) => {
    const item = event.target.closest(".dropdown-item");

    if (!item || item.getAttribute("href")) {
        return;
    }

    const dropdown = item.closest(".dropdown");
    const principal = dropdown?.querySelector(".nav-link")?.textContent?.trim();
    const grupo = item.closest(".col-md-3")?.querySelector("h6")?.textContent?.trim();
    const valor = item.textContent.trim();

    if (!principal || !valor) {
        return;
    }

    event.preventDefault();
    const params = new URLSearchParams();
    params.set("categoria", normalizarFiltroMenu(principal));

    const grupoNormalizado = normalizarFiltroMenu(grupo);
    const valorNormalizado = normalizarFiltroMenu(valor);

    if (["HOMBRE", "MUJER", "NINOS"].includes(grupoNormalizado)) {
        params.set("genero", grupoNormalizado);
        params.set("actividad", valorNormalizado);
    } else if (["FUTBOL", "GYM"].includes(grupoNormalizado)) {
        params.set("actividad", grupoNormalizado);
        params.set("tipo", valorNormalizado);
    } else if (valorNormalizado !== "OFERTAS") {
        params.set("tipo", valorNormalizado);
    }

    window.location.href = `/catalogo?${params.toString()}`;
});

document.addEventListener("DOMContentLoaded", async () => {
    await actualizarVistaSesion();
    await cargarImagenesInicio();
    await cargarBannersInicio();
    await cargarProductosDestacados();

    document.getElementById("logoutButtonDesktop")?.addEventListener("click", cerrarSesion);
    document.getElementById("logoutButtonMobile")?.addEventListener("click", cerrarSesion);
});

async function actualizarVistaSesion() {
    try {
        const response = await fetch("/api/usuarios/actual");

        if (response.status === 204 || !response.ok) {
            mostrarSesionInvitada();
            return;
        }

        const usuario = await response.json();
        mostrarSesionActiva(usuario);
    } catch (error) {
        mostrarSesionInvitada();
    }
}

function normalizarFiltroMenu(value) {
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
        .replace(/[^A-Z0-9]+/g, "_")
        .replace(/^_+|_+$/g, "");
}

function mostrarSesionActiva(usuario) {
    const nombre = `${usuario.nombre || ""} ${usuario.apellido || ""}`.trim() || usuario.correo;
    const rol = usuario.rol || "COMPRADOR";
    const rolNormalizado = rol.replace("ROLE_", "").toUpperCase();

    document.getElementById("nombreSesionDesktop").textContent = nombre;
    document.getElementById("rolSesionDesktop").textContent = rol;
    document.getElementById("nombreSesionMobile").textContent = nombre;
    const foto = usuario.fotoPerfilUrl || "/css/assets/lgo.png";
    const fotoDesktop = document.getElementById("fotoSesionDesktop");
    if (fotoDesktop) {
        fotoDesktop.src = foto;
    }

    document.getElementById("usuarioSesionDesktop")?.classList.remove("d-none");
    document.getElementById("usuarioSesionDesktop")?.classList.add("d-flex");
    document.getElementById("usuarioSesionMobile")?.classList.remove("d-none");
    document.getElementById("usuarioSesionMobile")?.classList.add("d-flex");
    document.getElementById("logoutButtonDesktop")?.classList.remove("d-none");
    document.getElementById("logoutButtonMobile")?.classList.remove("d-none");
    document.getElementById("loginLinkDesktop")?.classList.add("d-none");
    document.getElementById("loginLinkMobile")?.classList.add("d-none");
    agregarAccesoPanel(rol);

    if (rolNormalizado === "ADMIN" || rolNormalizado === "ADMINISTRADOR") {
        activarVistaAdministrador();
    }
}

function mostrarSesionInvitada() {
    document.getElementById("usuarioSesionDesktop")?.classList.add("d-none");
    document.getElementById("usuarioSesionMobile")?.classList.add("d-none");
    document.getElementById("logoutButtonDesktop")?.classList.add("d-none");
    document.getElementById("logoutButtonMobile")?.classList.add("d-none");
    document.getElementById("loginLinkDesktop")?.classList.remove("d-none");
    document.getElementById("loginLinkMobile")?.classList.remove("d-none");
}

async function cerrarSesion() {
    await fetch("/logout", {
        method: "POST"
    });

    window.location.href = "/";
}

function agregarAccesoPanel(rol) {
    const contenedor = document.getElementById("usuarioSesionDesktop");
    const rolNormalizado = String(rol || "").replace("ROLE_", "").toUpperCase();

    if (!contenedor || document.getElementById("linkPanelComprador")) {
        return;
    }

    const compras = document.createElement("a");
    compras.id = "linkPanelComprador";
    compras.href = rolNormalizado === "VENDEDOR" ? "/panel-vendedor" : "/panel-comprador";
    compras.className = "btn btn-sm btn-outline-dark ms-2";
    compras.textContent = rolNormalizado === "VENDEDOR" ? "Panel vendedor" : "Mis compras";
    contenedor.after(compras);
}

function activarVistaAdministrador() {
    document.getElementById("sellerInviteBar")?.classList.add("d-none");

    document.querySelectorAll(".bi-heart, .bi-bag").forEach((icon) => {
        const wrapper = icon.parentElement?.style?.position === "relative" ? icon.parentElement : icon;
        wrapper.classList.add("d-none");
    });
}

async function cargarImagenesInicio() {
    const elementos = document.querySelectorAll("[data-image-key]");
    if (!elementos.length) {
        return;
    }

    try {
        const response = await fetch("/api/imagenes-inicio");
        if (!response.ok) {
            return;
        }

        const imagenes = await response.json();
        const porClave = Object.fromEntries(imagenes.map((imagen) => [imagen.clave, imagen]));

        elementos.forEach((elemento) => {
            const imagen = porClave[elemento.dataset.imageKey];
            if (!imagen?.imagenUrl) {
                return;
            }

            if (elemento.tagName === "IMG") {
                elemento.src = imagen.imagenUrl;
            } else {
                elemento.style.backgroundImage = `url('${imagen.imagenUrl}')`;
            }
        });
    } catch (error) {
        // La pagina mantiene sus imagenes base si no hay personalizacion cargada.
    }
}

async function cargarBannersInicio() {
    const inner = document.getElementById("carouselHeroInner");
    const carousel = document.getElementById("carouselHero");
    if (!inner || !carousel) {
        return;
    }

    try {
        const response = await fetch("/api/banners");
        if (!response.ok) {
            return;
        }

        const banners = (await response.json()).filter((banner) => banner.imagenUrl);
        if (!banners.length) {
            return;
        }

        inner.innerHTML = banners.map((banner, index) => `
            <div class="carousel-item ${index === 0 ? "active" : ""}">
                <div class="hero-slide" style="background-image: url('${escapeAttribute(banner.imagenUrl)}');">
                    <div class="hero-content">
                        <h1>${escapeHtml(banner.titulo || "Nueva coleccion")}</h1>
                        <a href="${escapeAttribute(enlaceBannerCatalogo(banner))}" class="btn btn-light" onclick="event.stopPropagation();">
                            ${escapeHtml(banner.textoBoton || "Comprar ahora")} &rarr;
                        </a>
                    </div>
                </div>
            </div>
        `).join("");

        carousel.querySelectorAll(".carousel-control-prev, .carousel-control-next").forEach((button) => {
            button.classList.toggle("d-none", banners.length < 2);
        });
    } catch (error) {
        // Si no hay banners publicados se mantiene el carrusel base del HTML.
    }
}

async function cargarProductosDestacados() {
    const contenedor = document.getElementById("productosNuevos");
    if (!contenedor) {
        return;
    }

    try {
        const response = await fetch("/api/productos");
        if (!response.ok) {
            contenedor.innerHTML = `<div class="col-12 text-muted">No fue posible cargar productos.</div>`;
            return;
        }

        const productos = (await response.json()).slice(0, 4);
        if (!productos.length) {
            contenedor.innerHTML = `<div class="col-12 text-muted">Todavia no hay productos publicados.</div>`;
            return;
        }

        contenedor.innerHTML = productos.map((producto) => `
            <div class="col-12 col-md-6 col-lg-3">
                <a class="card product-card h-100" href="/catalogo?categoria=${encodeURIComponent(producto.categoria?.nombreCategoria || "")}">
                    <img src="${escapeHtml(producto.imagenUrl || "https://via.placeholder.com/600x400?text=Producto")}" class="card-img-top" alt="${escapeHtml(producto.nombreProducto)}">
                    <div class="card-body">
                        <h6 class="card-title">${escapeHtml(producto.nombreProducto)}</h6>
                        <p class="text-muted mb-1">${escapeHtml(producto.categoria?.nombreCategoria || "Sin categoria")}</p>
                        <p class="price">${money(producto.precio)}</p>
                    </div>
                </a>
            </div>
        `).join("");
    } catch (error) {
        contenedor.innerHTML = `<div class="col-12 text-muted">No fue posible cargar productos.</div>`;
    }
}

function money(value) {
    return Number(value || 0).toLocaleString("es-CO", {
        style: "currency",
        currency: "COP",
        maximumFractionDigits: 0
    });
}

function enlaceBannerCatalogo(banner) {
    const enlace = String(banner?.enlace || "").trim();
    if (enlace && enlace !== "#" && enlace !== "/" && !enlace.startsWith("javascript:") && !enlace.includes("panel-vendedor")) {
        return enlace;
    }

    const texto = normalizarFiltroMenu([
        banner?.titulo,
        banner?.textoBoton,
        banner?.imagenUrl
    ].filter(Boolean).join(" "));
    const params = new URLSearchParams();

    if (texto.includes("OUTLET") || texto.includes("OFERTA")) {
        params.set("categoria", "OUTLET");
    } else if (texto.includes("MUJER")) {
        params.set("categoria", "MUJER");
    } else if (texto.includes("HOMBRE")) {
        params.set("categoria", "HOMBRE");
    } else if (texto.includes("NINO") || texto.includes("NINOS")) {
        params.set("categoria", "NINOS");
    } else if (texto.includes("DEPORTE")) {
        params.set("categoria", "DEPORTE");
    } else if (texto.includes("CALZADO") || texto.includes("ZAPATO") || texto.includes("TENIS") || texto.includes("CLOUD")) {
        params.set("categoria", "CALZADO");
    }

    if (texto.includes("RUNNING")) {
        params.set("actividad", "RUNNING");
    } else if (texto.includes("GYM")) {
        params.set("actividad", "GYM");
    } else if (texto.includes("FUTBOL")) {
        params.set("actividad", "FUTBOL");
    } else if (texto.includes("BALONCESTO")) {
        params.set("actividad", "BALONCESTO");
    }

    if (texto.includes("CAMISETA")) {
        params.set("tipo", "CAMISETAS");
    } else if (texto.includes("SUDADERA")) {
        params.set("tipo", "SUDADERAS");
    } else if (texto.includes("LEGGING")) {
        params.set("tipo", "LEGGINGS");
    } else if (texto.includes("ROPA_DEPORTIVA")) {
        params.set("tipo", "ROPA_DEPORTIVA");
    } else if (texto.includes("TENIS")) {
        params.set("tipo", "TENIS");
    }

    const query = params.toString();
    return query ? `/catalogo?${query}` : "/catalogo";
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
