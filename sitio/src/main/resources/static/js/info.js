// Acordeón de las tarjetas expandibles (tríada CID y mitos).
function toggle(el) {
  el.classList.toggle('abierto');
  const mas = el.querySelector('.mas');
  if (mas) mas.textContent = el.classList.contains('abierto') ? 'Ver menos −' : 'Ver más +';
}

// Gráfico de barras sin librerías, usado en la página del Top 10.
function barras(contenedorId, datos) {
  const cont = document.getElementById(contenedorId);
  if (!cont) return;
  const max = Math.max(...datos.map(d => d.valor));
  for (const d of datos) {
    const fila = document.createElement('div');
    fila.className = 'barra-fila';
    fila.innerHTML =
      '<div class="etq">' + d.etq + '</div>' +
      '<div class="barra-pista"><div class="barra-llena" style="background:' + d.color + '"></div></div>' +
      '<div class="val">' + d.valor + '</div>';
    cont.appendChild(fila);
    const llena = fila.querySelector('.barra-llena');
    setTimeout(() => { llena.style.width = (d.valor / max * 100) + '%'; }, 120);
  }
}
