
// 1. Verificamos si existe una sesión activa
const usuarioSesion = sessionStorage.getItem('usuarioLogueado');
const rutaActual = window.location.pathname;

if (!usuarioSesion) {
    // Si NO hay sesión y la página NO es el login o el index, lo expulsamos al login
    if (!rutaActual.includes('/login') && !rutaActual.includes('/inicio') && rutaActual !== '/') {
        window.location.replace('/login');
    }
} else {
    // 2. Si SÍ hay sesión, validamos los privilegios según el ROL
    const datosUsuario = JSON.parse(usuarioSesion);

    // Regla A: Si un Cajero o Vendedor intenta entrar a rutas exclusivas del Dueño (/usuarios, /owner)
    if (rutaActual.includes('/usuarios') || rutaActual.includes('/owner')) {
        if (datosUsuario.rol !== 'Dueño' && datosUsuario.rol !== 'Administrador') {
            alert('ACCESO DENEGADO: No tienes los privilegios suficientes para ver esta sección.');
            // Lo regresamos a su dashboard correspondiente
            if (datosUsuario.rol === 'Cajero') window.location.replace('/cajero/dashboard');
            else if (datosUsuario.rol === 'Vendedor') window.location.replace('/vendedor/dashboard');
            else window.location.replace('/login');
        }
    }

    // Regla B: (Opcional) Puedes agregar aquí reglas si el Dueño intenta entrar a la vista del Cajero, etc.
}