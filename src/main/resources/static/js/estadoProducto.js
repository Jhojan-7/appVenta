/* ==========================================================
   estado.js
   ========================================================== */

document.addEventListener('DOMContentLoaded', () => {

    /* ========= Inicializar búsqueda ========= */
    if (typeof iniciarBusqueda === 'function') {
        iniciarBusqueda('entradaBusqueda', 'tablaPrincipal', 'contadorBusqueda');
    }

    /* ========= Validación — solo visual, NO deshabilita el botón ========= */
    const fEstado = document.querySelector('[name="estado"]');

    if (fEstado) {
        fEstado.addEventListener('input', () => {
            fEstado.style.borderColor = fEstado.value.trim() === '' ? 'var(--rojo, #e53e3e)' : '';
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