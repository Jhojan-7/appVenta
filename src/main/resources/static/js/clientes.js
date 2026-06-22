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

// CONFIGURACIÓN DE TECLA ENTER EN EL FORMULARIO DE REGISTRO
document.addEventListener('DOMContentLoaded', () => {
    // Asegurar que el reloj y las estadísticas arranquen
    iniciarReloj();
    if (typeof actualizarTarjetasEstadisticas === 'function') {
        actualizarTarjetasEstadisticas();
    }

    const inputDniRegistro = document.getElementById('r-dni');
    const formularioRegistro = [
        document.getElementById('r-ap'),
        document.getElementById('r-am'),
        document.getElementById('r-nom'),
        document.getElementById('r-cel'),
        document.getElementById('r-dir')
    ];

    // 1. Enter en el campo DNI/RUC ejecuta la VALIDACIÓN
    if (inputDniRegistro) {
        inputDniRegistro.addEventListener('keydown', (event) => {
            if (event.key === 'Enter') {
                event.preventDefault(); // Evita que la página se recargue
                rValidar();
            }
        });
    }

    // 2. Enter en cualquier otro campo del registro ejecuta el GUARDADO
    formularioRegistro.forEach(input => {
        if (input) {
            input.addEventListener('keydown', (event) => {
                if (event.key === 'Enter') {
                    event.preventDefault();
                    rGuardar();
                }
            });
        }
    });
});

// ==========================================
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

        // CORRECCIÓN: Asignamos directamente sin crear la variable intermedia 'formatoFinal'
        inputFecha.value = `${dia}/${mes}/${anio}   ${horas}:${minutos}`;
    }

    actualizarTiempo();
    setInterval(actualizarTiempo, 1000);
}
document.addEventListener('DOMContentLoaded', iniciarReloj);

function rGuardar() {
    const documento = document.getElementById('r-dni').value.trim();
    const nombreOrazon = document.getElementById('r-nom').value.trim();
    const celular = document.getElementById('r-cel').value.trim();

    if (!documento || !nombreOrazon) {
        alert("Por favor, complete los campos obligatorios: DNI/RUC y Nombres/Razón Social.");
        return; // Detiene la ejecución si están vacíos
    }
    // 2. Validar estructura del celular si es que se ha ingresado algo
    if (celular !== "" && (!celular.startsWith('9') || celular.length !== 9)) {
        alert("No se puede guardar: El celular debe empezar con 9 y tener 9 dígitos.");
        return;
    }
    // CORRECCIÓN: Declaramos las variables sin inicializarlas en"" de manera redundante
    let nombresValue;
    let razonSocialValue;
    let idTipoDocumento;

    if (documento.length === 11) {
        nombresValue = ""; // Si es RUC, nombres queda vacío
        razonSocialValue = document.getElementById('r-nom').value;
        idTipoDocumento = 2;
    } else {
        nombresValue = document.getElementById('r-nom').value;
        razonSocialValue = ""; // Si es DNI, razón social queda vacía
        idTipoDocumento = 1;
    }

    const datosCliente = {
        numeroDoc: documento,
        apellidoPaterno: document.getElementById('r-ap').value,
        apellidoMaterno: document.getElementById('r-am').value,
        nombres: nombresValue,
        razonSocial: razonSocialValue,
        celular: document.getElementById('r-cel').value,
        direccion: document.getElementById('r-dir').value,
        fkIdTipoDocumento: idTipoDocumento
    };

    fetch('http://localhost:8080/api/clientes', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify(datosCliente)
    })
        .then(response => {
            if (response.ok) {
                // 1. Mostramos la alerta de éxito
                const alerta = document.getElementById('r-alerta-ok');
                alerta.style.display = 'flex';

                // 2. Limpiamos los campos del formulario de inmediato
                rLimpiar();

                actualizarTarjetasEstadisticas();

                // 3. ¡EL TRUCO!: Esperamos 3500 milisegundos (3.5 segundos) y luego ocultamos la alerta
                setTimeout(() => {
                    alerta.style.display = 'none';
                }, 3500);

            } else {
                alert("Error al registrar el cliente en la Base de Datos.");
            }
        })
        .catch(error => console.error("Error de red:", error));

}

