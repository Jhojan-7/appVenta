/* ==========================================================
   Categoria.js
   Lógica específica del módulo de Categorías.
   ========================================================== */

document.addEventListener('DOMContentLoaded', () => {

    /* ========= Inicializar búsqueda ========= */
    if (typeof iniciar_busqueda === 'function') {
        iniciar_busqueda('entrada_busqueda', 'tabla_principal', 'contador_busqueda');
    }

    /* ========= Referencias del formulario ========= */
    // Mapeado para el atributo 'name="nombre"' generado por th:field="*{nombre}"
    const fNombre    = document.querySelector('[name="nombre"]');
    const btnGuardar = document.getElementById('btnGuardar');

    /* ========= Validación del formulario ========= */
    function verificarCampos() {
        if (!fNombre || !btnGuardar) return;

        // Regla de negocio: El nombre de la categoría no debe estar vacío
        const tieneNombre = fNombre.value.trim() !== '';

        // Deshabilita o habilita el botón según la validación
        btnGuardar.disabled = !tieneNombre;
    }

    // Escuchador de eventos para validación en tiempo real
    if (fNombre) {
        fNombre.addEventListener('input', verificarCampos);
    }

    // Ejecución inicial para controlar el estado del botón al cargar (útil en edición)
    verificarCampos();

    /* ========= Selección visual de filas ========= */
    const tbody = document.querySelector('#tabla_principal tbody');

    if (tbody) {
        tbody.addEventListener('click', e => {
            const fila = e.target.closest('tr');

            // Ignorar clics en zonas vacías o en el aviso de "Sin registros"
            if (!fila || fila.classList.contains('fila_vacia')) return;

            // Limpiar selección previa y marcar la fila actual
            tbody.querySelectorAll('tr').forEach(r => r.classList.remove('selected'));
            fila.classList.add('selected');
        });
    }

});