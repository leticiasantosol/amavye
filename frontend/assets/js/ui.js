const estado = { usuario: null, dono: null };
const main = document.getElementById("conteudo");
const esc = v => String(v ?? "").replace(/[&<>"']/g, c => `&#${c.charCodeAt(0)};`);
const hora = v => esc(String(v ?? "").slice(v?.includes("T") ? 11 : 0).slice(0, 5));
const agora = () => new Date(Date.now() - new Date().getTimezoneOffset() * 6e4).toISOString().slice(0, 19);
const campo = (nome, rotulo, extra = "", valor = "") =>
  `<label for="${nome}">${rotulo}</label><input id="${nome}" name="${nome}" value="${esc(valor)}" ${extra}>`;
function avisar(texto, erro) {
  main.querySelector(".aviso")?.remove();
  main.insertAdjacentHTML("afterbegin", `<div class="aviso ${erro ? "erro" : ""}" role="${erro ? "alert" : "status"}">${esc(texto)}</div>`);
  scrollTo(0, 0);
}
async function tentar(botao, fn) {
  if (botao) botao.disabled = true;
  try { await fn(); } catch (e) { avisar(e.message, true); }
  finally { if (botao) botao.disabled = false; }
}
const aoEnviar = (form, fn) => form.addEventListener("submit", e => {
  e.preventDefault();
  tentar(e.submitter, () => fn(Object.fromEntries(new FormData(form)), form));
});
const aoClicar = (seletor, fn) => main.querySelectorAll(seletor).forEach(b => b.onclick = () => tentar(b, () => fn(b.dataset, b)));
function confirmar(texto) {
  const d = document.getElementById("confirmar");
  d.querySelector("p").textContent = texto;
  d.returnValue = "";
  d.showModal();
  return new Promise(ok => d.addEventListener("close", () => ok(d.returnValue === "sim"), { once: true }));
}
