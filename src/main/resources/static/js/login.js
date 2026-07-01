document.getElementById('loginForm').addEventListener('submit', async (e) => {
    e.preventDefault(); // Evita que la página se recargue automáticamente

    //captura de elementos del DOM
    const roleSelect = document.getElementById('role').value;
    const usernameInput = document.getElementById('username').value.trim();
    const passwordInput = document.getElementById('password').value;
    const errorMessageDiv = document.getElementById('errorMessage');

    //inicializamos el mensaje de error oculto
    errorMessageDiv.style.display = 'none';
    errorMessageDiv.innerText = '';

    //validacion al cliente
    if (!roleSelect) {
        mostrarError('Por favor, selecciona un rol de la lista.');
        return;
    }

    try {
        //peticion POST al controlador de Java AuthController
        const response = await fetch('/api/auth/login', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                username: usernameInput,
                password: passwordInput
            })
        });

        const data = await response.json();

        if (response.ok) {
            //validacion cruzada de seguridad: ¿El rol en MySQL coincide con el seleccionado?
            if (data.rol === roleSelect) {
                // Login correcto: Guardamos la sesión en el navegador
                sessionStorage.setItem('usuarioLogueado', JSON.stringify(data));

                //redireccion inteligente respetando la nueva estructura de nombres del proyecto
                if (data.rol === 'Dueño') {
                    window.location.href = '../../templates/colaborador.html';
                } else if (data.rol === 'Cajero') {
                    window.location.href = '/views/dashboardCajero.html';
                } else {
                    mostrarError('Rol detectado no reconocido por el sistema.');
                }
            } else {
                //intento de usurpacion o confusion de rol
                mostrarError(`El usuario ingresado no cuenta con el rol de: ${roleSelect}.`);
            }
        } else {
            //credenciales incorrectas arrojadas por el backend (401)
            mostrarError(data.error || 'Usuario o contraseña incorrectos.');
        }

    } catch (error) {
        console.error('Error en el proceso de login:', error);
        mostrarError('No se pudo establecer conexión con el servidor local de Multiservicios Cristian.');
    }
});

//funcion auxiliar para pintar los errores en pantalla
function mostrarError(mensaje) {
    const errorMessageDiv = document.getElementById('errorMessage');
    errorMessageDiv.innerText = mensaje;
    errorMessageDiv.style.display = 'block';
}