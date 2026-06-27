document.addEventListener("DOMContentLoaded", () => cargarDatosDesdeAPI('mensual'));

async function cargarDatosDesdeAPI(periodo) {
    const res = await fetch(`/api/reportes/datos?periodo=${periodo}`);
    const data = await res.json();

    // KPIs
    document.getElementById('kpiVentas').innerText = `S/ ${data.ventasTotales.toFixed(2)}`;
    document.getElementById('kpiUnidades').innerText = data.unidadesVendidas;
    document.getElementById('kpiProductos').innerText = data.productosActivos;
    document.getElementById('kpiAlertas').innerText = `${data.cantidadAlertas} items`;

    // Gráfico Barras (SVG Nativo)
    renderizarBarras(data.labelsCategorias, data.dataCategorias);

    // Gráfico Circular (CSS Nativo)
    renderizarDonut(data.dataInventario); // [Normal, Bajo, Agotado]

    // Tabla
    llenarTabla(data.tablaProductos);
}

function renderizarBarras(labels, values) {
    const svg = document.getElementById('barChart');
    let html = '';
    const max = Math.max(...values, 1);
    labels.forEach((l, i) => {
        const width = (values[i] / max) * 100;
        html += `<text x="0" y="${i*40 + 25}" font-size="12">${l}</text>
                 <rect x="100" y="${i*40 + 10}" width="${width}%" height="20" fill="#3498db" rx="4"/>`;
    });
    svg.innerHTML = html;
}

function renderizarDonut(data) {
    const chart = document.getElementById('pieChart');
    const total = data.reduce((a, b) => a + b, 0);
    const p1 = (data[0] / total) * 100;
    const p2 = (data[1] / total) * 100;
    // CSS Conic Gradient: La forma más profesional y nativa
    chart.style.background = `conic-gradient(#2ecc71 0% ${p1}%, #f39c12 ${p1}% ${p1+p2}%, #e74c3c ${p1+p2}% 100%)`;
}

function llenarTabla(productos) {
    const tbody = document.getElementById('tablaProductosBody');
    tbody.innerHTML = productos.map(p => `
        <tr>
            <td>${p.nombre}</td><td>${p.categoria}</td><td>S/ ${p.ventas.toFixed(2)}</td>
            <td>${p.stock}</td><td><span class="badge-${p.estado === 'Agotado' ? 'danger' : 'success'}">${p.estado}</span></td>
        </tr>
    `).join('');
}

function actualizarReporte() {
    cargarDatosDesdeAPI(document.getElementById('filtroPeriodo').value);
}