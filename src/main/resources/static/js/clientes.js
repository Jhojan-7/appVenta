function validarSoloNumeros(input) {
    if (input) input.value = input.value.replace(/[^0-9]/g, '');
}

function validarCelular(input) {
    if (!input) return;
    let valor = input.value.replace(/[^0-9]/g, '');
    if (valor.length > 0 && valor[0] !== '9') {
        valor = valor.substring(1); // descarta el primer dígito si no es 9
    }
    input.value = valor.slice(0, 9);
}

function actualizarTipoCliente() {
    const docInfo = document.getElementById('r-doc-info');
    if (!docInfo) return;

    const doc = docInfo.value.replace(/[^0-9]/g, '');
    const esEmpresa = doc.length === 11;

    const rowApellidos = document.getElementById('row-apellidos');
    const rowNombres = document.getElementById('row-nombres');
    const rowRazonSocial = document.getElementById('row-razonsocial');
    const ap = document.getElementById('r-ap');
    const am = document.getElementById('r-am');
    const nom = document.getElementById('r-nom');
    const rs = document.getElementById('r-rs');
    const lblNombre = document.getElementById('lbl-nombre');

    if (esEmpresa) {
        rowApellidos.classList.add('is-hidden');
        rowNombres.classList.add('is-hidden');
        rowRazonSocial.classList.remove('is-hidden');
        if (ap) ap.disabled = true;
        if (am) am.disabled = true;
        if (nom) { nom.disabled = true; nom.required = false; }
        if (rs) { rs.disabled = false; rs.required = true; }
    } else {
        rowApellidos.classList.remove('is-hidden');
        rowNombres.classList.remove('is-hidden');
        rowRazonSocial.classList.add('is-hidden');
        if (ap) ap.disabled = false;
        if (am) am.disabled = false;
        if (nom) { nom.disabled = false; nom.required = true; }
        if (rs) { rs.disabled = true; rs.required = false; }
    }
}

document.addEventListener('DOMContentLoaded', () => {
    const rDni = document.getElementById('r-dni');
    const rCel = document.getElementById('r-cel');
    const bGlobal = document.getElementById('b-global'); // ya NO se restringe a números

    if (rDni) rDni.addEventListener('input', function() { validarSoloNumeros(this); });
    if (rCel) rCel.addEventListener('input', function() { validarCelular(this); });

    actualizarTipoCliente(); // se ejecuta al cargar (modo edición o tras validar)
});