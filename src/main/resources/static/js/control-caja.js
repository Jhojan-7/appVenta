// Ocurre cada vez que el usuario escribe en el input del monto físico
function calculateArqueoDifference(montoEsperadoSistema) {
    const fisicoInput = document.getElementById('cierre-monto-fisico');
    const diferenciaInput = document.getElementById('cierre-diferencia');
    const justificacionContainer = document.getElementById('justificacion-container');
    const justificacionInput = document.getElementById('cierre-justificacion');

    // Convertimos el valor ingresado a decimal
    const fisico = parseFloat(fisicoInput.value) || 0;
    // Calculamos la diferencia matemática en caliente
    const diferencia = fisico - montoEsperadoSistema;

    // Pintamos el resultado en el campo de solo lectura
    diferenciaInput.value = "S/. " + diferencia.toFixed(2);

    // Si hay un descuadre (dinero de más o de menos), obligamos a justificar
    if (diferencia !== 0) {
        justificacionContainer.style.display = 'block';
        justificacionInput.required = true;

        // Cambiamos el color para alertar al usuario
        if (diferencia < 0) {
            diferenciaInput.style.color = '#ef4444'; // Rojo si falta dinero (Faltante)
        } else {
            diferenciaInput.style.color = '#f59e0b'; // Ámbar si sobra dinero (Sobrante)
        }
    } else {
        // Si está exacto, ocultamos la justificación
        justificacionContainer.style.display = 'none';
        justificacionInput.required = false;
        justificacionInput.value = '';
        diferenciaInput.style.color = '#10b981'; // Verde si cuadra perfectamente
    }
}