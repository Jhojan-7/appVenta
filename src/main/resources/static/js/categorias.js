/* ==========================================================
   categoria.js
   ========================================================== */

document.addEventListener('DOMContentLoaded', () => {

    /* ========= Inicializar búsqueda ========= */
    if (typeof iniciarBusqueda === 'function') {
        iniciarBusqueda('entradaBusqueda', 'tablaPrincipal', 'contadorBusqueda');
    }

    /* ========= Validación — solo visual, NO deshabilita el botón ========= */
    const fNombre = document.querySelector('[name="nombre"]');

    if (fNombre) {
        fNombre.addEventListener('input', () => {
            fNombre.style.borderColor = fNombre.value.trim() === '' ? 'var(--rojo, #e53e3e)' : '';
        });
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