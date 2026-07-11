document.getElementById('form-movimiento')?.addEventListener('submit', function(e) {
    const montoInput = document.getElementById('mov-monto');
    const tipoSelect = document.getElementById('mov-tipo'); // Asegúrate que este sea el ID de tu <select>

    if(!montoInput || !tipoSelect) return;

    const monto = parseFloat(montoInput.value) || 0;
    const tipo = tipoSelect.value.toUpperCase();
    const saldoActual = parseFloat(document.getElementById('hid-saldo-actual').value) || 0;

    // 1. Bloqueo inmediato si es EGRESO y no hay fondos
    if (tipo.includes("EGRESO") && monto > saldoActual) {
        e.preventDefault(); // Detiene el envío
        alert(`❌ OPERACIÓN DENEGADA\nNo puede retirar S/ ${monto.toFixed(2)} porque la caja solo tiene S/ ${saldoActual.toFixed(2)}.`);
        return;
    }

    // 2. Alerta de confirmación para montos grandes (Egresos o Ingresos)
    if (monto > 500) {
        const confirmar = confirm(`⚠️ ATENCIÓN\n¿Está totalmente seguro de registrar este movimiento excepcional por S/ ${monto.toFixed(2)}?`);
        if (!confirmar) {
            e.preventDefault(); // Cancela el envío si dice que NO
        }
    }
});