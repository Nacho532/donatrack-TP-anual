// Indicador de carga para formularios que tardan (por ejemplo, la importación de un CSV).
// El formulario se envía de la forma normal: mientras el navegador espera la respuesta del SSR,
// el botón queda deshabilitado (evita un doble envío) y muestra un spinner.
// Uso: <form class="group" data-carga data-carga-mensaje="Importando…"> con un <p data-carga-estado> para lectores de pantalla.
// Sin JavaScript el formulario funciona igual, solo que sin spinner.
(() => {
    const activar = (form) => {
        form.dataset.cargando = '';
        form.setAttribute('aria-busy', 'true');
        form.querySelectorAll('button[type="submit"]').forEach((boton) => { boton.disabled = true; });
        const estado = form.querySelector('[data-carga-estado]');
        if (estado) {
            estado.textContent = form.dataset.cargaMensaje || 'Procesando…';
        }
    };

    const desactivar = (form) => {
        delete form.dataset.cargando;
        form.removeAttribute('aria-busy');
        form.querySelectorAll('button[type="submit"]').forEach((boton) => { boton.disabled = false; });
        const estado = form.querySelector('[data-carga-estado]');
        if (estado) {
            estado.textContent = '';
        }
    };

    document.addEventListener('submit', (evento) => {
        const form = evento.target;
        if (form.matches('[data-carga]') && !evento.defaultPrevented) {
            activar(form);
        }
    });

    // Al volver con "atrás", el navegador puede restaurar la página tal como quedó (con el spinner).
    window.addEventListener('pageshow', (evento) => {
        if (evento.persisted) {
            document.querySelectorAll('form[data-carga]').forEach(desactivar);
        }
    });
})();
