document.addEventListener("DOMContentLoaded", function() {

    // Lógica para colapsar todo el menú lateral y dar más espacio a la pantalla de ventas
    const menuToggleBtn = document.getElementById("menu-toggle");
    const sidebar = document.querySelector(".sidebar");

    if (menuToggleBtn && sidebar) {
        menuToggleBtn.addEventListener("click", function() {
            if (sidebar.style.display === "none") {
                sidebar.style.display = "flex";
            } else {
                sidebar.style.display = "none";
            }
        });
    }

});