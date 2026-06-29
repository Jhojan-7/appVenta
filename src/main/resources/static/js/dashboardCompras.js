/* ==========================================================
   Compra.js
   Lógica específica del módulo unificado Maestro-Detalle de Compras.
   ========================================================== */

document.addEventListener('DOMContentLoaded', () => {

    /* ========= Inicializar búsqueda ========= */
    if (typeof iniciar_busqueda === 'function') {
        iniciar_busqueda('entrada_busqueda', 'tabla_principal', 'contador_busqueda');
    }

    /* ========= Referencias: Formulario Maestro (Cabecera) ========= */
    const fFecha      = document.getElementById('fFecha');
    const fProveedor  = document.getElementById('fProveedor');
    const fSubTotal   = document.getElementById('fSubTotal');
    const btnGuardar  = document.getElementById('btnGuardar') || document.querySelector('button[form="form_compra"]');

    /* ========= Referencias: Formulario Detalle (Items) ========= */
    const fProducto   = document.getElementById('fProducto');
    const fCantidad   = document.getElementById('fCantidad');
    const fPrecioUnit = document.getElementById('fPrecioUnit');
    const formDetalle = document.getElementById('form_detalle');
    const btnAgregar  = formDetalle ? formDetalle.querySelector('button[type="submit"]') : null;


    /* ========= Validación: Formulario Maestro ========= */
    function verificarCamposMaestro() {
        if (!fFecha || !fProveedor || !fSubTotal || !btnGuardar) return;

        const tieneFecha     = fFecha.value.trim() !== '';
        const tieneProveedor = fProveedor.value.trim() !== '';
        const tieneSubTotal  = fSubTotal.value.trim() !== '' && parseFloat(fSubTotal.value) >= 0;

        // Habilita el botón de la cabecera si los datos globales están listos
        btnGuardar.disabled = !(tieneFecha && tieneProveedor && tieneSubTotal);
    }

    if (fFecha)     fFecha.addEventListener('input', verificarCamposMaestro);
    if (fProveedor) fProveedor.addEventListener('change', verificarCamposMaestro);
    if (fSubTotal)  fSubTotal.addEventListener('input', verificarCamposMaestro);


    /* ========= Validación: Formulario Detalle ========= */
    function verificarCamposDetalle() {
        if (!fProducto || !fCantidad || !fPrecioUnit || !btnAgregar) return;

        const tieneProducto   = fProducto.value.trim() !== '';
        const tieneCantidad   = fCantidad.value.trim() !== '' && parseInt(fCantidad.value) > 0;
        const tienePrecioUnit = fPrecioUnit.value.trim() !== '' && parseFloat(fPrecioUnit.value) >= 0;

        // Habilita el botón "Agregar Item" solo si el producto y montos son válidos
        btnAgregar.disabled = !(tieneProducto && tieneCantidad && tienePrecioUnit);
    }

    if (fProducto)   fProducto.addEventListener('change', verificarCamposDetalle);
    if (fCantidad)   fCantidad.addEventListener('input', verificarCamposDetalle);
    if (fPrecioUnit) fPrecioUnit.addEventListener('input', verificarCamposDetalle);


    /* ========= Inicialización y Carga Inicial ========= */
    // Ejecutar ambas verificaciones al cargar la página
    verificarCamposMaestro();
    verificarCamposDetalle();


    /* ========= Selección visual de filas (Historial) ========= */
    const tbody = document.querySelector('#tabla_principal tbody');

    if (tbody) {
        tbody.addEventListener('click', e => {
            const fila = e.target.closest('tr');

            if (!fila || fila.classList.contains('fila_vacia')) return;

            tbody.querySelectorAll('tr').forEach(r => r.classList.remove('selected'));
            fila.classList.add('selected');
        });
    }

});