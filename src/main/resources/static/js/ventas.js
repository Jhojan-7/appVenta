// Variables globales de estado
let carrito = [];
let idClienteEncontrado = null;

/* ==========================================
   EVENTOS INICIALES Y RESTAURACIÓN DE SESIÓN
   ========================================== */
document.addEventListener("DOMContentLoaded", () => {
    const txtDocumentoCliente = document.getElementById("txt-documento-cliente");
    const selTipoComprobante = document.getElementById("sel-tipo-comprobante");

    // 1. AUTO-CARGAR TICKET DE VENTA RECIÉN PROCESADA
    const hidUltimaVenta = document.getElementById("hid-ultima-venta");
    if (hidUltimaVenta && hidUltimaVenta.value) {
        cargarRecibo(hidUltimaVenta.value);
    }

    // 2. Restaurar carrito y cliente si venimos de registrar uno nuevo
    const carritoGuardado = sessionStorage.getItem("carritoPendiente");
    if (carritoGuardado) {
        carrito = JSON.parse(carritoGuardado);
        repintarTablaCarrito();
        sessionStorage.removeItem("carritoPendiente");

        const docPendiente = sessionStorage.getItem("docPendiente");
        const tipoPendiente = sessionStorage.getItem("tipoComprobantePendiente");

        if (docPendiente && tipoPendiente) {
            selTipoComprobante.value = tipoPendiente;
            evaluarTipoComprobante();
            txtDocumentoCliente.value = docPendiente;
            ejecutarBusquedaCliente();

            sessionStorage.removeItem("docPendiente");
            sessionStorage.removeItem("tipoComprobantePendiente");
        }
    } else {
        // Carga normal: Evalúa el combo inicial
        evaluarTipoComprobante();
    }

    // 3. Evento para buscar con Enter
    if (txtDocumentoCliente) {
        txtDocumentoCliente.addEventListener("keypress", function(e) {
            if (e.key === "Enter") {
                e.preventDefault();
                ejecutarBusquedaCliente();
            }
        });

        // Evento para forzar SOLO números y limitar longitud
        txtDocumentoCliente.addEventListener("input", function(e) {
            this.value = this.value.replace(/\D/g, '');

            const nombreComp = selTipoComprobante.options[selTipoComprobante.selectedIndex].getAttribute("data-nombre").toUpperCase();
            const esFactura = nombreComp.includes("FACTURA");
            const esBoleta = nombreComp.includes("BOLETA") && !nombreComp.includes("SIMPLE");

            if (esBoleta && this.value.length > 8) {
                this.value = this.value.slice(0, 8);
            } else if (esFactura && this.value.length > 11) {
                this.value = this.value.slice(0, 11);
            }
        });
    }

    document.addEventListener("click", (e) => {
        if (!e.target.closest(".search-box")) {
            const resultados = document.getElementById("productos-results");
            if (resultados) resultados.style.display = "none";
        }
    });
});

/* ==========================================
   VALIDACIONES Y BÚSQUEDA DE CLIENTES
   ========================================== */

function evaluarTipoComprobante() {
    const sel = document.getElementById("sel-tipo-comprobante");
    if(!sel) return;

    const nombreComp = sel.options[sel.selectedIndex].getAttribute("data-nombre").toUpperCase();
    const txtDoc = document.getElementById("txt-documento-cliente");
    const lbl = document.getElementById("lbl-nombre-cliente");
    const hidCliente = document.getElementById("hid-cliente-id");

    // Lógica robusta que no depende de espacios o guiones
    const esBoletaSimple = nombreComp.includes("SIMPLE");
    const esFactura = nombreComp.includes("FACTURA");
    const esBoleta = nombreComp.includes("BOLETA") && !esBoletaSimple;

    if (esBoletaSimple) {
        txtDoc.value = "00000000";
        txtDoc.readOnly = true; // Bloquea el campo para que no se borre
        txtDoc.style.backgroundColor = "#f1f5f9";
        lbl.innerText = "Cargando cliente genérico...";
        lbl.style.color = "#f59e0b";

        // MAGIA: Ejecuta la búsqueda automáticamente, sin que el cajero haga nada
        ejecutarBusquedaCliente();
    } else {
        txtDoc.readOnly = false;
        txtDoc.style.backgroundColor = "#ffffff";

        // Si cambia a Factura o Boleta y estaba el 00000000, lo limpiamos
        if (txtDoc.value === "00000000") {
            txtDoc.value = "";
            hidCliente.value = "";
            hidCliente.removeAttribute("name");
        }

        if (esFactura) {
            txtDoc.setAttribute("maxlength", "11");
            lbl.innerText = "Requerido: Ingrese RUC (11 dígitos)";
        } else if (esBoleta) {
            txtDoc.setAttribute("maxlength", "8");
            lbl.innerText = "Requerido: Ingrese DNI (8 dígitos)";
        }
        lbl.style.color = "#ef4444";
    }
}

