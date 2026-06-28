/* ==========================================================
   EstadoProducto.js
   Lógica específica del módulo de Estados de Productos.
   ========================================================== */

document.addEventListener('DOMContentLoaded', () => {

    /* ========= Inicializar búsqueda ========= */
    if (typeof iniciar_busqueda === 'function') {
        iniciar_busqueda('entrada_busqueda', 'tabla_principal', 'contador_busqueda');
    }

    /* ========= Referencias del formulario ========= */
    // Mapeado para el atributo 'name="estado"' generado por th:field="*{estado}"
    const fEstado    = document.querySelector('[name="estado"]');
    const btnGuardar = document.getElementById('btnGuardar');

    /* ========= Validación del formulario ========= */
    function verificarCampos() {
        if (!fEstado || !btnGuardar) return;

        // Regla de negocio: El campo de estado no debe estar vacío
        const tieneEstado = fEstado.value.trim() !== '';

        // Habilita o deshabilita el botón según la validación
        btnGuardar.disabled = !tieneEstado;
    }

    // Escuchador de eventos para validación en tiempo real
    if (fEstado) {
        fEstado.addEventListener('input', verificarCampos);
    }

    // Ejecución inicial para controlar el estado del botón al cargar la página
    verificarCampos();

    /* ========= Selección visual de filas ========= */
    const tbody = document.querySelector('#tabla_principal tbody');

    if (tbody) {
        tbody.addEventListener('click', e => {
            const fila = e.target.closest('tr');

            // Ignorar clics fuera de las filas reales o en la fila vacía
            if (!fila || fila.classList.contains('fila_vacia')) return;

            // Limpiar selección previa y marcar la fila seleccionada
            tbody.querySelectorAll('tr').forEach(r => r.classList.remove('selected'));
            fila.classList.add('selected');
        });
    }

});