/* ==========================================================
   app.js
   Utilidades compartidas para todos los módulos del sistema.
   ========================================================== */


/* ========= Notificaciones (Toast) ========= */
function mostrar_notificacion(msg, type = 'info') {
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
    mostrar_notificacion(msg, type);
}


/* ========= Búsqueda dinámica en tablas ========= */
function iniciar_busqueda(id_entrada, id_tabla, id_contador) {

    const entrada = document.getElementById(id_entrada);
    const cuerpo = document.querySelector(`#${id_tabla} tbody`);
    const contador = document.getElementById(id_contador);

    if (!entrada || !cuerpo) return;

    function actualizar() {

        const consulta = entrada.value.toLowerCase().trim();
        let visibles = 0;

        cuerpo.querySelectorAll('tr:not(.fila_vacia)').forEach(fila => {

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
function animar_contador(elemento, objetivo) {

    if (!elemento) return;

    const inicio = parseInt(elemento.textContent) || 0;
    const duracion = 600;

    const paso = marca => {

        if (!paso.inicio_tiempo)
            paso.inicio_tiempo = marca;

        const progreso = Math.min(
            (marca - paso.inicio_tiempo) / duracion,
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