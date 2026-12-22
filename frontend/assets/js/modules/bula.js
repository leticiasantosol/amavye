
function bula() {
  main.innerHTML = `<h1>Entender a bula</h1><p>A inteligência artificial reescreve o texto em palavras simples. Ela não substitui médico ou farmacêutico.</p>
  <p><a href="https://consultas.anvisa.gov.br/#/bulario/" target="_blank" rel="noopener">Procurar a bula no site da Anvisa</a></p>
  <form class="cartao">${campo("medicationName", "Nome do medicamento", `required maxlength="150"`)}
  <label for="content">Cole aqui o trecho da bula</label><textarea id="content" name="content" rows="8" maxlength="10000" required></textarea><button>Simplificar texto</button></form><div id="resposta" aria-live="polite"></div>`;
  aoEnviar(main.querySelector("form"), async d => {
    const saida = main.querySelector("#resposta");
    saida.textContent = "Preparando a explicação…";
    try {
      const r = await api("/information/simplify", { method: "POST", body: d });
      saida.innerHTML = `<div class="cartao"><p><b>${esc(r.message)}</b></p><p class="texto">${esc(r.simplifiedContent)}</p></div>`;
    } catch (e) { saida.textContent = ""; throw e; }
  });
}