function rValidar() {
    // Capturamos el valor del campo DNI/RUC
    const documento = document.getElementById('r-dni').value.trim();

    // 2. CANDADO ESTRICTO: Validar que tenga exactamente 8 u 11 dígitos
    if (documento.length !== 8 && documento.length !== 11) {
        alert("Error: El documento ingresado es inválido. Debe tener exactamente 8 dígitos (DNI) o 11 dígitos (RUC).");
        document.getElementById('r-dni').focus();
        return; // Detiene por completo la ejecución y NO llama al backend
    }

    // Capturamos los inputs de los apellidos
    const inputApPaterno = document.getElementById('r-ap');
    const inputApMaterno = document.getElementById('r-am');

    // Capturamos las alertas visuales
    const alertaExiste = document.getElementById('r-alerta-existe');
    const alertaLibre = document.getElementById('r-alerta-libre');

    // Ocultamos las alertas antes de iniciar una nueva validación
    alertaExiste.style.display = 'none';
    alertaLibre.style.display = 'none';

    // VALIDACIÓN DE LONGITUD
    if (documento.length === 8) {
        // CASO DNI: Habilitamos los apellidos para que pueda escribir todo
        inputApPaterno.disabled = false;
        inputApMaterno.disabled = false;

        // Mostramos la alerta de disponible (ejemplo visual)
        alertaLibre.style.display = 'flex';
        alertaLibre.textContent = "DNI disponible. Ingrese los datos completos.";

    } else if (documento.length === 11) {
        // CASO RUC: Bloqueamos los apellidos, ya que las empresas usan Razón Social
        if (!documento.startsWith('10') && !documento.startsWith('20')) {
            alert("RUC inválido. Recuerde que un RUC válido debe iniciar con 10 o 20.");
            document.getElementById('r-dni').value = ""; // Limpiamos el campo por error
            document.getElementById('r-dni').focus();    // Devolvemos el cursor
            return; // Detiene la ejecución para que no bloquee los campos de abajo
        }

        inputApPaterno.disabled = true;
        inputApMaterno.disabled = true;

        // Limpiamos los campos por si tenían texto escrito previamente
        inputApPaterno.value = "";
        inputApMaterno.value = "";

        // Mostramos la alerta de disponible adaptada a RUC
        alertaLibre.style.display = 'flex';
        alertaLibre.textContent = "RUC disponible. Ingrese solo la Razón Social.";

    } else {
        // CASO INCORRECTO: No es ni DNI ni RUC
        alert("Por favor, ingrese un DNI válido (8 dígitos) o un RUC válido (11 dígitos).");

        // Por seguridad, mantenemos los campos habilitados o puedes decidir bloquearlos
        inputApPaterno.disabled = false;
        inputApMaterno.disabled = false;
    }
    // 2. PETICIÓN AL BACKEND PARA EVITAR DUPLICADOS
    fetch(`http://localhost:8080/api/clientes/existe/${documento}`)
        .then(response => response.json())
        .then(existe => {
            if (existe) {
                // CASO DUPLICADO: Mostramos el cartel de error y apagamos SÍ O SÍ el de disponible
                alertaExiste.style.display = 'flex';
                alertaLibre.style.display = 'none'; // <- Candado extra

                alertaExiste.textContent = `El documento ${documento} ya se encuentra registrado.`;
                document.getElementById('r-dni').value = "";
                document.getElementById('r-dni').focus();
            } else {
                // CASO DISPONIBLE: Mostramos el cartel verde y apagamos SÍ O SÍ el de error
                alertaLibre.style.display = 'flex';
                alertaExiste.style.display = 'none'; // <- Candado extra

                alertaLibre.textContent = documento.length === 8
                    ? "DNI disponible. Ingrese los datos completos."
                    : "RUC disponible. Ingrese solo la Razón Social.";
            }
        })
        .catch(error => {
            console.error("Error al validar duplicado en el servidor:", error);
            // Por seguridad, si el servidor falla, ocultamos ambos
            alertaExiste.style.display = 'none';
            alertaLibre.style.display = 'none';
        });
}

function rLimpiar() {
    // Limpiar el texto de todos los inputs del registro
    document.getElementById('r-dni').value = "";
    document.getElementById('r-ap').value = "";
    document.getElementById('r-am').value = "";
    document.getElementById('r-nom').value = "";
    document.getElementById('r-cel').value = "";
    document.getElementById('r-dir').value = "";

    // Asegurarnos de restablecer y activar los apellidos de nuevo
    document.getElementById('r-ap').disabled = false;
    document.getElementById('r-am').disabled = false;

    // Ocultar todas las alertas activas
    document.getElementById('r-alerta-existe').style.display = 'none';
    document.getElementById('r-alerta-libre').style.display = 'none';
    document.getElementById('r-alerta-ok').style.display = 'none';
}

