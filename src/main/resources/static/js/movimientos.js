// Listener opcional para confirmar transacciones grandes antes de enviar a Java
document.getElementById('form-movimiento')?.addEventListener('submit', function(e) {
    const monto = parseFloat(document.getElementById('mov-monto').value) || 0;
    if (monto > 500) {
        const confirmar = confirm(`¿Está seguro de registrar este movimiento excepcional por el monto de S/. ${monto.toFixed(2)}?`);
        if (!confirmar) {
            e.preventDefault(); // Cancela el envío al controlador si el usuario dice NO
        }
    }
});