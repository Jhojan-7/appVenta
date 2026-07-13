/* ==========================================================
   compra.js
   ========================================================== */

document.addEventListener('DOMContentLoaded', () => {

    /* ========= Inicializar búsqueda ========= */
    if (typeof iniciarBusqueda === 'function') {
        iniciarBusqueda('entradaBusqueda', 'tablaPrincipal', 'contadorBusqueda');
    }

    /* ========= Referencias cabecera ========= */
    const fFecha      = document.getElementById('fFecha');
    const fProveedor  = document.getElementById('fProveedor');
    const fSubTotal   = document.getElementById('fSubTotal');
    const fIGV        = document.getElementById('fIGV');
    const fTotal      = document.getElementById('fTotal');

    /* ========= Auto-cálculo IGV y Total ========= */
    if (fSubTotal) {
        fSubTotal.addEventListener('input', () => {
            const st  = parseFloat(fSubTotal.value) || 0;
            const igv = +(st * 0.18).toFixed(2);
            if (fIGV)   fIGV.value   = igv.toFixed(2);
            if (fTotal) fTotal.value = (st + igv).toFixed(2);
        });
    }

    /* ========= Referencias detalle ========= */
    const fProducto   = document.getElementById('fProducto');
    const fCantidad   = document.getElementById('fCantidad');
    const fPrecioUnit = document.getElementById('fPrecioUnit');
    const fTotalDet   = document.getElementById('fTotalDetalle');

    /* ========= Auto-cálculo total item ========= */
    function recalcTotalItem() {
        const c = parseFloat(fCantidad?.value)   || 0;
        const p = parseFloat(fPrecioUnit?.value) || 0;
        if (fTotalDet) fTotalDet.value = (c * p).toFixed(2);
    }

    fCantidad?.addEventListener('input',   recalcTotalItem);
    fPrecioUnit?.addEventListener('input', recalcTotalItem);

    /* ========= Validación visual cabecera — NO deshabilita el botón ========= */
    function marcarBorde(campo) {
        if (!campo) return;
        campo.style.borderColor = campo.value.trim() === '' ? 'var(--rojo, #e53e3e)' : '';
    }

    fFecha?.addEventListener('input',    () => marcarBorde(fFecha));
    fProveedor?.addEventListener('change', () => marcarBorde(fProveedor));
    fSubTotal?.addEventListener('input', () => marcarBorde(fSubTotal));

    /* ========= Selección visual de filas ========= */
    const tbody = document.querySelector('#tablaPrincipal tbody');

    tbody?.addEventListener('click', e => {
        const fila = e.target.closest('tr');
        if (!fila || fila.classList.contains('filaVacia')) return;
        tbody.querySelectorAll('tr').forEach(r => r.classList.remove('selected'));
        fila.classList.add('selected');
    });

});