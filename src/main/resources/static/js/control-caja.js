// Ocurre cada vez que el usuario escribe en el input del monto físico
function calculateArqueoDifference(montoEsperado) {
    const fisicoInput = document.getElementById('cierre-monto-fisico');
    const diferenciaInput = document.getElementById('cierre-diferencia');

    if (!fisicoInput || !diferenciaInput) return;

    const fisico = parseFloat(fisicoInput.value) || 0;
    const diferencia = fisico - parseFloat(montoEsperado);

    diferenciaInput.value = "S/. " + diferencia.toFixed(2);

    if (diferencia < 0) {
        diferenciaInput.style.color = '#dc2626'; // Rojo si falta
    } else if (diferencia > 0) {
        diferenciaInput.style.color = '#f59e0b'; // Ámbar si sobra
    } else {
        diferenciaInput.style.color = '#10b981'; // Verde si está exacto
    }
}