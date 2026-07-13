document.addEventListener("DOMContentLoaded", () => {
    const form = document.getElementById("formMetodoPago");
    const idInput = document.getElementById("idMetodoPago");
    const descInput = document.getElementById("descripcion");
    const btnNuevo = document.getElementById("btnNuevo");
    const btnCancelar = document.getElementById("btnCancelar");
    const btnGuardar = document.getElementById("btnGuardar");
    const buscarInput = document.getElementById("buscarMetodo");
    const btnBuscar = document.getElementById("btnBuscarMetodo");
    const tabla = document.getElementById("tablaDatos");

    const actualizarTextoBoton = () => {
        btnGuardar.textContent = idInput.value
            ? "Actualizar método de pago"
            : "Registrar método de pago";
    };

    const resetearFormulario = () => {
        idInput.value = "";
        descInput.value = "";
        actualizarTextoBoton();
    };

    btnNuevo.addEventListener("click", resetearFormulario);
    btnCancelar.addEventListener("click", resetearFormulario);

    form.addEventListener("submit", (e) => {
        e.preventDefault();

        const payload = {
            idMetodoPago: idInput.value ? parseInt(idInput.value) : null,
            descripcion: descInput.value.trim()
        };

        fetch("/metodoPagos/guardar", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        })
            .then(response => {
                if (response.ok) {
                    window.location.reload();
                } else {
                    alert("Ocurrió un error al guardar el método de pago.");
                }
            });
    });

    tabla.querySelector("tbody").addEventListener("dblclick", (e) => {
        const filaSeleccionada = e.target.closest("tr");
        if (!filaSeleccionada) return;

        const id = filaSeleccionada.getAttribute("data-id");

        fetch(`/metodoPagos/${id}`)
            .then(res => res.json())
            .then(data => {
                idInput.value = data.idMetodoPago;
                descInput.value = data.descripcion;
                actualizarTextoBoton();
                descInput.focus();
            })
            .catch(err => console.error("No se pudo obtener el método de pago:", err));
    });

    const filtrarTabla = () => {
        const busqueda = buscarInput.value.toLowerCase();
        const filas = tabla.querySelectorAll("tbody tr");

        filas.forEach(f => {
            const textoColumna = f.children[1].textContent.toLowerCase();
            f.style.display = textoColumna.includes(busqueda) ? "" : "none";
        });
    };

    buscarInput.addEventListener("input", filtrarTabla);

    if (btnBuscar) {
        btnBuscar.addEventListener("click", filtrarTabla);
    }
});