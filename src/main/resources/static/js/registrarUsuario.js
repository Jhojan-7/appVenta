// CORRECCIÓN: Funciones puente que leen los atributos data-* del HTML
function prepararEdicionUsuario(boton) {
    const id = boton.getAttribute('data-id');
    const user = boton.getAttribute('data-user');
    const rol = boton.getAttribute('data-rol');
    abrirModalUsuario('editar', id, user, rol);
}

function prepararEliminacionUsuario(boton) {
    const id = boton.getAttribute('data-id');
    eliminarUsuario(id);
}

// Abrir el Modal y rellenar datos si es edición
function abrirModalUsuario(accion, id = '', user = '', rol = '') {
    const modal = document.getElementById('modalUsuario');
    const titulo = document.getElementById('modalTitle');

    document.getElementById('id_usuario').value = id;
    document.getElementById('user').value = user;
    document.getElementById('rol').value = rol;

    const inputPass = document.getElementById('password');
    const inputConfirmPass = document.getElementById('confirmPassword');
    const pwdHelp = document.getElementById('pwd-help');

    inputPass.value = '';
    inputConfirmPass.value = '';
    document.getElementById('error-pwd').style.display = 'none';

    if (accion === 'nuevo') {
        titulo.innerText = 'Nuevo Usuario';
        inputPass.required = true;
        inputConfirmPass.required = true;
        pwdHelp.style.display = 'none';
    } else {
        titulo.innerText = 'Editar Usuario';
        inputPass.required = false;
        inputConfirmPass.required = false;
        pwdHelp.style.display = 'block';
    }

    modal.style.display = 'flex';
}

function cerrarModalUsuario() {
    document.getElementById('modalUsuario').style.display = 'none';
}

// Lógica de confirmación de contraseña antes de enviar a Spring Boot
document.getElementById('formUsuario').addEventListener('submit', function(e) {
    const pass = document.getElementById('password').value;
    const confirmPass = document.getElementById('confirmPassword').value;

    // Si escribió algo en la contraseña, debe coincidir con la confirmación
    if (pass !== '' || confirmPass !== '') {
        if (pass !== confirmPass) {
            e.preventDefault(); // Detiene el envío del formulario
            document.getElementById('error-pwd').style.display = 'block';
            document.getElementById('confirmPassword').focus();
        } else {
            document.getElementById('error-pwd').style.display = 'none';
        }
    }
});

function eliminarUsuario(id) {
    if (confirm("¿Estás seguro de que deseas eliminar permanentemente a este usuario?")) {
        document.getElementById('delete_id').value = id;
        document.getElementById('formEliminar').submit();
    }
}