async function ejecutarBusquedaCliente() {
    const doc = document.getElementById("txt-documento-cliente").value.trim();
    const lbl = document.getElementById("lbl-nombre-cliente");
    const hidCliente = document.getElementById("hid-cliente-id");

    const sel = document.getElementById("sel-tipo-comprobante");
    const nombreComp = sel.options[sel.selectedIndex].getAttribute("data-nombre").toUpperCase();

    const esBoletaSimple = nombreComp.includes("SIMPLE");
    const esFactura = nombreComp.includes("FACTURA");
    const esBoleta = nombreComp.includes("BOLETA") && !esBoletaSimple;

    // --- REGLAS ESTRICTAS DE NEGOCIO ---
    if (esFactura) {
        if (doc.length !== 11) {
            alert(`Para emitir FACTURA debe ingresar exactamente 11 dígitos. Actualmente ingresó ${doc.length}.`);
            return;
        }
        const prefijo = doc.substring(0, 2);
        if (!["10", "20", "15", "17"].includes(prefijo)) {
            alert("RUC Inválido: Un RUC válido en Perú debe iniciar obligatoriamente con 10, 20, 15 o 17.");
            return;
        }
    } else if (esBoleta) {
        if (doc.length !== 8) {
            alert(`Para emitir BOLETA debe ingresar exactamente 8 dígitos. Actualmente ingresó ${doc.length}.`);
            return;
        }
        if (doc === "00000000") {
            alert("Para Boleta Electrónica debe ingresar un DNI real de un cliente, no el documento genérico de Boleta Simple.");
            return;
        }
    }

    try {
        const response = await fetch(`/ventas/api/clientes/buscar/${doc}`);

        // --- MANEJO DE CLIENTE NO ENCONTRADO Y REDIRECCIÓN ---
        if (!response.ok) {
            lbl.innerText = "⚠️ Cliente no registrado.";
            lbl.style.color = "#ef4444";
            idClienteEncontrado = null;
            hidCliente.value = "";
            hidCliente.removeAttribute("name");

            if (carrito.length > 0) {
                const confirmar = confirm("El cliente no está registrado en el sistema. ¿Desea registrarlo ahora? Se guardará su canasta de compras temporalmente.");
                if (confirmar) {
                    sessionStorage.setItem("carritoPendiente", JSON.stringify(carrito));
                    sessionStorage.setItem("docPendiente", doc);
                    sessionStorage.setItem("tipoComprobantePendiente", sel.value);
                    window.location.href = `/clientes?retornarVentas=true&doc=${doc}`;
                }
            } else {
                alert("Cliente no encontrado en la Base de Datos. Registre al cliente en el módulo correspondiente.");
            }
            return;
        }

        // --- CLIENTE ENCONTRADO ---
        const cliente = await response.json();
        idClienteEncontrado = cliente.idCliente;
        hidCliente.setAttribute("name", "cliente.idCliente");
        hidCliente.value = cliente.idCliente;

        let nombreMostrar = "";
        if (cliente.razonSocial && cliente.razonSocial.trim() !== "") {
            nombreMostrar = cliente.razonSocial;
        } else {
            nombreMostrar = `${cliente.apellidoPaterno || ''} ${cliente.apellidoMaterno || ''} ${cliente.nombres || ''}`.trim();
        }

        if (esBoletaSimple || doc === "00000000") {
            lbl.innerText = "✅ Cliente Genérico (Anónimo)";
        } else {
            lbl.innerText = `✅ Cliente: ${nombreMostrar}`;
        }
        lbl.style.color = "#3b82f6";

    } catch (err) { console.error(err); }
}

/* ==========================================
   BÚSQUEDA DE PRODUCTOS Y CARRITO
   ========================================== */