function validarSoloNumeros(input) {
    // Reemplaza cualquier carácter que NO sea un número por un texto vacío
    input.value = input.value.replace(/[^0-9]/g, '');
}

function validarCelularPeruano(input) {
    const valor = input.value.trim();

    // Si está vacío, no hacemos nada (la validación de campos vacíos se encarga en rGuardar)
    if (valor === "") return;

    // Regla: Debe empezar con 9 y tener exactamente 9 dígitos
    if (!valor.startsWith('9') || valor.length !== 9) {
        alert("Número de celular inválido. Debe empezar con el número 9 y tener exactamente 9 dígitos.");
        input.value = ""; // Limpia el campo para que lo vuelva a ingresar correctamente
        setTimeout(() => input.focus(), 100); // Devuelve el cursor al campo
    }
}

// CONFIGURACIÓN DE TECLA ENTER EN LOS CAMPOS DE BÚSQUEDA
document.addEventListener('DOMContentLoaded', () => {
    const inputBuscarDni = document.getElementById('b-dni');
    const inputBuscarNom = document.getElementById('b-nom');

    if (inputBuscarDni) {
        inputBuscarDni.addEventListener('keydown', (event) => {
            if (event.key === 'Enter') {
                event.preventDefault();
                bBuscar();
            }
        });
    }

    if (inputBuscarNom) {
        inputBuscarNom.addEventListener('keydown', (event) => {
            if (event.key === 'Enter') {
                event.preventDefault();
                bBuscar();
            }
        });
    }
});

function bBuscar() {
    // 1. Detectar cuál de las dos pestañas está activa para saber qué buscar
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

    // Ocultar alerta de "sin resultados" antes de cada búsqueda
    document.getElementById('b-alerta-no').style.display = 'none';

    // 2. Hacer la petición a tu servidor Java (Spring Boot)
    fetch(url)
        .then(response => response.json())
        .then(clientes => {
            const tbody = document.getElementById('b-tbody');
            tbody.innerHTML = ''; // Limpiar los resultados anteriores en la tabla

            if (clientes.length === 0) {
                // Si el servidor no trajo nada, mostramos la alerta de "Sin resultados"
                document.getElementById('b-alerta-no').style.display = 'flex';
                return;
            }

            // 3. Dibujar los clientes encontrados dinámicamente en tu tabla
            clientes.forEach(cliente => {
                const fila = document.createElement('tr');

                const nombreCompleto = cliente.razonSocial
                    ? cliente.razonSocial
                    : `${cliente.apellidoPaterno || ''} ${cliente.apellidoMaterno || ''} ${cliente.nombres || ''}`.trim();

                fila.innerHTML = `
          <td>${cliente.numeroDoc}</td>
          <td>${nombreCompleto}</td>
          <td>${cliente.celular || '---'}</td>
          <td>
                <button type="button" class="btn btn-sm" style="height:30px; padding:4px 8px; background-color: #ba1d01; color: #ffffff; border-color: #cbd5e1;" onclick='prepararEdicion(${JSON.stringify(cliente)})'>
                Editar
            </button>
          </td>
        `;
                tbody.appendChild(fila);
            });
        })
        .catch(error => {
            console.error("Error al buscar clientes:", error);
            alert("Ocurrió un error al procesar la búsqueda.");
        });
}

// Variable global para almacenar el ID del cliente que estamos editando
let idClienteSeleccionado = null;

