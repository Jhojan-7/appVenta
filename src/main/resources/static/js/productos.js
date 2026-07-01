/* ==========================================================
   producto.js
   ========================================================== */

document.addEventListener('DOMContentLoaded', () => {

    /* ========= Inicializar búsqueda ========= */
    if (typeof iniciarBusqueda === 'function') {
        iniciarBusqueda('entradaBusqueda', 'tablaPrincipal', 'contadorBusqueda');
    }

    /* ========= Validación — solo visual, NO deshabilita el botón ========= */
    const fNombre       = document.querySelector('[name="nombreProducto"]');
    const fPrecioCompra = document.querySelector('[name="precioCompra"]');
    const fPrecioVenta  = document.querySelector('[name="precioVenta"]');

    function marcarBorde(campo) {
        if (!campo) return;
        campo.style.borderColor = campo.value.trim() === '' ? 'var(--rojo, #e53e3e)' : '';
    }

    fNombre?.addEventListener('input',       () => marcarBorde(fNombre));
    fPrecioCompra?.addEventListener('input', () => marcarBorde(fPrecioCompra));
    fPrecioVenta?.addEventListener('input',  () => marcarBorde(fPrecioVenta));

    /* ========= Selección visual de filas ========= */
    const tbody = document.querySelector('#tablaPrincipal tbody');

    tbody?.addEventListener('click', e => {
        const fila = e.target.closest('tr');
        if (!fila || fila.classList.contains('filaVacia')) return;
        tbody.querySelectorAll('tr').forEach(r => r.classList.remove('selected'));
        fila.classList.add('selected');
    });

});