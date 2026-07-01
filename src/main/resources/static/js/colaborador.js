document.addEventListener("DOMContentLoaded", () => {

    /* =========================================================
       1. CONTROL DE EDICIÓN: BLOQUEAR DNI, NOMBRES Y APELLIDOS
       ========================================================= */
    const idColaborador = document.getElementById('idColaborador');
    const dni = document.getElementById('dni');
    const apellidoPaterno = document.getElementById('apellidoPaterno');
    const apellidoMaterno = document.getElementById('apellidoMaterno');
    const nombres = document.getElementById('nombres');
    const btnValidarDni = document.getElementById('btn-validar-dni');

    // Si idColaborador tiene un valor válido y diferente de "0", es una actualización
    if (idColaborador && idColaborador.value && idColaborador.value !== "0") {
        const camposAInhabilitar = [dni, apellidoPaterno, apellidoMaterno, nombres];

        camposAInhabilitar.forEach(input => {
            if (input) {
                input.readOnly = true; // Aplica el atributo readonly nativo
            }
        });

        // Deshabilitar el botón "Validar" adjunto al DNI en modo edición
        if (btnValidarDni) {
            btnValidarDni.disabled = true;
            btnValidarDni.style.cursor = "not-allowed";
            btnValidarDni.style.opacity = "0.6";
        }
    }

    /* =========================================================
       2. FILTROS DE BÚSQUEDA EN TIEMPO REAL (DNI / NOMBRE)
       ========================================================= */
    const btnFiltroDni = document.getElementById('btn-filtro-dni');
    const btnFiltroApellido = document.getElementById('btn-filtro-apellido');
    const searchInput = document.getElementById('search-input');
    const filasTabla = document.querySelectorAll('table tbody tr');

    let criterioBusqueda = 'dni'; // Por defecto iniciamos buscando por DNI

    if (btnFiltroDni && btnFiltroApellido && searchInput) {

        // Acción al presionar "Buscar por DNI"
        btnFiltroDni.addEventListener('click', () => {
            criterioBusqueda = 'dni';
            btnFiltroDni.className = "btn btn-guardar";       // Azul (Activo)
            btnFiltroApellido.className = "btn btn-cancelar"; // Gris (Inactivo)
            searchInput.placeholder = "Buscar por DNI...";
            searchInput.value = "";
            restaurarTabla();
            searchInput.focus();
        });

        // Acción al presionar "Buscar por Apellido/Nombre"
        btnFiltroApellido.addEventListener('click', () => {
            criterioBusqueda = 'nombre';
            btnFiltroApellido.className = "btn btn-guardar";  // Azul (Activo)
            btnFiltroDni.className = "btn btn-cancelar";      // Gris (Inactivo)
            searchInput.placeholder = "Buscar por Apellidos o Nombres...";
            searchInput.value = "";
            restaurarTabla();
            searchInput.focus();
        });

        // Evento de escucha del Input de Búsqueda
        searchInput.addEventListener('input', (e) => {
            const textoBusqueda = e.target.value.toLowerCase().trim();

            filasTabla.forEach(fila => {
                // Celda 0 = DNI | Celda 1 = Apellidos y Nombres completo
                const celdaDni = fila.cells[0].textContent.toLowerCase();
                const celdaNombreCompleto = fila.cells[1].textContent.toLowerCase();

                if (criterioBusqueda === 'dni') {
                    if (celdaDni.includes(textoBusqueda)) {
                        fila.style.display = "";
                    } else {
                        fila.style.display = "none";
                    }
                } else if (criterioBusqueda === 'nombre') {
                    if (celdaNombreCompleto.includes(textoBusqueda)) {
                        fila.style.display = "";
                    } else {
                        fila.style.display = "none";
                    }
                }
            });
        });
    }

    // Función auxiliar para volver a mostrar todas las filas de la tabla
    function restaurarTabla() {
        filasTabla.forEach(fila => fila.style.display = "");
    }

    /* =========================================================
       3. RESTRICCIONES DE CARACTERES EN TIEMPO REAL
       ========================================================= */
    const soloNumeros = (e) => { e.target.value = e.target.value.replace(/[^0-9]/g, ''); };
    const soloLetras = (e) => { e.target.value = e.target.value.replace(/[^a-zA-ZáéíóúÁÉÍÓÚñÑ ]/g, ''); };

    const celular = document.getElementById('celular');

    if (dni) dni.addEventListener('input', soloNumeros);
    if (celular) celular.addEventListener('input', soloNumeros);

    ['apellidoPaterno', 'apellidoMaterno', 'nombres'].forEach(id => {
        const input = document.getElementById(id);
        if (input) input.addEventListener('input', soloLetras);
    });

    /* =========================================================
       4. CONTROL FINAL DEL ENVÍO (SUBMIT FORM)
       ========================================================= */
    const form = document.getElementById('crud-form');
    if (form) {
        form.addEventListener('submit', (e) => {
            // Validaciones extras de tamaño antes del submit
            if (dni && dni.value.length !== 8) {
                alert("El DNI debe tener exactamente 8 dígitos.");
                dni.focus();
                e.preventDefault();
                return;
            }
            if (celular && celular.value.length !== 9) {
                alert("El número de celular debe tener exactamente 9 dígitos.");
                celular.focus();
                e.preventDefault();
                return;
            }

            const ok = confirm("¿Deseas guardar este registro?");
            if (!ok) e.preventDefault();
        });
    }
});