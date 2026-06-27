document.addEventListener("DOMContentLoaded", function() {

    //logica para los submenús (Combo Box)
    const submenuToggles = document.querySelectorAll(".submenu-toggle");

    submenuToggles.forEach(toggle => {
        toggle.addEventListener("click", function(e) {
            e.preventDefault();

            const parentLi = this.parentElement;
            const submenu = parentLi.querySelector(".submenu");

            //alternar clases para abrir/cerrar menú y girar flecha
            submenu.classList.toggle("show");
            parentLi.classList.toggle("open");

            //cerrar los otros submenús automáticamente (estilo acordeón)
            submenuToggles.forEach(otherToggle => {
                if (otherToggle !== toggle) {
                    const otherLi = otherToggle.parentElement;
                    const otherSubmenu = otherLi.querySelector(".submenu");

                    if (otherSubmenu.classList.contains("show")) {
                        otherSubmenu.classList.remove("show");
                        otherLi.classList.remove("open");
                    }
                }
            });
        });
    });

    //logica opcional para colapsar todo el menú lateral
    const menuToggleBtn = document.getElementById("menu-toggle");
    const sidebar = document.querySelector(".sidebar");

    if (menuToggleBtn && sidebar) {
        menuToggleBtn.addEventListener("click", function() {
            // Si quieres esconder la barra lateral en pantallas pequeñas
            if (sidebar.style.display === "none") {
                sidebar.style.display = "flex";
            } else {
                sidebar.style.display = "none";
            }
        });
    }

});