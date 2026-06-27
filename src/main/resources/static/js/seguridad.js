//1.verificamos si existe una sesión activa
const usuarioSesion = sessionStorage.getItem('usuarioLogueado');
const rutaActual = window.location.pathname;

if (!usuarioSesion) {
    // Si NO hay sesion y la página NO es el login o el index(home), lo expulsamos al login
    if (!rutaActual.includes('/login') && !rutaActual.includes('/inicio') && rutaActual !== '/') {
        window.location.replace('/login');
    }
} else {
    //2. Si SI hay sesion, validamos los privilegios segun el ROL
    const datosUsuario = JSON.parse(usuarioSesion);

    // Regla A: Si un cajero o vendedor intenta entrar a rutas exclusivas del Dueño (/usuarios, /owner)
    if (rutaActual.includes('/usuarios') || rutaActual.includes('/owner') || rutaActual.includes('reportes')) {
        if (datosUsuario.rol !== 'Dueño' && datosUsuario.rol !== 'Administrador') {
            alert('ACCESO DENEGADO: No tienes los privilegios suficientes para ver esta sección.');
            // Lo regresamos a su dashboard correspondiente
            if (datosUsuario.rol === 'Cajero') window.location.replace('/cajero/dashboard');
            else if (datosUsuario.rol === 'Vendedor') window.location.replace('/vendedor/dashboard');
            else window.location.replace('/login');
        }
    }

}