async function asincronizarBuscadorProductos(term) {
    const lista = document.getElementById("productos-results");
    if (term.trim().length < 2) { lista.style.display = "none"; return; }
    try {
        const response = await fetch(`/ventas/api/productos/buscar?term=${encodeURIComponent(term)}`);
        const productos = await response.json();
        lista.innerHTML = "";
        if (productos.length === 0) {
            lista.innerHTML = "<div style='padding:10px; color:#64748b;'>Sin resultados...</div>";
            lista.style.display = "block"; return;
        }
        productos.forEach(p => {
            const div = document.createElement("div");
            div.className = "result-item";
            div.innerHTML = `<div><strong>${p.nombreProducto}</strong><br><small style='color:#64748b;'>Cod: ${p.idProducto} | Stock: ${p.stock}</small></div><span style='font-weight:bold;'>S/. ${p.precioVenta.toFixed(2)}</span>`;
            div.onclick = () => { insertarAlCarrito(p); lista.style.display = "none"; document.getElementById("txt-buscar-producto").value = ""; };
            lista.appendChild(div);
        });
        lista.style.display = "block";
    } catch (err) { console.error(err); }
}

function insertarAlCarrito(producto) {
    const existente = carrito.find(item => item.idProducto === producto.idProducto);
    if (existente) {
        if (existente.cantidad >= producto.stock) { alert("Stock insuficiente."); return; }
        existente.cantidad++;
    } else {
        if (producto.stock <= 0) { alert("Sin stock."); return; }
        carrito.push({ idProducto: producto.idProducto, nombre: producto.nombreProducto, precio: producto.precioVenta, stock: producto.stock, cantidad: 1 });
    }
    repintarTablaCarrito();
}

function cambiarCantidad(index, valor) {
    const cant = parseInt(valor); const item = carrito[index];
    if (isNaN(cant) || cant <= 0) { quitarDelCarrito(index); return; }
    if (cant > item.stock) { alert("Supera el stock."); item.cantidad = item.stock; }
    else { item.cantidad = cant; }
    repintarTablaCarrito();
}

function quitarDelCarrito(index) { carrito.splice(index, 1); repintarTablaCarrito(); }

function repintarTablaCarrito() {
    const tbody = document.querySelector("#tabla-carrito tbody");
    if (!tbody) return;

    tbody.innerHTML = ""; let total = 0;
    carrito.forEach((item, idx) => {
        const sub = item.precio * item.cantidad; total += sub;
        const tr = document.createElement("tr");
        tr.innerHTML = `<td>${item.idProducto}</td><td><strong>${item.nombre}</strong></td><td>S/. ${item.precio.toFixed(2)}</td>
            <td style='text-align:center;'><input type='number' value='${item.cantidad}' onchange='cambiarCantidad(${idx}, this.value)' class='form-control' style='width:70px; text-align:center; padding:4px;'></td>
            <td style='font-weight:bold;'>S/. ${sub.toFixed(2)}</td><td style='text-align:center;'><button type='button' onclick='quitarDelCarrito(${idx})' style='background:none;border:none;cursor:pointer;'>❌</button></td>`;
        tbody.appendChild(tr);
    });
    const subtotalBase = total / 1.18; const igv = total - subtotalBase;

    const lblSubtotal = document.getElementById("lbl-subtotal");
    if(lblSubtotal) {
        lblSubtotal.innerText = `S/. ${subtotalBase.toFixed(2)}`;
        document.getElementById("hid-subtotal").value = subtotalBase.toFixed(2);
        document.getElementById("lbl-igv").innerText = `S/. ${igv.toFixed(2)}`;
        document.getElementById("hid-igv").value = igv.toFixed(2);
        document.getElementById("lbl-total").innerText = `S/. ${total.toFixed(2)}`;
        document.getElementById("hid-total").value = total.toFixed(2);
        calcularVueltoTiempoReal();
    }
}

function calcularVueltoTiempoReal() {
    const total = parseFloat(document.getElementById("hid-total").value) || 0;
    const recibido = parseFloat(document.getElementById("num-monto-recibido").value) || 0;
    const vuelto = recibido - total;
    const lbl = document.getElementById("lbl-vuelto");
    const hidVuelto = document.getElementById("hid-vuelto");

    if(!lbl) return;

    if (vuelto < 0) { lbl.innerText = "Recibido Insuficiente"; lbl.style.color = "#ef4444"; hidVuelto.value = "0.00"; }
    else { lbl.innerText = `S/. ${vuelto.toFixed(2)}`; lbl.style.color = "#f59e0b"; hidVuelto.value = vuelto.toFixed(2); }
}

/* ==========================================
   PROCESAMIENTO FINAL Y RECIBOS
   ========================================== */

