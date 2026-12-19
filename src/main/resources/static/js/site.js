document.addEventListener("DOMContentLoaded", () => {
    const path = location.pathname.replace(/\/$/, "") || "/";
    const routes = [...document.querySelectorAll(".sidebar-nav a[data-route]")];
    const exact = routes.find(a => a.dataset.route === path);
    const active = exact || routes.filter(a => a.dataset.route !== "/" && path.startsWith(a.dataset.route + "/"))
        .sort((a, b) => b.dataset.route.length - a.dataset.route.length)[0];
    if (active) {
        active.classList.add("is-active");
        active.setAttribute("aria-current", "page");
    }
});
