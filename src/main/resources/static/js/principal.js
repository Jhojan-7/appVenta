/* ==========================================================
   principal.js
   Utilidades compartidas para todos los módulos del sistema.
   ========================================================== */

/* ========= Notificaciones (Toast) ========= */
function mostrarNotificacion(msg, type = 'info') {
    const notificacion = document.getElementById('notificacion') || document.getElementById('toast');
    if (!notificacion) return;

    notificacion.textContent = msg;
    notificacion.className = `show ${type}`;

    clearTimeout(notificacion._timer);
    notificacion._timer = setTimeout(() => {
        notificacion.className = '';
    }, 3200);
}

function showToast(msg, type = 'info') {
    mostrarNotificacion(msg, type);
}

/* ========= Búsqueda dinámica en tablas ========= */
function iniciarBusqueda(idEntrada, idTabla, idContador) {

    const entrada = document.getElementById(idEntrada);
    const cuerpo = document.querySelector(`#${idTabla} tbody`);
    const contador = document.getElementById(idContador);

    if (!entrada || !cuerpo) return;

    function actualizar() {
        const consulta = entrada.value.toLowerCase().trim();
        let visibles = 0;

        cuerpo.querySelectorAll('tr:not(.filaVacia)').forEach(fila => {

            const coincide = consulta === '' ||
                fila.textContent.toLowerCase().includes(consulta);

            fila.style.display = coincide ? '' : 'none';

            if (coincide) visibles++;
        });

        if (!contador) return;

        const spanInterno = contador.querySelector('span');

        if (spanInterno)
            spanInterno.textContent = visibles;
        else
            contador.textContent = `${visibles} registro(s)`;
    }

    entrada.addEventListener('input', actualizar);
    actualizar();
}

/* ========= Animación de contadores ========= */
function animarContador(elemento, objetivo) {

    if (!elemento) return;

    const inicio = parseInt(elemento.textContent) || 0;
    const duracion = 600;

    const paso = marca => {

        if (!paso.inicioTiempo)
            paso.inicioTiempo = marca;

        const progreso = Math.min(
            (marca - paso.inicioTiempo) / duracion,
            1
        );

        elemento.textContent = Math.round(
            inicio + (objetivo - inicio) * progreso
        );

        if (progreso < 1)
            requestAnimationFrame(paso);
    };

    requestAnimationFrame(paso);
}