function prepararDetallesAntesDeEnviar(event) {
    if (carrito.length === 0) {
        event.preventDefault(); alert("La canasta de ítems está vacía. Agregue productos antes de cobrar."); return;
    }
    const total = parseFloat(document.getElementById("hid-total").value) || 0;
    const recibido = parseFloat(document.getElementById("num-monto-recibido").value) || 0;
    if (recibido < total) {
        event.preventDefault(); alert("El monto recibido en efectivo no cubre el total de la venta."); return;
    }

    const doc = document.getElementById("txt-documento-cliente").value.trim();
    const sel = document.getElementById("sel-tipo-comprobante");
    const nombreComp = sel.options[sel.selectedIndex].getAttribute("data-nombre").toUpperCase();
    const hidCliente = document.getElementById("hid-cliente-id").value;

    const esBoletaSimple = nombreComp.includes("SIMPLE");
    const esFactura = nombreComp.includes("FACTURA");
    const esBoleta = nombreComp.includes("BOLETA") && !esBoletaSimple;

    if (esFactura && doc.length !== 11) {
        event.preventDefault(); alert("OPERACIÓN DENEGADA: No se puede emitir FACTURA sin un RUC de 11 dígitos."); return;
    }
    if (esBoleta && doc.length !== 8) {
        event.preventDefault(); alert("OPERACIÓN DENEGADA: No se puede emitir BOLETA sin un DNI de 8 dígitos."); return;
    }
    if (!esBoletaSimple && (!hidCliente || doc === "00000000")) {
        event.preventDefault(); alert("OPERACIÓN DENEGADA: Busque y confirme un cliente válido antes de emitir este comprobante."); return;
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

function filtrarHistorial() {
    // Solo leemos la caja de texto
    const textoFiltro = document.getElementById("filtro-texto").value.toLowerCase().trim();
    const filas = document.querySelectorAll("#tabla-historial tbody tr");

    filas.forEach(fila => {
        if (!fila.hasAttribute("data-id")) return;

        // LECTURA INTELIGENTE: Lee el atributo oculto que tiene DNI, Nombre y N° Venta
        const contenidoBusqueda = fila.getAttribute("data-busqueda")
            ? fila.getAttribute("data-busqueda").toLowerCase()
            : fila.innerText.toLowerCase();

        // Comprobamos solo el texto
        const coincideTexto = textoFiltro === "" || contenidoBusqueda.includes(textoFiltro);

        fila.style.display = coincideTexto ? "" : "none";
    });
}

async function cargarRecibo(idVenta) {
    if(!idVenta) return;
    try {
        const response = await fetch(`/ventas/api/recibo/${idVenta}`);
        if (!response.ok) throw new Error("No se pudo cargar el recibo");

        const recibo = await response.json();
        const fechaDate = new Date(recibo.fecha);
        const fechaStr = `${fechaDate.toLocaleDateString()} ${fechaDate.toLocaleTimeString()}`;

        document.getElementById("recibo-tipo-comprobante").innerText = recibo.tipoComprobante.toUpperCase();
        document.getElementById("recibo-id").innerText = `N° VENTA: V-${String(recibo.idVenta).padStart(6, '0')}`;
        document.getElementById("recibo-fecha").innerText = fechaStr;
        document.getElementById("recibo-cliente").innerText = recibo.cliente;
        document.getElementById("recibo-documento").innerText = recibo.documentoCliente;

        const tbodyDetalles = document.getElementById("recibo-detalles");
        tbodyDetalles.innerHTML = "";
        recibo.detalles.forEach(d => {
            tbodyDetalles.innerHTML += `
                <tr>
                    <td>${d.cantidad}</td>
                    <td>${d.producto.substring(0, 18)}...</td>
                    <td style="text-align: right;">${d.subtotal.toFixed(2)}</td>
                </tr>
            `;
        });

        document.getElementById("recibo-subtotal").innerText = `S/. ${recibo.subTotal.toFixed(2)}`;
        document.getElementById("recibo-igv").innerText = `S/. ${recibo.igvTotal.toFixed(2)}`;
        document.getElementById("recibo-total").innerText = `S/. ${recibo.montoTotal.toFixed(2)}`;
        document.getElementById("recibo-metodo").innerText = recibo.metodoPago;
        document.getElementById("recibo-recibido").innerText = `S/. ${recibo.montoRecibido.toFixed(2)}`;
        document.getElementById("recibo-vuelto").innerText = `S/. ${recibo.vuelto.toFixed(2)}`;

    } catch (err) {
        console.error(err);
        alert("Ocurrió un error al intentar cargar el recibo.");
    }
}

function imprimirRecibo() {
    alert("Funcionalidad de impresión en desarrollo. Se conectará a la impresora térmica próximamente.");
}