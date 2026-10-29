// Mapa de entregas (P03): mejora progresiva sobre el listado de la página.
// Sin JavaScript (o si Leaflet no carga) se ve solo el listado, que tiene la misma información.
// Cada <li data-lat data-lon data-nombre> del listado es un marcador; su ficha [data-ficha] es el contenido del globo.
// Leaflet se sirve desde este servidor (static/vendor/leaflet); las imágenes del mapa (teselas) vienen de OpenStreetMap.
document.addEventListener('DOMContentLoaded', () => {
    const contenedor = document.getElementById('mapa');
    if (!contenedor || !window.L) {
        return;
    }
    contenedor.hidden = false;
    L.Icon.Default.imagePath = contenedor.dataset.iconos;

    const mapa = L.map(contenedor, { scrollWheelZoom: false });
    L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
        maxZoom: 19,
        attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
    }).addTo(mapa);

    const marcadores = [...document.querySelectorAll('[data-lat][data-lon]')].map((punto) => {
        const ficha = punto.querySelector('[data-ficha]').cloneNode(true);
        return L.marker([parseFloat(punto.dataset.lat), parseFloat(punto.dataset.lon)], {
            title: punto.dataset.nombre,
            alt: punto.dataset.nombre
        }).bindPopup(ficha, { maxWidth: 320, maxHeight: 300 }).addTo(mapa);
    });

    if (marcadores.length > 0) {
        mapa.fitBounds(L.featureGroup(marcadores).getBounds().pad(0.2), { maxZoom: 15 });
    } else {
        mapa.setView([-34.6037, -58.3816], 11); // Ciudad de Buenos Aires
    }
});
