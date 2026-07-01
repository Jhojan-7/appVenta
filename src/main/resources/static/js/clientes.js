let idClienteSeleccionado = null;

// CAMBIO DE PESTAÑAS DE BÚSQUEDA
function bTab(tipo) {
    const vistaDNI = document.getElementById('b-cuerpo-d');
    const vistaNom = document.getElementById('b-cuerpo-n');
    const tabDNI = document.getElementById('stab-d');
    const tabNom = document.getElementById('stab-n');

    if(tipo === 'd') {
        vistaDNI.style.display = 'block';
        vistaNom.style.display = 'none';
        tabDNI.classList.add('active');
        tabNom.classList.remove('active');
    } else {
        vistaDNI.style.display = 'none';
        vistaNom.style.display = 'block';
        tabDNI.classList.remove('active');
        tabNom.classList.add('active');
    }
}

function iniciarReloj() {
    const inputFecha = document.getElementById('r-fecha');
    if (!inputFecha) return;

    function actualizarTiempo() {
        const ahora = new Date();
        const dia = String(ahora.getDate()).padStart(2, '0');
        const mes = String(ahora.getMonth() + 1).padStart(2, '0');
        const anio = ahora.getFullYear();
        const horas = String(ahora.getHours()).padStart(2, '0');
        const minutos = String(ahora.getMinutes()).padStart(2, '0');
        inputFecha.value = `${dia}/${mes}/${anio}   ${horas}:${minutos}`;
    }
    actualizarTiempo();
    setInterval(actualizarTiempo, 1000);
}

function actualizarTarjetasEstadisticas() {
    fetch('http://localhost:8080/api/clientes/estadisticas')
        .then(response => {
            if (!response.ok) throw new Error("Error al obtener estadísticas");
            return response.json();
        })
        .then(stats => {
            document.getElementById('st-total').textContent = stats.total;
            document.getElementById('st-nat').textContent = stats.naturales;
            document.getElementById('st-emp').textContent = stats.empresas;
        })
        .catch(error => console.error("Error cargando estadísticas:", error));
}

function rLimpiar() {
    document.getElementById('r-dni').value = "";
    document.getElementById('r-ap').value = "";
    document.getElementById('r-am').value = "";
    document.getElementById('r-nom').value = "";
    document.getElementById('r-cel').value = "";
    document.getElementById('r-dir').value = "";

    document.getElementById('r-ap').disabled = false;
    document.getElementById('r-am').disabled = false;

    document.getElementById('r-alerta-existe').style.display = 'none';
    document.getElementById('r-alerta-libre').style.display = 'none';
    document.getElementById('r-alerta-ok').style.display = 'none';
}

function rValidar() {
    const documento = document.getElementById('r-dni').value.trim();

    if (documento.length !== 8 && documento.length !== 11) {
        alert("Error: El documento ingresado es inválido. Debe tener exactamente 8 dígitos (DNI) o 11 dígitos (RUC).");
        document.getElementById('r-dni').focus();
        return;
    }

    const inputApPaterno = document.getElementById('r-ap');
    const inputApMaterno = document.getElementById('r-am');
    const alertaExiste = document.getElementById('r-alerta-existe');
    const alertaLibre = document.getElementById('r-alerta-libre');

    alertaExiste.style.display = 'none';
    alertaLibre.style.display = 'none';

    if (documento.length === 8) {
        inputApPaterno.disabled = false;
        inputApMaterno.disabled = false;
        alertaLibre.style.display = 'flex';
        alertaLibre.textContent = "DNI disponible. Ingrese los datos completos.";
    } else if (documento.length === 11) {
        if (!documento.startsWith('10') && !documento.startsWith('20')) {
            alert("RUC inválido. Recuerde que un RUC válido debe iniciar con 10 o 20.");
            document.getElementById('r-dni').value = "";
            document.getElementById('r-dni').focus();
            return;
        }
        inputApPaterno.disabled = true;
        inputApMaterno.disabled = true;
        inputApPaterno.value = "";
        inputApMaterno.value = "";
        alertaLibre.style.display = 'flex';
        alertaLibre.textContent = "RUC disponible. Ingrese solo la Razón Social.";
    }

    fetch(`http://localhost:8080/api/clientes/existe/${documento}`)
        .then(response => response.json())
        .then(existe => {
            if (existe) {
                alertaExiste.style.display = 'flex';
                alertaLibre.style.display = 'none';
                alertaExiste.textContent = `El documento ${documento} ya se encuentra registrado.`;
                document.getElementById('r-dni').value = "";
                document.getElementById('r-dni').focus();
            } else {
                alertaLibre.style.display = 'flex';
                alertaExiste.style.display = 'none';
            }
        })
        .catch(error => {
            console.error("Error al validar duplicado:", error);
            alertaExiste.style.display = 'none';
            alertaLibre.style.display = 'none';
        });
}

