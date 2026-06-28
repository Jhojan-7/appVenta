/* ==========================================================
   CalidadProducto.js
   Lógica específica del módulo de Calidad de Productos.
   ========================================================== */

document.addEventListener('DOMContentLoaded', () => {

    /* ========= Inicializar búsqueda ========= */
    if (typeof iniciar_busqueda === 'function') {
        iniciar_busqueda('entrada_busqueda', 'tabla_principal', 'contador_busqueda');
    }

    /* ========= Referencias del formulario ========= */
    // Mapeado tanto para el name nativo de Thymeleaf (calidadProducto.descripcion o descripcion)
    const fDescripcion = document.querySelector('[name="descripcion"]');
    const btnGuardar   = document.getElementById('btnGuardar');

    /* ========= Validación del formulario ========= */
    function verificarCampos() {
        if (!fDescripcion || !btnGuardar) return;

        // Regla de negocio: La descripción no debe estar vacía
        const tieneDescripcion = fDescripcion.value.trim() !== '';

        // El botón se habilita únicamente si pasa la validación
        btnGuardar.disabled = !tieneDescripcion;
    }

    // Escuchador de eventos para validación en tiempo real
    if (fDescripcion) {
        fDescripcion.addEventListener('input', verificarCampos);
    }

    // Ejecución inicial para controlar el estado del botón al cargar la página (ej: en modo edición)
    verificarCampos();

    /* ========= Selección visual de filas ========= */
    const tbody = document.querySelector('#tabla_principal tbody');

    if (tbody) {
        tbody.addEventListener('click', e => {
            const fila = e.target.closest('tr');

            // Ignorar clics fuera de las filas o en la fila indicadora de tabla vacía
            if (!fila || fila.classList.contains('fila_vacia')) return;

            // Limpiar selección previa y marcar la fila actual
            tbody.querySelectorAll('tr').forEach(r => r.classList.remove('selected'));
            fila.classList.add('selected');
        });
    }

});