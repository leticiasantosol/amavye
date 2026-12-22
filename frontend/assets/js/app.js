
const menu = document.getElementById("menu");
const itens = { inicio: "⌂ Início", medicamentos: "＋ Medicamentos", rotina: "◷ Minha rotina", historico: "▤ Histórico", familia: "♡ Família", bula: "✳ Entender a bula" };
const saiu = v => { try { if (v === undefined) return localStorage.getItem("amavye-saiu"); v ? localStorage.setItem("amavye-saiu", "1") : localStorage.removeItem("amavye-saiu"); } catch {} };

function acesso(cadastro) {
  document.body.classList.add("deslogado");
  main.innerHTML = `<div class="auth-shell"><section class="auth-brand"><span class="brand brand-large"><span class="brand-mark">♡</span>amavye</span><p class="eyebrow">CUIDADO QUE ACOMPANHA VOCÊ</p><h1>Seu cuidado, no seu ritmo.</h1><p class="auth-copy">Organize seus medicamentos com tranquilidade e tenha quem você confia por perto.</p><div class="auth-art" aria-hidden="true"><span class="art-circle c1"></span><span class="art-circle c2"></span><span class="art-heart">♡</span><span class="art-leaf">✳</span></div></section>
  <section class="auth-card"><div class="auth-tabs"><button class="tab ${cadastro ? "" : "active"}" data-aba="">Entrar</button><button class="tab ${cadastro ? "active" : ""}" data-aba="1">Criar conta</button></div>
  <form class="auth-form"><h2>${cadastro ? "Vamos começar?" : "Que bom ter você aqui!"}</h2>${cadastro ? campo("name", "Como podemos chamar você?", `required maxlength="100" autocomplete="name"`) : ""}
  ${campo("email", "E-mail", `type="email" required autocomplete="email"`)}
  ${campo("password", cadastro ? "Senha (de 8 a 72 caracteres)" : "Senha", `type="password" required ${cadastro ? `minlength="8" maxlength="72" autocomplete="new-password"` : `autocomplete="current-password"`}`)}
  <div class="acoes"><button type="button" class="sec" id="olho">Mostrar senha</button><button>${cadastro ? "Criar minha conta" : "Entrar na minha conta"}</button></div></form></section></div>`;
  aoClicar("#olho", (_, b) => { const s = main.querySelector("#password"), ver = s.type === "password"; s.type = ver ? "text" : "password"; b.textContent = ver ? "Esconder senha" : "Mostrar senha"; });
  aoClicar("[data-aba]", d => acesso(!!d.aba));
  aoEnviar(main.querySelector("form"), async d => {
    if (cadastro) { await cadastrar(d); acesso(false); return avisar("Conta criada. Agora é só entrar."); }
    await entrar(d); saiu(false);
    estado.usuario = await usuarioAtual(); tela();
  });
}

async function tela() {
  if (!estado.usuario) return acesso(false);
  const [rota, id] = (location.hash.slice(1) || "inicio").split("/");
  document.body.classList.remove("deslogado");
  document.getElementById("data").textContent = new Date().toLocaleDateString("pt-BR", { weekday: "long", day: "numeric", month: "long" });
  menu.innerHTML = Object.entries(itens).map(([k, v]) => `<a class="nav-item" href="#${k}" ${k === rota ? 'aria-current="page"' : ""}>${v}</a>`).join("");
  if (rota === "sair") {
    saiu(true); estado.usuario = estado.dono = null; history.replaceState(null, "", location.pathname);
    acesso(false); return avisar("Você saiu desta tela. Em aparelho compartilhado, feche o navegador e apague os cookies.");
  }
  main.innerHTML = "<p>Carregando…</p>";
  const telas = { inicio: () => rotina(tela, true), rotina: () => rotina(tela), historico: () => historico(tela), medicamentos, medicamento: () => medicamento(id), familia, bula };
  try {
    await (telas[rota] || telas.inicio)();
    if (estado.dono) main.insertAdjacentHTML("afterbegin", `<div class="aviso"><b>Você está vendo os cuidados de outra pessoa.</b> <a href="#familia">Voltar para minha conta</a></div>`);
  } catch (e) {
    if (!estado.usuario) return;
    main.innerHTML = `<div class="aviso erro" role="alert">${esc(e.message)}</div><button id="denovo">Tentar novamente</button> ${estado.dono ? `<button class="sec" id="minha">Voltar para minha conta</button>` : ""}`;
    aoClicar("#denovo", tela);
    aoClicar("#minha", () => { estado.dono = null; return tela(); });
  }
}

addEventListener("hashchange", tela);
addEventListener("sessao-expirada", () => { if (!estado.usuario) return; estado.usuario = estado.dono = null; acesso(false); avisar("Sua sessão terminou. Entre novamente.", true); });

(async () => {
if (!saiu()) main.innerHTML = "<p>Conectando ao servidor…</p>";
if (!saiu()) estado.usuario = await usuarioAtual().catch(() => null);
tela();
})();