function rGuardar() {
    const documento = document.getElementById('r-dni').value.trim();
    const nombreOrazon = document.getElementById('r-nom').value.trim();
    const celular = document.getElementById('r-cel').value.trim();
    const direccionValue = document.getElementById('r-dir').value.trim();

    if (!documento || !nombreOrazon) {
        alert("Por favor, complete los campos obligatorios: DNI/RUC y Nombres/Razón Social.");
        return;
    }
    if (celular !== "" && (!celular.startsWith('9') || celular.length !== 9)) {
        alert("No se puede guardar: El celular debe empezar con 9 y tener 9 dígitos.");
        return;
    }

    let nombresValue = documento.length === 8 ? nombreOrazon : "";
    let razonSocialValue = documento.length === 11 ? nombreOrazon : "";
    let idTipoDocumento = documento.length === 11 ? 2 : 1;

    const datosCliente = {
        numeroDoc: documento,
        apellidoPaterno: document.getElementById('r-ap').value,
        apellidoMaterno: document.getElementById('r-am').value,
        nombres: nombresValue,
        razonSocial: razonSocialValue,
        celular: celular,
        direccion: direccionValue,
        tipoDocumento: { idTipoDocumento: idTipoDocumento }
    };

    fetch('http://localhost:8080/api/clientes', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(datosCliente)
    })
        .then(response => {
            if (response.ok) {

                rLimpiar(); // primero limpia

                const alerta = document.getElementById('r-alerta-ok');
                alerta.textContent = "Cliente registrado correctamente";
                alerta.style.display = 'flex';

                actualizarTarjetasEstadisticas();

                setTimeout(() => {
                    alerta.style.display = 'none';
                }, 3500);

            } else {
                alert("Error al registrar el cliente.");
            }
        })
        .catch(error => console.error("Error de red:", error));
}

function bBuscar() {
    const tabDniActivo = document.getElementById('stab-d').classList.contains('active');
    let url = 'http://localhost:8080/api/clientes/buscar';
    let parametro;

    if (tabDniActivo) {
        parametro = document.getElementById('b-dni').value.trim();
        if (!parametro) return alert("Por favor, ingrese un DNI o RUC para buscar.");
        url += `?documento=${parametro}`;
    } else {
        parametro = document.getElementById('b-nom').value.trim();
        if (!parametro) return alert("Por favor, ingrese un nombre o apellido para buscar.");
        url += `?nombre=${parametro}`;
    }

    document.getElementById('b-alerta-no').style.display = 'none';

    fetch(url)
        .then(response => response.json())
        .then(clientes => {
            const tbody = document.getElementById('b-tbody');
            tbody.innerHTML = '';

            if (clientes.length === 0) {
                document.getElementById('b-alerta-no').style.display = 'flex';
                return;
            }

            clientes.forEach(cliente => {
                const fila = document.createElement('tr');
                const nombreCompleto = cliente.razonSocial
                    ? cliente.razonSocial
                    : `${cliente.apellidoPaterno || ''} ${cliente.apellidoMaterno || ''} ${cliente.nombres || ''}`.trim();

                fila.innerHTML = `
                    <td style="padding: 10px; border-bottom: 1px solid #eee;">${cliente.numeroDoc}</td>
                    <td style="padding: 10px; border-bottom: 1px solid #eee;">${nombreCompleto}</td>
                    <td style="padding: 10px; border-bottom: 1px solid #eee;">${cliente.celular || '---'}</td>
                    <td style="padding: 10px; border-bottom: 1px solid #eee;">
                        <button type="button" class="btn btn-sm btn-editar-fila" style="height:30px; padding:4px 8px; background-color: #ba1d01; color: #ffffff; border-color: #cbd5e1;">
                            Editar
                        </button>
                    </td>
                `;

                // Mapeamos el evento de edición de forma segura usando closures de JS
                fila.querySelector('.btn-editar-fila').addEventListener('click', () => {
                    prepararEdicion(cliente);
                });

                tbody.appendChild(fila);
            });
        })
        .catch(error => console.error("Error al buscar:", error));
}

function prepararEdicion(cliente) {
    idClienteSeleccionado = cliente.idCliente;

    document.getElementById('r-dni').value = cliente.numeroDoc;
    document.getElementById('r-ap').value = cliente.apellidoPaterno || "";
    document.getElementById('r-am').value = cliente.apellidoMaterno || "";
    document.getElementById('r-nom').value = cliente.razonSocial ? cliente.razonSocial : cliente.nombres;
    document.getElementById('r-cel').value = cliente.celular || "";
    document.getElementById('r-dir').value = cliente.direccion || "";

    document.getElementById('r-dni').disabled = true;
    document.getElementById('r-ap').disabled = true;
    document.getElementById('r-am').disabled = true;
    document.getElementById('r-nom').disabled = true;

    document.getElementById('r-btn-save').classList.add('is-hidden');
    document.getElementById('r-btn-clean').classList.add('is-hidden');
    document.getElementById('r-btn-update').classList.remove('is-hidden');
    document.getElementById('r-btn-cancel').classList.remove('is-hidden');

    document.getElementById('r-alerta-existe').style.display = 'none';
    document.getElementById('r-alerta-libre').style.display = 'none';

    document.querySelector('.sec').scrollIntoView({ behavior: 'smooth' });
}

