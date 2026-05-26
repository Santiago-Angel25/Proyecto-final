function tVendedor(key, fallback) {
    return window.sellerRegisterI18n?.[key] || fallback;
}

function validarFormularioVendedor() {
    const nombreTienda = document.getElementById("nombreTienda")?.value.trim() || "";
    const categoriaTienda = document.getElementById("categoriaTienda")?.value || "";
    const descTienda = document.getElementById("descTienda")?.value.trim() || "";
    const whatsappTienda = document.getElementById("whatsappTienda")?.value.trim() || "";
    const logoTienda = document.getElementById("logoTienda")?.files?.[0];
    const error = document.getElementById("mensajeErrorVendedor");

    if (error) {
        error.textContent = "";
    }

    if (!nombreTienda || !categoriaTienda || !descTienda || !whatsappTienda) {
        if (error) error.textContent = tVendedor("required", "Todos los campos son obligatorios.");
        return false;
    }

    const nombreRegex = /^[a-zA-Z0-9\sáéíóúÁÉÍÓÚñÑ]{3,50}$/;
    if (!nombreRegex.test(nombreTienda)) {
        if (error) error.textContent = "El nombre de la tienda es inválido.";
        return false;
    }

    if (descTienda.length < 10 || descTienda.length > 300) {
        if (error) error.textContent = "La descripción debe tener entre 10 y 300 caracteres.";
        return false;
    }

    const whatsappRegex = /^\d{10}$/;
    if (!whatsappRegex.test(whatsappTienda)) {
        if (error) error.textContent = "El número de WhatsApp debe tener 10 dígitos.";
        return false;
    }

    const allowedExtensions = /(\.jpg|\.jpeg|\.png|\.gif)$/i;
    if (logoTienda && !allowedExtensions.exec(logoTienda.name)) {
        if (error) error.textContent = "El logo debe ser una imagen válida.";
        return false;
    }

    return true;
}

function validarFormularioVendedorI18n() {
    const nombreTienda = document.getElementById("nombreTienda")?.value.trim() || "";
    const categoriaTienda = document.getElementById("categoriaTienda")?.value || "";
    const descTienda = document.getElementById("descTienda")?.value.trim() || "";
    const whatsappTienda = document.getElementById("whatsappTienda")?.value.trim() || "";
    const logoTienda = document.getElementById("logoTienda")?.files?.[0];
    const error = document.getElementById("mensajeErrorVendedor");

    if (error) {
        error.textContent = "";
    }

    if (!nombreTienda || !categoriaTienda || !descTienda || !whatsappTienda) {
        if (error) error.textContent = tVendedor("required", "Todos los campos son obligatorios.");
        return false;
    }

    if (!/^[a-zA-Z0-9\sáéíóúÁÉÍÓÚñÑ]{3,50}$/.test(nombreTienda)) {
        if (error) error.textContent = tVendedor("invalidStore", "El nombre de la tienda es invalido.");
        return false;
    }

    if (descTienda.length < 10 || descTienda.length > 300) {
        if (error) error.textContent = tVendedor("invalidDescription", "La descripcion debe tener entre 10 y 300 caracteres.");
        return false;
    }

    if (!/^\d{10}$/.test(whatsappTienda)) {
        if (error) error.textContent = tVendedor("invalidWhatsapp", "El numero de WhatsApp debe tener 10 digitos.");
        return false;
    }

    if (logoTienda && !/(\.jpg|\.jpeg|\.png|\.gif)$/i.test(logoTienda.name)) {
        if (error) error.textContent = tVendedor("invalidLogo", "El logo debe ser una imagen valida.");
        return false;
    }

    return true;
}

validarFormularioVendedor = validarFormularioVendedorI18n;

function mostrarMensajeVendedor(mensaje) {
    const error = document.getElementById("mensajeErrorVendedor");
    if (error) {
        error.textContent = mensaje;
        return;
    }

    alert(mensaje);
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

async function obtenerUsuarioActivoDesdeServidor() {
    const response = await fetch("/api/usuarios/actual");
    if (!response.ok) {
        return null;
    }

    return response.status === 204 ? null : response.json();
}

document.addEventListener("DOMContentLoaded", async () => {
    const formVendedor = document.getElementById("formVendedor");
    if (!formVendedor) {
        return;
    }

    let usuarioActivo;

    try {
        usuarioActivo = await obtenerUsuarioActivoDesdeServidor();
    } catch (error) {
        mostrarMensajeVendedor(tVendedor("userLoadError", "No fue posible consultar el usuario en el servidor."));
        return;
    }

    if (!usuarioActivo) {
        alert(tVendedor("loginRequired", "Debes iniciar sesion para enviar tu solicitud de vendedor."));
        window.location.href = "/sesion";
        return;
    }

    const nombreUsuarioSpan = document.getElementById("nombreUsuario");
    if (nombreUsuarioSpan) {
        nombreUsuarioSpan.textContent = usuarioActivo.nombre || "";
    }

    formVendedor.addEventListener("submit", async (e) => {
        e.preventDefault();

        if (!validarFormularioVendedor()) {
            return;
        }

        const solicitud = {
            nombreTienda: document.getElementById("nombreTienda").value.trim(),
            categoriaTienda: document.getElementById("categoriaTienda").value,
            whatsappTienda: document.getElementById("whatsappTienda").value.trim(),
            descripcionTienda: document.getElementById("descTienda").value.trim()
        };

        try {
            const response = await fetch("/api/solicitudes-vendedor", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(solicitud)
            });

            const data = await parseResponse(response);

            if (response.ok) {
                alert(tVendedor("success", "Solicitud enviada correctamente. Ahora debe aprobarla el administrador."));
                window.location.href = "/";
                return;
            }

            mostrarMensajeVendedor(data?.message || tVendedor("sendError", "No fue posible enviar la solicitud."));
        } catch (error) {
            mostrarMensajeVendedor(tVendedor("connectionError", "Error de conexion con el servidor."));
        }
    });
});

window.intentarVender = async function () {
    let usuarioActivo = null;

    try {
        usuarioActivo = await obtenerUsuarioActivoDesdeServidor();
    } catch (error) {
        alert(tVendedor("validateUserError", "No fue posible validar el usuario con el servidor."));
        return;
    }

    if (!usuarioActivo) {
        const modalElement = document.getElementById("modalAvisoLogin");

        if (modalElement && window.bootstrap) {
            const modal = new bootstrap.Modal(modalElement);
            modal.show();
            return;
        }

        window.location.href = "/sesion";
        return;
    }

    if (usuarioActivo.rol === "VENDEDOR") {
        window.location.href = "/panel-vendedor";
        return;
    }

    if (usuarioActivo.solicitudVendedor?.estado === "PENDIENTE") {
        alert(tVendedor("pending", "Tu solicitud ya esta pendiente de aprobacion."));
        return;
    }

    window.location.href = "/registro-vendedor";
};
