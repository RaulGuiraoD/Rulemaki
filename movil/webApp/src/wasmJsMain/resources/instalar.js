// Enseña solo los pasos del móvil que se está usando. Va aparte porque la web no permite código dentro del HTML.
const agente = navigator.userAgent;
if (/android/i.test(agente)) document.body.dataset.movil = 'android';
else if (/iphone|ipad/i.test(agente)) document.body.dataset.movil = 'iphone';
document.querySelector('#otro a').addEventListener('click', (evento) => {
    evento.preventDefault();
    delete document.body.dataset.movil;
    document.getElementById('android').scrollIntoView();
});