function rActualizar() {
    if (!idClienteSeleccionado) return;

    const celular = document.getElementById('r-cel').value.trim();
    const direccion = document.getElementById('r-dir').value.trim();

    if (celular !== "" && (!celular.startsWith('9') || celular.length !== 9)) {
        alert("No se puede actualizar: El celular debe empezar con 9 y tener 9 dígitos.");
        return;
    }

    const datosModificados = {
        numeroDoc: document.getElementById('r-dni').value,
        apellidoPaterno: document.getElementById('r-ap').value,
        apellidoMaterno: document.getElementById('r-am').value,
        nombres: document.getElementById('r-dni').value.length === 8 ? document.getElementById('r-nom').value : "",
        razonSocial: document.getElementById('r-dni').value.length === 11 ? document.getElementById('r-nom').value : "",
        celular: celular,
        direccion: direccion,
        tipoDocumento: { idTipoDocumento: document.getElementById('r-dni').value.length === 8 ? 1 : 2 }
    };

    fetch(`http://localhost:8080/api/clientes/${idClienteSeleccionado}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(datosModificados)
    })
        .then(response => {
            if (response.ok) {
                alert("Cliente actualizado correctamente.");
                rCancelarEdicion();
                bBuscar();
                actualizarTarjetasEstadisticas();
            } else {
                alert("Error al actualizar el cliente.");
            }
        })
        .catch(error => console.error("Error al actualizar:", error));
}

function rCancelarEdicion() {
    idClienteSeleccionado = null;
    rLimpiar();
    document.getElementById('r-dni').disabled = false;
    document.getElementById('r-nom').disabled = false;

    document.getElementById('r-btn-save').classList.remove('is-hidden');
    document.getElementById('r-btn-clean').classList.remove('is-hidden');
    document.getElementById('r-btn-update').classList.add('is-hidden');
    document.getElementById('r-btn-cancel').classList.add('is-hidden');
}

function validarSoloNumeros(input) {
    if (input) input.value = input.value.replace(/[^0-9]/g, '');
}

function validarCelularPeruano(input) {
    const valor = input.value.trim();
    if (valor === "") return;
    if (!valor.startsWith('9') || valor.length !== 9) {
        alert("Número de celular inválido. Debe empezar con el número 9 y tener exactamente 9 dígitos.");
        input.value = "";
        setTimeout(() => input.focus(), 100);
    }
}

// REGISTRO SEGURO DE EVENTOS UNA VEZ CARGADO EL DOM
document.addEventListener('DOMContentLoaded', () => {
    iniciarReloj();
    actualizarTarjetasEstadisticas();

    const rDni = document.getElementById('r-dni');
    const rCel = document.getElementById('r-cel');
    const bDni = document.getElementById('b-dni');
    const bNom = document.getElementById('b-nom');

    // Mapeo de Pestañas de Búsqueda
    document.getElementById('stab-d').addEventListener('click', () => bTab('d'));
    document.getElementById('stab-n').addEventListener('click', () => bTab('n'));

    // Mapeo de Botones de Formulario
    document.getElementById('btn-ejecutar-validar').addEventListener('click', rValidar);
    document.getElementById('r-btn-save').addEventListener('click', rGuardar);
    document.getElementById('r-btn-clean').addEventListener('click', rLimpiar);
    document.getElementById('r-btn-update').addEventListener('click', rActualizar);
    document.getElementById('r-btn-cancel').addEventListener('click', rCancelarEdicion);

    // Botones de búsqueda estáticos
    document.querySelectorAll('.btn-ejecutar-buscar').forEach(btn => {
        btn.addEventListener('click', bBuscar);
    });

    // Validadores de Input
    if (rDni) {
        rDni.addEventListener('input', function() { validarSoloNumeros(this); });
        rDni.addEventListener('keydown', (e) => { if (e.key === 'Enter') { e.preventDefault(); rValidar(); } });
    }
    if (rCel) {
        rCel.addEventListener('input', function() { validarSoloNumeros(this); });
        rCel.addEventListener('blur', function() { validarCelularPeruano(this); });
    }

    // Enter en campos de registro ejecuta Guardado
    [document.getElementById('r-ap'), document.getElementById('r-am'), document.getElementById('r-nom'), rCel, document.getElementById('r-dir')].forEach(input => {
        if (input) { input.addEventListener('keydown', (e) => { if (e.key === 'Enter') { e.preventDefault(); rGuardar(); } }); }
    });

    if (bDni) bDni.addEventListener('keydown', (e) => { if (e.key === 'Enter') { e.preventDefault(); bBuscar(); } });
    if (bNom) bNom.addEventListener('keydown', (e) => { if (e.key === 'Enter') { e.preventDefault(); bBuscar(); } });
});