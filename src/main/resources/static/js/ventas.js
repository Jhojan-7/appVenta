let carrito = [];

document.addEventListener("DOMContentLoaded", () => {
    // Escuchar el Enter en el documento de clientes para realizar la búsqueda monolítica local
    const txtDoc = document.getElementById("txt-documento-cliente");
    if (txtDoc) {
        txtDoc.addEventListener("keypress", function(e) {
            if (e.key === "Enter") {
                e.preventDefault();
                buscarClienteLocal(txtDoc.value);
            }
        });
    }

    // Ocultar los paneles de resultados flotantes al hacer clic en cualquier otra parte
    document.addEventListener("click", (e) => {
        if (!e.target.closest(".search-box")) {
            const resProd = document.getElementById("productos-results");
            if (resProd) resProd.style.display = "none";
        }
    });

    // Inicializar totales
    repintarTablaCarrito();
});

// Extraer catálogos del DOM inyectados por el backend monolítico
function obtenerCatalogoProductos() {
    const contenedorData = document.getElementById("data-catalogo-compartido");
    if (!contenedorData) return [];
    try {
        return JSON.parse(contenedorData.getAttribute("data-productos") || "[]");
    } catch (e) {
        console.error("Error al procesar el catálogo de productos", e);
        return [];
    }
}

function obtenerCatalogoClientes() {
    const contenedorData = document.getElementById("data-catalogo-compartido");
    if (!contenedorData) return [];
    try {
        return JSON.parse(contenedorData.getAttribute("data-clientes") || "[]");
    } catch (e) {
        console.error("Error al procesar el catálogo de clientes", e);
        return [];
    }
}

// BÚSQUEDA DE PRODUCTOS (LOCAL EN MEMORIA)
function buscarProductoLocal(term) {
    const lista = document.getElementById("productos-results");
    if (!lista) return;

    const filtro = term.trim().toLowerCase();
    if (filtro.length < 2) {
        lista.style.display = "none";
        return;
    }

    const productos = obtenerCatalogoProductos();
    const resultados = productos.filter(p =>
        p.nombreProducto.toLowerCase().includes(filtro) ||
        p.idProducto.toString().includes(filtro)
    );

    lista.innerHTML = "";
    if (resultados.length === 0) {
        lista.innerHTML = "<div style='padding:10px; color:#64748b;'>Sin resultados coincidentes</div>";
        lista.style.display = "block";
        return;
    }

    resultados.forEach(p => {
        const div = document.createElement("div");
        div.className = "result-item";
        div.innerHTML = `
            <div>
                <strong>${p.nombreProducto}</strong><br>
                <small style='color:#64748b;'>ID: ${p.idProducto} | Stock: ${p.stockActual}</small>
            </div>
            <span style='font-weight:bold;'>S/. ${p.precioVenta.toFixed(2)}</span>
        `;
        div.onclick = () => {
            insertarAlCarrito(p);
            lista.style.display = "none";
            document.getElementById("txt-buscar-producto").value = "";
        };
        lista.appendChild(div);
    });
    lista.style.display = "block";
}

// BÚSQUEDA DE CLIENTES (LOCAL EN MEMORIA SIN API REST)
function buscarClienteLocal(doc) {
    const txtDoc = doc.trim();
    const lbl = document.getElementById("lbl-nombre-cliente");
    const hidClienteId = document.getElementById("hid-cliente-id");

    if (txtDoc === "00000000" || txtDoc === "") {
        hidClienteId.value = "";
        lbl.innerText = "Cliente Genérico (Anónimo)";
        lbl.style.color = "#10b981";
        return;
    }

    const clientes = obtenerCatalogoClientes();
    // Buscar coincidencia por el número de documento corporativo (dni o ruc)
    const encontrado = clientes.find(c => c.numeroDocumento === txtDoc || c.idProducto?.toString() === txtDoc);

    if (!encontrado) {
        lbl.innerText = "Cliente no encontrado en el sistema local.";
        lbl.style.color = "#ef4444";
        hidClienteId.value = "";
    } else {
        hidClienteId.value = encontrado.idCliente;
        lbl.innerText = `Cliente: ${encontrado.nombres} ${encontrado.apellidos}`;
        lbl.style.color = "#3b82f6";
    }
}

function insertarAlCarrito(producto) {
    const existente = carrito.find(item => item.idProducto === producto.idProducto);
    if (existente) {
        if (existente.cantidad >= producto.stockActual) {
            alert("Atención: Ha alcanzado el límite de stock disponible de este producto.");
            return;
        }
        existente.cantidad++;
    } else {
        if (producto.stockActual <= 0) {
            alert("Operación inválida: El artículo seleccionado se encuentra agotado.");
            return;
        }
        carrito.push({
            idProducto: producto.idProducto,
            nombre: producto.nombreProducto,
            precio: producto.precioVenta,
            stock: producto.stockActual,
            cantidad: 1
        });
    }
    repintarTablaCarrito();
}

