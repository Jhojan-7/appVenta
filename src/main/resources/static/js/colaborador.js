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
    const fechaIngreso = document.getElementById('fechaIngreso');

    if (idColaborador && idColaborador.value && idColaborador.value !== "0") {
        const camposAInhabilitar = [dni, apellidoPaterno, apellidoMaterno, nombres];

        camposAInhabilitar.forEach(input => {
            if (input) input.readOnly = true;
        });

        if (btnValidarDni) {
            btnValidarDni.disabled = true;
            btnValidarDni.style.cursor = "not-allowed";
            btnValidarDni.style.opacity = "0.6";
        }
    }

    /* =========================================================
       2. CARGAR FECHA DE INGRESO (SOLUCIÓN PARA ASIGNACIONES)
       ========================================================= */
    if (fechaIngreso && idColaborador && idColaborador.value && idColaborador.value !== "0") {

        let fechaValue = /*[[${colaborador.fechaIngreso}]]*/ null;
        if (!fechaValue) {
            fechaValue = /*[[${fechaEditar}]]*/ null;
        }

        if (fechaValue) {
            let fechaStr = fechaValue.toString();

            if (fechaStr.includes('T')) {
                fechaStr = fechaStr.split('T')[0];
            } else if (fechaStr.length > 10) {
                fechaStr = fechaStr.substring(0, 10);
            }

            fechaIngreso.value = fechaStr;
        }
    }

    /* =========================================================
       3. LÓGICA DE VALIDACIÓN DE DNI
       ========================================================= */
    if (btnValidarDni) {
        btnValidarDni.addEventListener('click', () => {
            const valorDni = dni.value;
            if (valorDni.length !== 8) {
                alert("El DNI debe tener exactamente 8 dígitos.");
                return;
            }

            fetch(`/colaboradores/verificarDni?dni=${valorDni}`)
                .then(response => response.json())
                .then(existe => {
                    if (existe) {
                        alert("Este DNI ya existe. Si desea editarlo, búsquelo en la tabla y presione Editar.");
                    } else {
                        alert("DNI disponible para registro.");
                    }
                });
        });
    }

    /* =========================================================
       4. FILTROS DE BÚSQUEDA
       ========================================================= */
    const btnFiltroDni = document.getElementById("btn-filtro-dni");
    const btnFiltroApellido = document.getElementById("btn-filtro-apellido");
    const searchInput = document.getElementById("search-input");
    const filasTabla = document.querySelectorAll("table tbody tr");

    let criterioBusqueda = "dni";

    btnFiltroDni.addEventListener("click", () => {
        criterioBusqueda = "dni";
        btnFiltroDni.className = "btn btn-guardar";
        btnFiltroApellido.className = "btn btn-cancelar";
        searchInput.placeholder = "Buscar por DNI...";
        searchInput.value = "";
        restaurarTabla();
    });

    btnFiltroApellido.addEventListener("click", () => {
        criterioBusqueda = "nombre";
        btnFiltroApellido.className = "btn btn-guardar";
        btnFiltroDni.className = "btn btn-cancelar";
        searchInput.placeholder = "Buscar por Apellidos o Nombres...";
        searchInput.value = "";
        restaurarTabla();
    });

    searchInput.addEventListener("input", (e) => {
        let texto = e.target.value;
        if (criterioBusqueda === "dni") {
            texto = texto.replace(/\D/g, "");
        } else {
            texto = texto.replace(/[^a-zA-ZáéíóúÁÉÍÓÚñÑ\s]/g, "");
        }
        e.target.value = texto
        texto = texto.toLowerCase();
        filasTabla.forEach(fila => {
            let datoBuscar;
            if (criterioBusqueda === "dni") {
                datoBuscar = fila.cells[0].textContent.toLowerCase();
            } else {
                datoBuscar = fila.cells[1].textContent.toLowerCase();
            }
            if (datoBuscar.includes(texto)) {
                fila.style.display = "";
            } else {
                fila.style.display = "none";
            }
        });
    });
    function restaurarTabla() {
        filasTabla.forEach(fila => {
            fila.style.display = "";
        });
    }

    /* =========================================================
       5. RESTRICCIONES DE CARACTERES Y ENVÍO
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

    const form = document.getElementById('crud-form');
    if (form) {
        form.addEventListener('submit', (e) => {
            if (dni && dni.value.length !== 8) {
                alert("El DNI debe tener exactamente 8 dígitos.");
                e.preventDefault();
                return;
            }
            if (celular && celular.value.length !== 9) {
                alert("El celular debe tener 9 dígitos.");
                e.preventDefault();
                return;
            }
            if (!confirm("¿Deseas guardar este registro?")) e.preventDefault();
        });
    }
});