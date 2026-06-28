/* ==========================================================
   Producto.js
   Lógica específica del módulo de productos.
   ========================================================== */

document.addEventListener('DOMContentLoaded', () => {

    /* ========= Inicializar búsqueda ========= */
    if (typeof iniciar_busqueda === 'function')
        iniciar_busqueda('entrada_busqueda', 'tabla_principal', 'contador_busqueda');


    /* ========= Referencias del formulario ========= */
    const fNombre = document.querySelector('[name="nombreProducto"]'),
        fPrecioCompra = document.querySelector('[name="precioCompra"]'),
        fPrecioVenta = document.querySelector('[name="precioVenta"]'),
        btnGuardar = document.getElementById('btnGuardar');


    /* ========= Validación del formulario ========= */
    function verificarCampos() {

        if (!fNombre || !fPrecioCompra || !fPrecioVenta || !btnGuardar) return;

        const tieneNombre = fNombre.value.trim() !== '',
            tienePrecioC = fPrecioCompra.value.trim() !== '' && parseFloat(fPrecioCompra.value) >= 0,
            tienePrecioV = fPrecioVenta.value.trim() !== '' && parseFloat(fPrecioVenta.value) >= 0;

        btnGuardar.disabled = !(tieneNombre && tienePrecioC && tienePrecioV);

    }

    fNombre?.addEventListener('input', verificarCampos);
    fPrecioCompra?.addEventListener('input', verificarCampos);
    fPrecioVenta?.addEventListener('input', verificarCampos);

    verificarCampos();


    /* ========= Selección visual de filas ========= */
    const tbody = document.querySelector('#tabla_principal tbody');

    tbody?.addEventListener('click', e => {

        const fila = e.target.closest('tr');

        if (!fila || fila.classList.contains('fila_vacia')) return;

        tbody.querySelectorAll('tr')
            .forEach(r => r.classList.remove('selected'));

        fila.classList.add('selected');

    });

});