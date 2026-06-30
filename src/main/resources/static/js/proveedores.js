document.addEventListener('DOMContentLoaded', function () {
    const modalEliminar = new bootstrap.Modal(document.getElementById('modalEliminarProveedor'));

    document.querySelectorAll('.btn-eliminar-proveedor').forEach(function (btn) {
        btn.addEventListener('click', function () {
            document.getElementById('prov-id-eliminar').value = btn.getAttribute('data-id');
            document.getElementById('prov-nombre-eliminar').textContent = btn.getAttribute('data-nombre');
            modalEliminar.show();
        });
    });
});