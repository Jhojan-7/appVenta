/* ==========================================================
   compras.js
   ========================================================== */

document.addEventListener('DOMContentLoaded', () => {

    /* ========= Inicializar búsqueda de la tabla principal ========= */
    if (typeof iniciarBusqueda === 'function') {
        iniciarBusqueda('entradaBusqueda', 'tablaPrincipal', 'contadorBusqueda');
    }

    /* ========= Referencias ========= */
    const inputBuscarProducto = document.querySelector('#dProductoInput');
    const selectProducto      = document.querySelector('#dProducto');        // hidden: idProducto
    const productoNombreOculto= document.querySelector('#dProductoNombre');  // hidden: nombre
    const listaProductos      = document.querySelector('#listaProductos');
    const opciones             = Array.from(document.querySelectorAll('.opcionProducto'));

    const inputCantidad = document.querySelector('#dCantidad');
    const inputPrecio   = document.querySelector('#dPrecioUnitario');
    const btnAgregar    = document.querySelector('#btnAgregarDetalle');
    const cuerpoDetalle = document.querySelector('#cuerpoDetalle');
    const filaVacia     = document.querySelector('#filaDetalleVacia');
    const detalleOculto = document.querySelector('#detalleOculto');

    const mostrarSubTotal = document.querySelector('#mostrarSubTotal');
    const mostrarIgv      = document.querySelector('#mostrarIgv');
    const mostrarTotal    = document.querySelector('#mostrarTotal');
    const fSubTotal       = document.querySelector('#fSubTotal');
    const fIgv            = document.querySelector('#fIgv');
    const fMontoTotal      = document.querySelector('#fMontoTotal');

    const btnNuevo    = document.querySelector('#btnNuevo');
    const btnCancelar = document.querySelector('#btnCancelar');

    let detalles = []; // [{idProducto, nombre, cantidad, precioUnitario, total}]

    /* ========= Filtrar productos al escribir ========= */
    inputBuscarProducto?.addEventListener('input', () => {
        const consulta = inputBuscarProducto.value.toLowerCase().trim();
        let hayVisibles = false;

        // Si el usuario edita el texto, invalidamos la selección previa
        selectProducto.value = '';
        productoNombreOculto.value = '';
        inputPrecio.value = '';

        opciones.forEach(op => {
            const coincide = op.textContent.toLowerCase().includes(consulta);
            op.style.display = coincide ? '' : 'none';
            if (coincide) hayVisibles = true;
        });

        listaProductos.style.display = (consulta.length > 0 && hayVisibles) ? 'block' : 'none';
    });

    inputBuscarProducto?.addEventListener('focus', () => {
        if (inputBuscarProducto.value.trim() !== '') {
            listaProductos.style.display = 'block';
        }
    });

    /* ========= Elegir un producto de la lista ========= */
    listaProductos?.addEventListener('click', e => {
        const opcion = e.target.closest('.opcionProducto');
        if (!opcion) return;

        const nombre = opcion.textContent.trim();
        const precio = opcion.dataset.precio;

        inputBuscarProducto.value = nombre;
        selectProducto.value = opcion.dataset.id;
        productoNombreOculto.value = nombre;
        inputPrecio.value = precio ? Number(precio).toFixed(2) : '';

        listaProductos.style.display = 'none';
    });

    /* ========= Cerrar la lista al hacer clic fuera ========= */
    document.addEventListener('click', e => {
        if (!e.target.closest('.buscadorProducto')) {
            listaProductos.style.display = 'none';
        }
    });

    /* ========= Agregar producto al detalle ========= */
    btnAgregar?.addEventListener('click', () => {
        const idProducto = selectProducto.value;
        const nombre = productoNombreOculto.value;
        const cantidad = parseInt(inputCantidad.value, 10);
        const precioUnitario = parseFloat(inputPrecio.value);

        if (!idProducto) {
            alert('Seleccione un producto de la lista.');
            return;
        }
        if (!cantidad || cantidad <= 0) {
            alert('La cantidad debe ser mayor a 0.');
            return;
        }
        if (isNaN(precioUnitario) || precioUnitario < 0) {
            alert('Ingrese un precio unitario válido.');
            return;
        }

        const total = cantidad * precioUnitario;

        detalles.push({ idProducto, nombre, cantidad, precioUnitario, total });

        renderizarDetalle();
        recalcularTotales();

        // Reset del buscador
        inputBuscarProducto.value = '';
        selectProducto.value = '';
        productoNombreOculto.value = '';
        inputCantidad.value = 1;
        inputPrecio.value = '';
    });

    /* ========= Renderizar tabla de detalle ========= */
    function renderizarDetalle() {
        cuerpoDetalle.innerHTML = '';

        if (detalles.length === 0) {
            cuerpoDetalle.appendChild(filaVacia);
            return;
        }

        detalles.forEach((d, index) => {
            const fila = document.createElement('tr');
            fila.innerHTML = `
                <td>${d.nombre}</td>
                <td>${d.cantidad}</td>
                <td>S/ ${d.precioUnitario.toFixed(2)}</td>
                <td>S/ ${d.total.toFixed(2)}</td>
                <td><button type="button" class="btn-action delete" data-index="${index}">Quitar</button></td>
            `;
            cuerpoDetalle.appendChild(fila);
        });
    }

    /* ========= Quitar un producto del detalle ========= */
    cuerpoDetalle?.addEventListener('click', e => {
        const btn = e.target.closest('button[data-index]');
        if (!btn) return;
        const index = parseInt(btn.dataset.index, 10);
        detalles.splice(index, 1);
        renderizarDetalle();
        recalcularTotales();
    });

    /* ========= Recalcular subtotal / igv / total ========= */
    function recalcularTotales() {
        const subTotal = detalles.reduce((acc, d) => acc + d.total, 0);
        const igv = subTotal * 0.18;
        const montoTotal = subTotal + igv;

        mostrarSubTotal.textContent = 'S/ ' + subTotal.toFixed(2);
        mostrarIgv.textContent = 'S/ ' + igv.toFixed(2);
        mostrarTotal.textContent = 'S/ ' + montoTotal.toFixed(2);

        fSubTotal.value = subTotal.toFixed(2);
        fIgv.value = igv.toFixed(2);
        fMontoTotal.value = montoTotal.toFixed(2);

        sincronizarCamposOcultos();
    }

    /* ========= Generar inputs ocultos para enviar el detalle al backend ========= */
    function sincronizarCamposOcultos() {
        detalleOculto.innerHTML = '';
        detalles.forEach((d, index) => {
            detalleOculto.innerHTML += `
                <input type="hidden" name="detalles[${index}].producto.idProducto" value="${d.idProducto}">
                <input type="hidden" name="detalles[${index}].cantidad" value="${d.cantidad}">
                <input type="hidden" name="detalles[${index}].precioUnitario" value="${d.precioUnitario}">
                <input type="hidden" name="detalles[${index}].total" value="${d.total}">
            `;
        });
    }

    /* ========= Validación antes de enviar ========= */
    document.querySelector('#formCompra')?.addEventListener('submit', e => {
        if (detalles.length === 0) {
            e.preventDefault();
            alert('Agregue al menos un producto a la compra.');
        }
    });

    /* ========= Botón Nuevo ========= */
    btnNuevo?.addEventListener('click', () => {
        window.location.href = '/compras';
    });

    /* ========= Botón Cancelar ========= */
    btnCancelar?.addEventListener('click', () => {
        window.location.href = '/compras';
    });

    /* ========= Selección visual de filas en la tabla principal ========= */
    const tbody = document.querySelector('#tablaPrincipal tbody');
    tbody?.addEventListener('click', e => {
        const fila = e.target.closest('tr');
        if (!fila || fila.classList.contains('filaVacia')) return;
        tbody.querySelectorAll('tr').forEach(r => r.classList.remove('selected'));
        fila.classList.add('selected');
    });

    recalcularTotales();
});