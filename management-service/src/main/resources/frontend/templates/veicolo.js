// frontend/js/templates/veicolo.js

 function veicoloTemplate() {
  return `
    <div class="page-simulazione">

      <h1>Simulazione Veicolo</h1>
      <p>Simula il comportamento di un veicolo ai caselli autostradali</p>

      <div class="card p-4 mt-4">

        <div class="mb-3">
          <label for="targa" class="form-label">Targa</label>
          <input type="text" class="form-control" id="targa" placeholder="AB123CD">
        </div>

        <div class="mb-3">
          <label for="casello" class="form-label">Casello</label>
          <input type="number" class="form-control" id="casello" placeholder="1">
        </div>

        <div class="row mt-4">
          <div class="col-md-6 mb-2">
            <button class="btn btn-primary w-100" id="ingresso-manuale">
              🚗 Ingresso Manuale
            </button>
          </div>

          <div class="col-md-6 mb-2">
            <button class="btn btn-secondary w-100" id="uscita-manuale">
              🏁 Uscita Manuale
            </button>
          </div>

          <div class="col-md-6 mb-2">
            <button class="btn btn-success w-100" id="ingresso-telepass">
              📡 Ingresso Telepass
            </button>
          </div>

          <div class="col-md-6 mb-2">
            <button class="btn btn-warning w-100" id="uscita-telepass">
              💳 Uscita Telepass
            </button>
          </div>
        </div>

        <div class="mt-3" id="esito-operazione"></div>

      </div>
    </div>
  `;
}
export  {veicoloTemplate};
