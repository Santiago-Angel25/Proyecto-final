(function () {
    const STORAGE_KEY = "modoDaltonico";
    const modes = [
        {value: "normal", label: "Normal"},
        {value: "deuteranopia", label: "Deuteranopia"},
        {value: "protanopia", label: "Protanopia"},
        {value: "tritanopia", label: "Tritanopia"},
        {value: "contrast", label: "Alto contraste"}
    ];

    function applyMode(mode) {
        const selected = modes.some((item) => item.value === mode) ? mode : "normal";
        if (selected === "normal") {
            document.documentElement.removeAttribute("data-color-mode");
        } else {
            document.documentElement.dataset.colorMode = selected;
        }
        localStorage.setItem(STORAGE_KEY, selected);
        document.querySelectorAll("[data-accessibility-mode]").forEach((button) => {
            button.classList.toggle("active", button.dataset.accessibilityMode === selected);
        });
    }

    function buildWidget() {
        if (document.querySelector(".accessibility-widget")) {
            return;
        }

        const widget = document.createElement("div");
        widget.className = "accessibility-widget";
        widget.innerHTML = `
            <button class="accessibility-toggle" type="button" aria-expanded="false" aria-label="Opciones de accesibilidad">
                <span class="accessibility-icon" aria-hidden="true">
                    <svg viewBox="0 0 24 24" focusable="false">
                        <path d="M12 5C6.8 5 2.6 8.2 1 12c1.6 3.8 5.8 7 11 7s9.4-3.2 11-7c-1.6-3.8-5.8-7-11-7Zm0 11.2A4.2 4.2 0 1 1 12 7.8a4.2 4.2 0 0 1 0 8.4Zm0-1.8a2.4 2.4 0 1 0 0-4.8 2.4 2.4 0 0 0 0 4.8Z" fill="currentColor"/>
                    </svg>
                </span>
                <span class="accessibility-arrow" aria-hidden="true">▼</span>
            </button>
            <div class="accessibility-menu" hidden>
                ${modes.map((mode) => `<button type="button" data-accessibility-mode="${mode.value}">${mode.label}</button>`).join("")}
            </div>
        `;

        document.body.appendChild(widget);
        const toggle = widget.querySelector(".accessibility-toggle");
        const menu = widget.querySelector(".accessibility-menu");

        toggle.addEventListener("click", () => {
            const open = menu.hasAttribute("hidden");
            menu.toggleAttribute("hidden", !open);
            toggle.setAttribute("aria-expanded", String(open));
        });

        widget.querySelectorAll("[data-accessibility-mode]").forEach((button) => {
            button.addEventListener("click", () => {
                applyMode(button.dataset.accessibilityMode);
                menu.setAttribute("hidden", "");
                toggle.setAttribute("aria-expanded", "false");
            });
        });

        document.addEventListener("click", (event) => {
            if (!widget.contains(event.target)) {
                menu.setAttribute("hidden", "");
                toggle.setAttribute("aria-expanded", "false");
            }
        });
    }

    document.addEventListener("DOMContentLoaded", () => {
        buildWidget();
        applyMode(localStorage.getItem(STORAGE_KEY) || "normal");
    });
})();
