document.addEventListener('DOMContentLoaded', function () {
    const selectTipo = document.getElementById('tipoDocumento.idTipoDocumento');
    const inputDoc = document.getElementById('numeroDoc');
    const form = inputDoc ? inputDoc.closest('form') : null;

    if (!selectTipo || !inputDoc) return;

    function longitudRequerida() {
        if (selectTipo.value === "1") return 8;
        if (selectTipo.value === "2") return 11;
        return null;
    }

    function ajustarLimites() {
        const valorSeleccionado = selectTipo.value;

        if (valorSeleccionado === "1") {
            inputDoc.maxLength = 8;
            inputDoc.placeholder = "Ej: 74567891 (8 dígitos)";
        } else if (valorSeleccionado === "2") {
            inputDoc.maxLength = 11;
            inputDoc.placeholder = "Ej: 20123456789 (11 dígitos)";
        } else {
            inputDoc.maxLength = 15;
            inputDoc.placeholder = "Número de documento";
        }

        validarLongitud();
    }

    function validarLongitud() {
        const requerida = longitudRequerida();

        if (!requerida) {
            inputDoc.setCustomValidity('');
            inputDoc.classList.remove('is-invalid');
            return true;
        }

        if (inputDoc.value.length !== requerida) {
            inputDoc.setCustomValidity(
                `El número de documento debe tener exactamente ${requerida} dígitos.`
            );
            inputDoc.classList.add('is-invalid');
            return false;
        }

        inputDoc.setCustomValidity('');
        inputDoc.classList.remove('is-invalid');
        return true;
    }

    inputDoc.addEventListener('input', function () {
        this.value = this.value.replace(/[^0-9]/g, '');
        validarLongitud();
    });

    inputDoc.addEventListener('blur', validarLongitud);

    selectTipo.addEventListener('change', function() {
        inputDoc.value = ""; // Limpia el campo para evitar que queden residuos
        ajustarLimites();
        inputDoc.focus();
    });

    if (form) {
        form.addEventListener('submit', function (e) {
            if (!validarLongitud()) {
                e.preventDefault();
                inputDoc.reportValidity();
            }
        });
    }

    ajustarLimites();
});