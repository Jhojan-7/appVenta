/* ==========================================================
   tipo_documento.js
   ========================================================== */

document.addEventListener('DOMContentLoaded', () => {

    /* ========= Inicializar búsqueda global si existe ========= */
    if (typeof iniciarBusqueda === 'function') {
        iniciarBusqueda('entradaBusqueda', 'tablaPrincipal', 'contadorBusqueda');
    }

    /* ========= Referencias del Formulario ========= */
    const fDescripcion = document.querySelector('[name="descripcion"]');
    const btnSubmit    = document.querySelector('#formTipoDocumento button[type="submit"]');

    /* ========= Validación Visual — Sin bloquear el botón ========= */
    function verificarCampos() {
        if (!fDescripcion || !btnSubmit) return;
        const vacio = fDescripcion.value.trim() === '';
        fDescripcion.style.borderColor = vacio ? 'var(--peligro, #ef4444)' : '';
    }

    if (fDescripcion) {
        fDescripcion.addEventListener('input', verificarCampos);
    }

    /* ========= Selección visual de filas (Click Simple) ========= */
    const tbody = document.querySelector('#tablaPrincipal tbody');
    if (tbody) {
        tbody.addEventListener('click', e => {
            const fila = e.target.closest('tr');
            if (!fila || fila.classList.contains('filaVacia')) return;

            // Remover selección previa y añadir a la fila actual
            tbody.querySelectorAll('tr').forEach(r => r.classList.remove('selected'));
            fila.classList.add('selected');
        });
    }

});