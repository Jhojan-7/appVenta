/**
 * Muestra u oculta el selector de fechas personalizadas
 */
function mostrarFechasPersonalizadas() {
    var selector = document.getElementById('filtroPeriodo');
    var fechasDiv = document.getElementById('fechasPersonalizadas');

    if (selector && fechasDiv) {
        if (selector.value === 'personalizado') {
            fechasDiv.classList.add('visible');
        } else {
            fechasDiv.classList.remove('visible');
        }
    }
}

/**
 * Dibuja un gráfico de barras utilizando elementos SVG nativos
 * @param {string} svgId - El ID del elemento <svg> en el HTML
 * @param {Array} ventasData - Array de datos que proviene del servidor Java
 */
function dibujarGraficoBarrasSVG(svgId, ventasData) {
    if (!ventasData || ventasData.length === 0) return;

    var svg = document.getElementById(svgId);
    if (!svg) return;

    var html = '';
    var max = 1;

    // Encontrar el valor máximo para calcular los porcentajes de ancho
    ventasData.forEach(function(item) {
        if (item[1] > max) max = item[1];
    });

    // Construir los rectángulos y textos del SVG
    ventasData.forEach(function(item, index) {
        var label = item[0];
        var value = item[1];
        var width = (value / max) * 80; // Escalar al 80% para dejar margen al texto

        var posYTextoEtiqueta = index * 40 + 25;
        var posYBarra = index * 40 + 10;
        var posXTextoValor = 110 + width;

        html += '<text x="0" y="' + posYTextoEtiqueta + '" font-size="12">' + label + '</text>';
        html += '<rect x="100" y="' + posYBarra + '" width="' + width + '%" height="20" fill="#3498db" rx="4"/>';
        html += '<text x="' + posXTextoValor + '%" y="' + posYTextoEtiqueta + '" font-size="12">S/ ' + value.toFixed(2) + '</text>';
    });

    // Inyectar el dibujo en el contenedor HTML
    svg.innerHTML = html;
}


/**
 * Exporta los datos actuales a PDF respetando los filtros seleccionados
 */
function exportarPDF() {
    var periodo = document.getElementById('filtroPeriodo').value;
    var fechaInicio = document.querySelector('input[name="fechaInicio"]').value;
    var fechaFin = document.querySelector('input[name="fechaFin"]').value;

    var url = '/reportes/exportar/pdf?periodo=' + periodo + '&fechaInicio=' + fechaInicio + '&fechaFin=' + fechaFin;
    window.location.href = url;
}

/**
 * Exporta los datos actuales a Excel respetando los filtros seleccionados
 */
function exportarExcel() {
    var periodo = document.getElementById('filtroPeriodo').value;
    var fechaInicio = document.querySelector('input[name="fechaInicio"]').value;
    var fechaFin = document.querySelector('input[name="fechaFin"]').value;

    var url = '/reportes/exportar/excel?periodo=' + periodo + '&fechaInicio=' + fechaInicio + '&fechaFin=' + fechaFin;
    window.location.href = url;
}