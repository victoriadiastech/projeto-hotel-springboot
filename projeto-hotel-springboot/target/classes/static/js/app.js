document.addEventListener("DOMContentLoaded", function () {
  configurarSenha();
  configurarBuscaCep();
  configurarModalSair();
});

function configurarSenha() {
  document.querySelectorAll(".toggle-password").forEach(function (botao) {
    botao.addEventListener("click", function () {
      const alvo = document.getElementById(botao.dataset.target);
      const icone = botao.querySelector("i");
      if (!alvo || !icone) return;

      const revelando = alvo.type === "password";
      alvo.type = revelando ? "text" : "password";

      if (revelando) {
        icone.classList.remove("bi-eye-slash");
        icone.classList.add("bi-eye");
        botao.setAttribute("aria-label", "Ocultar senha");
      } else {
        icone.classList.remove("bi-eye");
        icone.classList.add("bi-eye-slash");
        botao.setAttribute("aria-label", "Revelar senha");
      }
    });
  });
}

function configurarBuscaCep() {
  const cepInput = document.getElementById("cep");
  if (!cepInput) return;

  cepInput.addEventListener("input", function () {
    const numeros = cepInput.value.replace(/\D/g, "").slice(0, 8);
    cepInput.value =
      numeros.length > 5
        ? numeros.slice(0, 5) + "-" + numeros.slice(5)
        : numeros;
  });

  cepInput.addEventListener("blur", function () {
    const cep = cepInput.value.replace(/\D/g, "");
    if (cep.length !== 8) return;

    cepInput.classList.add("loading-field");
    fetch("https://viacep.com.br/ws/" + cep + "/json/")
      .then(function (resposta) {
        return resposta.json();
      })
      .then(function (dados) {
        if (dados.erro) {
          alert("CEP não encontrado. Confira o número digitado.");
          return;
        }
        preencherCampo("endereco", dados.logradouro);
        preencherCampo("bairro", dados.bairro);
        preencherCampo("cidade", dados.localidade);
        preencherCampo("estado", dados.uf);
        const numero = document.getElementById("numero");
        if (numero) numero.focus();
      })
      .catch(function () {
        alert(
          "Não foi possível buscar o CEP automaticamente. Preencha o endereço manualmente.",
        );
      })
      .finally(function () {
        cepInput.classList.remove("loading-field");
      });
  });
}

function preencherCampo(id, valor) {
  const campo = document.getElementById(id);
  if (campo && valor) campo.value = valor;
}

function configurarModalSair() {
  const linksSair = document.querySelectorAll(".sair-link");
  if (!linksSair.length) return;

  const modal = criarModalSair();
  let urlSair = "/logout";

  linksSair.forEach(function (link) {
    link.addEventListener("click", function (event) {
      event.preventDefault();
      urlSair = link.getAttribute("href") || "/logout";
      modal.classList.add("active");
    });
  });

  modal
    .querySelector("[data-modal-cancelar]")
    .addEventListener("click", function () {
      modal.classList.remove("active");
    });

  modal
    .querySelector("[data-modal-sair]")
    .addEventListener("click", function () {
      window.location.href = urlSair;
    });
}

function criarModalSair() {
  const existente = document.querySelector(".modal-sair-backdrop");
  if (existente) return existente;

  const modal = document.createElement("div");
  modal.className = "modal-sair-backdrop";
  modal.innerHTML = `
        <div class="modal-sair-card" role="dialog" aria-modal="true" aria-labelledby="titulo-modal-sair">
            <div class="modal-sair-icon">!</div>
            <h2 id="titulo-modal-sair">Tem certeza que deseja sair?</h2>
            <div class="modal-sair-actions">
                <button class="btn btn-secondary" type="button" data-modal-cancelar>Cancelar</button>
                <button class="btn btn-danger" type="button" data-modal-sair>Sair</button>
            </div>
        </div>`;
  document.body.appendChild(modal);
  return modal;
}
