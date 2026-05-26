document.addEventListener("DOMContentLoaded", async () => {
    const footer = document.getElementById("siteFooter");
    if (!footer || footer.dataset.skipFetch === "true") {
        return;
    }

    try {
        const response = await fetch("/api/site/footer");
        if (response.ok) {
            renderSiteFooter(await response.json());
        }
    } catch (error) {
        // El footer base queda visible si la API no responde.
    }
});

function renderSiteFooter(data) {
    const footer = document.getElementById("siteFooter");
    if (!footer || !data) {
        return;
    }

    footer.innerHTML = `
        <div class="site-footer-inner simple-footer">
            <div>
                <img src="/css/assets/lgo.png" alt="Logo">
                <p>${escapeFooter(data.descripcion || "")}</p>
            </div>
        </div>
        <div class="site-footer-copy"><small>${escapeFooter(data.copyright || "")}</small></div>
    `;
}

function renderFooterExtra(value) {
    return String(value || "").split("\n").filter(Boolean).map((line) => {
        const [title, links = ""] = line.split(":");
        return renderFooterCol(title, links, "");
    }).join("");
}

function renderFooterCol(title, links, categoria) {
    return `
        <div>
            <h3>${escapeFooter(title || "")}</h3>
            ${(links || "").split("|").filter(Boolean).map((link) => {
                const href = categoria ? `/catalogo?categoria=${encodeURIComponent(categoria)}&tipo=${encodeURIComponent(link.trim().toUpperCase())}` : "#";
                return `<a href="${href}">${escapeFooter(link.trim())}</a>`;
            }).join("")}
        </div>
    `;
}

function escapeFooter(value) {
    return String(value || "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#039;");
}

window.renderSiteFooter = renderSiteFooter;
