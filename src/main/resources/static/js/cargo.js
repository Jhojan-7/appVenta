document.addEventListener("DOMContentLoaded", () => {

    const idCargo = document.getElementById('idCargo');
    const cargo = document.getElementById('cargo');
    const sueldo = document.getElementById('sueldo');
    const formTitle = document.getElementById('form-title');
    const btnCancelar = document.getElementById('btn-cancelar');

    /* =========================================================
       1. CONTROL DE EDICIÓN VISUAL
       ========================================================= */
    if (idCargo && idCargo.value && idCargo.value !== "") {
        if(formTitle) formTitle.textContent = "Modificar Cargo Registrado";
    }

    /* =========================================================
       2. RESTRICCIONES DE CARACTERES EN TIEMPO REAL
       ========================================================= */
    // Solo letras y espacios
    const soloLetras = (e) => {
        e.target.value = e.target.value.replace(/[^a-zA-ZáéíóúÁÉÍÓÚñÑ ]/g, '');
    };

    // Permite números y un único punto decimal
    const soloDecimales = (e) => {
        e.target.value = e.target.value.replace(/[^0-9.]/g, '');
        // Evita más de un punto decimal
        const puntos = e.target.value.split('.');
        if (puntos.length > 2) {
            e.target.value = puntos[0] + '.' + puntos.slice(1).join('');
        }
    };

    if (cargo) cargo.addEventListener('input', soloLetras);
    if (sueldo) sueldo.addEventListener('input', soloDecimales);

    /* =========================================================
       3. BOTÓN CANCELAR / RESETEAR EL FORMULARIO
       ========================================================= */
    if (btnCancelar) {
        btnCancelar.addEventListener('click', () => {
            window.location.href = "/cargos";
        });
    }

    /* =========================================================
       4. CONTROL FINAL DEL ENVÍO (SUBMIT FORM)
       ========================================================= */
    const form = document.getElementById('crud-form');
    if (form) {
        form.addEventListener('submit', (e) => {
            if (!cargo || cargo.value.trim() === "") {
                alert("Por favor, ingrese el nombre del cargo.");
                cargo.focus();
                e.preventDefault();
                return;
            }

            const monto = parseFloat(sueldo.value);
            if (!sueldo || sueldo.value.trim() === "" || isNaN(monto) || monto <= 0) {
                alert("Por favor, ingrese un sueldo válido mayor a 0.");
                sueldo.focus();
                e.preventDefault();
                return;
            }

            const ok = confirm("¿Deseas guardar este registro?");
            if (!ok) e.preventDefault();
        });
    }
});