function cambiarCantidad(index, valor) {
    const cant = parseInt(valor);
    const item = carrito[index];
    if (isNaN(cant) || cant <= 0) {
        quitarDelCarrito(index);
        return;
    }
    if (cant > item.stock) {
        alert("La cantidad requerida supera las existencias físicas en el almacén.");
        item.cantidad = item.stock;
    } else {
        item.cantidad = cant;
    }
    repintarTablaCarrito();
}

function quitarDelCarrito(index) {
    carrito.splice(index, 1);
    repintarTablaCarrito();
}

function repintarTablaCarrito() {
    const tbody = document.querySelector("#tabla-carrito tbody");
    if (!tbody) return;
    tbody.innerHTML = "";
    let total = 0;

    carrito.forEach((item, idx) => {
        const sub = item.precio * item.cantidad;
        total += sub;
        const tr = document.createElement("tr");
        tr.innerHTML = `
            <td>${item.idProducto}</td>
            <td><strong>${item.nombre}</strong></td>
            <td>S/. ${item.precio.toFixed(2)}</td>
            <td style='text-align:center;'>
                <input type='number' value='${item.cantidad}' onchange='cambiarCantidad(${idx}, this.value)' class='form-control' style='width:70px; text-align:center; padding:4px;'>
            </td>
            <td style='font-weight:bold;'>S/. ${sub.toFixed(2)}</td>
            <td style='text-align:center;'>
                <button type='button' onclick='quitarDelCarrito(${idx})' style='background:none;border:none;cursor:pointer;'>❌</button>
            </td>
        `;
        tbody.appendChild(tr);
    });

    const subtotalBase = total / 1.18;
    const igv = total - subtotalBase;

    document.getElementById("lbl-subtotal").innerText = `S/. ${subtotalBase.toFixed(2)}`;
    document.getElementById("hid-subtotal").value = subtotalBase.toFixed(2);
    document.getElementById("lbl-igv").innerText = `S/. ${igv.toFixed(2)}`;
    document.getElementById("hid-igv").value = igv.toFixed(2);
    document.getElementById("lbl-total").innerText = `S/. ${total.toFixed(2)}`;
    document.getElementById("hid-total").value = total.toFixed(2);

    calcularVueltoTiempoReal();
}

function calcularVueltoTiempoReal() {
    const total = parseFloat(document.getElementById("hid-total").value) || 0;
    const recibido = parseFloat(document.getElementById("num-monto-recibido").value) || 0;
    const vuelto = recibido - total;
    const lbl = document.getElementById("lbl-vuelto");
    const hidVuelto = document.getElementById("hid-vuelto");

    if (vuelto < 0) {
        lbl.innerText = "Monto Insuficiente";
        lbl.style.color = "#ef4444";
        hidVuelto.value = "0.00";
    } else {
        lbl.innerText = `S/. ${vuelto.toFixed(2)}`;
        lbl.style.color = "#f59e0b";
        hidVuelto.value = Math.max(0, vuelto).toFixed(2);
    }
}

function evaluarTipoComprobante() {
    const sel = document.getElementById("sel-tipo-comprobante");
    if (!sel) return;
    const nombreComp = sel.options[sel.selectedIndex].getAttribute("data-nombre");
    const txtDoc = document.getElementById("txt-documento-cliente");
    const lbl = document.getElementById("lbl-nombre-cliente");

    if (nombreComp !== "BOLETA_SIMPLE" && txtDoc.value === "00000000") {
        txtDoc.value = "";
        lbl.innerText = "Este comprobante requiere registrar un cliente válido.";
        lbl.style.color = "#ef4444";
    }
}

function prepararDetallesAntesDeEnviar(event) {
    if (carrito.length === 0) {
        event.preventDefault();
        alert("No se puede procesar una transacción sin artículos en la canasta.");
        return;
    }
    const total = parseFloat(document.getElementById("hid-total").value) || 0;
    const recibido = parseFloat(document.getElementById("num-monto-recibido").value) || 0;
    if (recibido < total) {
        event.preventDefault();
        alert("El importe recibido en caja es inferior al monto total requerido.");
        return;
    }

    const contenedor = document.getElementById("contenedor-detalles-ocultos");
    contenedor.innerHTML = "";

    carrito.forEach((item, index) => {
        contenedor.innerHTML += `
            <input type="hidden" name="detalles[${index}].producto.idProducto" value="${item.idProducto}" />
            <input type="hidden" name="detalles[${index}].cantidad" value="${item.cantidad}" />
            <input type="hidden" name="detalles[${index}].precioUnitario" value="${item.precio}" />
            <input type="hidden" name="detalles[${index}].subtotal" value="${(item.precio * item.cantidad).toFixed(2)}" />
        `;
    });
}