// 2. NUEVA FUNCIÓN: Al presionar "Editar", rellena el formulario y bloquea campos
function prepararEdicion(cliente) {
    idClienteSeleccionado = cliente.idCliente;

    // Rellenar campos
    document.getElementById('r-dni').value = cliente.numeroDoc;
    document.getElementById('r-ap').value = cliente.apellidoPaterno || "";
    document.getElementById('r-am').value = cliente.apellidoMaterno || "";
    document.getElementById('r-nom').value = cliente.razonSocial ? cliente.razonSocial : cliente.nombres;
    document.getElementById('r-cel').value = cliente.celular || "";
    document.getElementById('r-dir').value = cliente.direccion || "";

    // Bloquear campos
    document.getElementById('r-dni').disabled = true;
    document.getElementById('r-ap').disabled = true;
    document.getElementById('r-am').disabled = true;
    document.getElementById('r-nom').disabled = true;

    // OCULTAR botones de Registro (Añadiendo la clase is-hidden)
    document.getElementById('r-btn-save').classList.add('is-hidden');
    document.getElementById('r-btn-clean').classList.add('is-hidden');

    // MOSTRAR botones de Edición (Quitando la clase is-hidden)
    document.getElementById('r-btn-update').classList.remove('is-hidden');
    document.getElementById('r-btn-cancel').classList.remove('is-hidden');

    // Limpiar alertas previas
    document.getElementById('r-alerta-existe').style.display = 'none';
    document.getElementById('r-alerta-libre').style.display = 'none';

    // Scroll al formulario
    document.querySelector('.sec').scrollIntoView({ behavior: 'smooth' });
}
// 3. NUEVA FUNCIÓN: Ejecuta el fetch PUT hacia el Backend para actualizar
function rActualizar() {
    if (!idClienteSeleccionado) return;

    const celular = document.getElementById('r-cel').value.trim();
    const direccion = document.getElementById('r-dir').value.trim();

    // Validar estructura del celular si es que puso algo
    if (celular !== "" && (!celular.startsWith('9') || celular.length !== 9)) {
        alert("No se puede actualizar: El celular debe empezar con 9 y tener 9 dígitos.");
        return;
    }

    // Construimos el objeto rescatando los valores bloqueados también (para no perderlos en el JPA)
    const datosModificados = {
        numeroDoc: document.getElementById('r-dni').value,
        apellidoPaterno: document.getElementById('r-ap').value,
        apellidoMaterno: document.getElementById('r-am').value,
        // Mandamos a ambos campos del backend el valor actual de la interfaz de manera segura
        nombres: document.getElementById('r-dni').value.length === 8 ? document.getElementById('r-nom').value : "",
        razonSocial: document.getElementById('r-dni').value.length === 11 ? document.getElementById('r-nom').value : "",
        celular: celular,
        direccion: direccion,
        fkIdTipoDocumento: document.getElementById('r-dni').value.length === 8 ? 1 : 2
    };

    fetch(`http://localhost:8080/api/clientes/${idClienteSeleccionado}`, {
        method: 'PUT',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify(datosModificados)
    })
        .then(response => {
            if (response.ok) {
                alert("Cliente actualizado correctamente.");
                rCancelarEdicion(); // Restablece el formulario a modo registro
                bBuscar();         // Refresca la tabla de búsqueda para ver los cambios
                actualizarTarjetasEstadisticas(); // Por si acaso
            } else {
                alert("Error al actualizar el cliente.");
            }
        })
        .catch(error => console.error("Error de red al actualizar:", error));
}

// 4. NUEVA FUNCIÓN: Cancela la edición y devuelve el formulario a su estado original
function rCancelarEdicion() {
    idClienteSeleccionado = null;

    rLimpiar(); // Limpia textos y habilita apellidos

    // Habilitar DNI y Nombre que se quedaron bloqueados en la edición
    document.getElementById('r-dni').disabled = false;
    document.getElementById('r-nom').disabled = false;

    // MOSTRAR botones de Registro
    document.getElementById('r-btn-save').classList.remove('is-hidden');
    document.getElementById('r-btn-clean').classList.remove('is-hidden');

    // OCULTAR botones de Edición
    document.getElementById('r-btn-update').classList.add('is-hidden');
    document.getElementById('r-btn-cancel').classList.add('is-hidden');
}

// FUNCIÓN PARA SOLICITAR LAS ESTADÍSTICAS ACTUALIZADAS AL BACKEND
function actualizarTarjetasEstadisticas() {
    fetch('http://localhost:8080/api/clientes/estadisticas')
        .then(response => {
            if (!response.ok) throw new Error("Error al obtener estadísticas");
            return response.json();
        })
        .then(stats => {
            // Reemplazamos los textos estáticos del HTML por los valores del JSON
            document.getElementById('st-total').textContent = stats.total;
            document.getElementById('st-nat').textContent = stats.naturales;
            document.getElementById('st-emp').textContent = stats.empresas;
        })
        .catch(error => console.error("Error cargando estadísticas:", error));
}

// INICIAR AL CARGAR LA PÁGINA
// Modifica tu listener existente para que ejecute ambas cosas al arrancar
document.addEventListener('DOMContentLoaded', () => {
    iniciarReloj();
    actualizarTarjetasEstadisticas(); // <- Carga inicial de números
});