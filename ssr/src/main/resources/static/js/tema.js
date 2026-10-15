// Cambio de tema claro/oscuro. La elección se guarda en el navegador (localStorage).
// Sin elección guardada, el sitio sigue la preferencia del sistema operativo.
// El tema guardado se aplica antes de pintar la página con un script en layout/head.html (evita el parpadeo).
(() => {
    const raiz = document.documentElement;
    const sistemaOscuro = window.matchMedia('(prefers-color-scheme: dark)');

    const esOscuro = () => raiz.dataset.tema === 'oscuro' || (!raiz.dataset.tema && sistemaOscuro.matches);

    const actualizarBoton = (boton) => {
        const oscuro = esOscuro();
        boton.setAttribute('aria-pressed', String(oscuro));
        boton.setAttribute('aria-label', oscuro ? 'Cambiar a modo claro' : 'Cambiar a modo oscuro');
        boton.title = boton.getAttribute('aria-label');
    };

    document.addEventListener('DOMContentLoaded', () => {
        const boton = document.querySelector('[data-cambiar-tema]');
        if (!boton) {
            return;
        }
        boton.hidden = false; // sin JavaScript el botón no aparece, porque no funcionaría
        actualizarBoton(boton);

        boton.addEventListener('click', () => {
            const nuevo = esOscuro() ? 'claro' : 'oscuro';
            raiz.dataset.tema = nuevo;
            try {
                localStorage.setItem('tema', nuevo);
            } catch (e) {
                // Navegación privada o almacenamiento bloqueado: el cambio vale solo para esta página
            }
            actualizarBoton(boton);
        });

        // Si cambia la preferencia del sistema y no hay elección guardada, actualiza el botón
        sistemaOscuro.addEventListener('change', () => actualizarBoton(boton));
    });
})();
