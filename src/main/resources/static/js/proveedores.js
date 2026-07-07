document.addEventListener('DOMContentLoaded', function () {
    // Selectores de los elementos del formulario generados por Thymeleaf
    const selectTipo = document.getElementById('tipoDocumento.idTipoDocumento');
    const inputDoc = document.getElementById('numeroDoc');

    // Si los elementos no existen en la vista actual, detenemos la ejecución
    if (!selectTipo || !inputDoc) return;

    // Función para cambiar dinámicamente la longitud máxima y el placeholder
    function ajustarLimites() {
        const valorSeleccionado = selectTipo.value;

        if (valorSeleccionado === "1") { // ID 1: DNI (Ajustar según tu BD)
            inputDoc.maxLength = 8;
            inputDoc.placeholder = "Ej: 74567891 (8 dígitos)";
        } else if (valorSeleccionado === "2") { // ID 2: RUC (Ajustar según tu BD)
            inputDoc.maxLength = 11;
            inputDoc.placeholder = "Ej: 20123456789 (11 dígitos)";
        } else {
            inputDoc.maxLength = 15;
            inputDoc.placeholder = "Número de documento";
        }
    }

    // Evento para restringir la entrada por teclado: SOLO NÚMEROS
    inputDoc.addEventListener('input', function () {
        this.value = this.value.replace(/[^0-9]/g, '');
    });

    // Evento que se dispara al cambiar la selección del Tipo de Documento
    selectTipo.addEventListener('change', function() {
        inputDoc.value = ""; // Limpia el campo para evitar que queden residuos
        ajustarLimites();
        inputDoc.focus();
    });

    // Se ejecuta al cargar la página (mantiene la consistencia si es una edición o recarga)
    ajustarLimites();
});
