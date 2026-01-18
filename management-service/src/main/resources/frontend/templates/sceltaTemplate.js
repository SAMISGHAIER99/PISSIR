'use strict';

 function sceltaTemplate() {
  return `
    <h1>PISSIR</h1>
    <p>Sistema di gestione pedaggi</p>

    <div style="display:flex; gap:20px;">
      <button id="go-login">🔐 Login</button>
      <button id="go-sim">🚗 Simulazione veicolo</button>
    </div>
  `;
}

export  {sceltaTemplate};