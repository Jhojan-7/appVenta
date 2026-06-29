/* ==========================================================
   calidad.js
   ========================================================== */

document.addEventListener('DOMContentLoaded', () => {

    /* ========= Inicializar búsqueda ========= */
    if (typeof iniciarBusqueda === 'function') {
        iniciarBusqueda('entradaBusqueda', 'tablaPrincipal', 'contadorBusqueda');
    }

    /* ========= Referencias ========= */
    const fDescripcion = document.querySelector('[name="descripcion"]');
    const btnSubmit    = document.querySelector('#formCalidad button[type="submit"]');

    /* ========= Validación — solo avisa visualmente, NO deshabilita el botón ========= */
    function verificarCampos() {
        if (!fDescripcion || !btnSubmit) return;
        const vacio = fDescripcion.value.trim() === '';
        fDescripcion.style.borderColor = vacio ? 'var(--rojo, #e53e3e)' : '';
    }

    if (fDescripcion) {
        fDescripcion.addEventListener('input', verificarCampos);
    }

    /* ========= Selección visual de filas ========= */
    const tbody = document.querySelector('#tablaPrincipal tbody');
    if (tbody) {
        tbody.addEventListener('click', e => {
            const fila = e.target.closest('tr');
            if (!fila || fila.classList.contains('filaVacia')) return;
            tbody.querySelectorAll('tr').forEach(r => r.classList.remove('selected'));
            fila.classList.add('selected');
        });
    }

});