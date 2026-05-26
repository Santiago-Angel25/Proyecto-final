document.addEventListener("DOMContentLoaded", () => {
    const formLogin = document.getElementById("formLogin");
    const formRegister = document.getElementById("formRegister");
    const btnLogin = document.getElementById("btnLogin");
    const btnRegister = document.getElementById("btnRegister");
    const checkbox = document.getElementById("mostrarPassword");

    if (!formLogin || !formRegister || !btnLogin || !btnRegister) {
        return;
    }

    function mostrarLogin() {
        formLogin.style.display = "block";
        formRegister.style.display = "none";
        btnLogin.classList.add("active");
        btnRegister.classList.remove("active");
    }

    function mostrarRegistro() {
        formLogin.style.display = "none";
        formRegister.style.display = "block";
        btnRegister.classList.add("active");
        btnLogin.classList.remove("active");
    }

    function togglePassword() {
        const password = document.getElementById("password");
        const confirmPassword = document.getElementById("confirmPassword");

        if (!password || !checkbox) {
            return;
        }

        const inputType = checkbox.checked ? "text" : "password";
        password.type = inputType;

        if (confirmPassword) {
            confirmPassword.type = inputType;
        }
    }

    function getAlertContainer() {
        let container = document.getElementById("alert-container");

        if (!container) {
            container = document.createElement("div");
            container.id = "alert-container";
            container.className = "position-fixed top-0 end-0 p-3";
            container.style.zIndex = "1080";
            document.body.appendChild(container);
        }

        return container;
    }

    function showToast(message, type = "success") {
        const container = getAlertContainer();
        const toast = document.createElement("div");
        toast.className = `alert alert-${type} alert-dismissible fade show`;
        toast.role = "alert";
        toast.innerHTML = `
            ${message}
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        `;

        container.appendChild(toast);

        setTimeout(() => {
            if (window.bootstrap) {
                bootstrap.Alert.getOrCreateInstance(toast).close();
            } else {
                toast.remove();
            }
        }, 3500);
    }

    function validarEdad(fecha) {
        const hoy = new Date();
        const nacimiento = new Date(fecha);
        let edad = hoy.getFullYear() - nacimiento.getFullYear();
        const mes = hoy.getMonth() - nacimiento.getMonth();

        if (mes < 0 || (mes === 0 && hoy.getDate() < nacimiento.getDate())) {
            edad--;
        }

        return edad >= 18;
    }

    function validarDatos(data, confirmPassword) {
        const regexNombre = /^[a-zA-ZáéíóúÁÉÍÓÚñÑ\s]+$/;
        const regexNumero = /^[0-9]+$/;
        const regexCorreo = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        const regexPassword = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&]).{8,}$/;
        const regexTelefono = /^[0-9]{10}$/;

        if (!data.tipoDocumento) return "Debes seleccionar un tipo de documento";
        if (!validarEdad(data.fechaNacimiento)) return "Debes ser mayor de 18 años";
        if (!regexNombre.test(data.nombre) || !regexNombre.test(data.apellido)) return "Nombre o apellido inválido";
        if (!regexNumero.test(data.numeroDocumento)) return "Documento inválido";
        if (!regexCorreo.test(data.correo)) return "Correo inválido";
        if (!regexTelefono.test(data.telefono)) return "Teléfono inválido";
        if (!regexPassword.test(data.password)) return "La contraseña no cumple los requisitos";
        if (data.password !== confirmPassword) return "Las contraseñas no coinciden";

        return null;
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

    async function registrarUsuario(e) {
        e.preventDefault();

        const formData = new FormData(formRegister);
        const usuario = {
            nombre: formData.get("nombre")?.trim(),
            apellido: formData.get("apellido")?.trim(),
            fechaNacimiento: formData.get("fechaNacimiento"),
            tipoDocumento: formData.get("tipoDocumento"),
            numeroDocumento: formData.get("numeroDocumento")?.trim(),
            correo: formData.get("correo")?.trim(),
            telefono: formData.get("telefono")?.trim(),
            password: formData.get("password")
        };
        const confirmPassword = formData.get("confirmPassword");

        const error = validarDatos(usuario, confirmPassword);
        if (error) {
            showToast(error, "danger");
            return;
        }

        try {
            const response = await fetch("/api/usuarios", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(usuario)
            });

            const data = await parseResponse(response);

            if (response.ok) {
                showToast("Registro exitoso. Ahora puedes iniciar sesión.", "success");
                formRegister.reset();
                mostrarLogin();

                const loginEmail = formLogin.querySelector("input[name='email']");
                if (loginEmail) {
                    loginEmail.value = usuario.correo;
                }
                return;
            }

            showToast(data?.message || "Error al registrar el usuario", "danger");
        } catch (error) {
            showToast("Error de conexión con el servidor", "danger");
        }
    }

    async function loginUsuario(e) {
        e.preventDefault();

        const formData = new FormData(formLogin);
        const datos = {
            correo: formData.get("email")?.trim(),
            password: formData.get("password")
        };

        if (!datos.correo || !datos.password) {
            showToast("Correo y contraseña son obligatorios", "danger");
            return;
        }

        try {
            const response = await fetch("/api/usuarios/login", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(datos)
            });

            const data = await parseResponse(response);

            if (response.ok) {
                showToast(`Bienvenido ${data.nombre}`, "success");

                setTimeout(() => {
                    window.location.href = data.redirectUrl || "/";
                }, 900);
                return;
            }

            showToast(data?.message || "Credenciales incorrectas", "danger");
        } catch (error) {
            showToast("Error de conexión con el servidor", "danger");
        }
    }

    btnLogin.addEventListener("click", mostrarLogin);
    btnRegister.addEventListener("click", mostrarRegistro);
    formRegister.addEventListener("submit", registrarUsuario);
    formLogin.addEventListener("submit", loginUsuario);

    if (checkbox) {
        checkbox.addEventListener("change", togglePassword);
    }
});
