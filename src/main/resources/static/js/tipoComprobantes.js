document.addEventListener("DOMContentLoaded", () => {
    const form = document.getElementById("formComprobante");
    const idInput = document.getElementById("idTipoComprobante");
    const descInput = document.getElementById("descripcion");
    const btnNuevo = document.getElementById("btnNuevo");
    const btnCancelar = document.getElementById("btnCancelar");
    const buscarInput = document.getElementById("buscarComprobante");
    const tabla = document.getElementById("tablaDatos");

    const resetearFormulario = () => {
        idInput.value = "";
        descInput.value = "";
        descInput.focus();
    };

    btnNuevo.addEventListener("click", resetearFormulario);
    btnCancelar.addEventListener("click", resetearFormulario);

    // Enviar datos vía AJAX REST interno
    form.addEventListener("submit", (e) => {
        e.preventDefault();

        const descripcion = descInput.value.trim();
        if (!descripcion) {
            alert("La descripción no puede estar vacía.");
            return;
        }

        const payload = {
            idTipoComprobante: idInput.value ? parseInt(idInput.value) : null,
            descripcion: descripcion
        };

        fetch("/tipo-comprobantes/guardar", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(payload)
        })
            .then(async (response) => {
                if (response.ok) {
                    window.location.reload();
                } else {
                    const mensaje = await response.text();
                    alert(mensaje || "Ocurrió un error inesperado al almacenar.");
                }
            })
            .catch(err => {
                console.error("Error de red al guardar:", err);
                alert("No se pudo conectar con el servidor.");
            });
    });

    // Acción Asíncrona de Doble click sobre filas
    tabla.querySelector("tbody").addEventListener("dblclick", (e) => {
        const filaSeleccionada = e.target.closest("tr");
        if (!filaSeleccionada) return;

        const id = filaSeleccionada.getAttribute("data-id");

        fetch(`/tipo-comprobantes/${id}`)
            .then(res => {
                if (!res.ok) throw new Error("No encontrado");
                return res.json();
            })
            .then(data => {
                idInput.value = data.idTipoComprobante;
                descInput.value = data.descripcion;
                descInput.focus();
            })
            .catch(err => console.error("No se pudo cargar la entidad:", err));
    });

    // Filtro reactivo frontal (Buscador instantáneo)
    buscarInput.addEventListener("input", (e) => {
        const busqueda = e.target.value.toLowerCase();
        const filas = tabla.querySelectorAll("tbody tr");

        filas.forEach(f => {
            const textoColumna = f.children[1].textContent.toLowerCase();
            f.style.display = textoColumna.includes(busqueda) ? "" : "none";
        });
    });
});