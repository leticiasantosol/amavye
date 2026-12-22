
// A API ainda não lista vínculos: guardamos neste aparelho só o identificador de quem se pediu para acompanhar.
const chave = () => "amavye-acompanha-" + estado.usuario.id;
const ler = () => { try { return localStorage.getItem(chave()); } catch { return null; } };

function familia() {
  const acompanhado = ler();
  main.innerHTML = `<h1>Compartilhamento familiar</h1><p>É opcional. Você pode ter até dois familiares.</p>
  <section class="cartao"><h2>Convidar um familiar</h2><button id="convite">Gerar código de convite</button><p id="codigo" aria-live="polite"></p></section>
  <form class="cartao" id="pedir"><h2>Acompanhar alguém</h2>${campo("code", "Código de convite recebido", `required maxlength="100" inputmode="numeric"`)}<button>Pedir vínculo</button><p id="pedido"></p></form>
  <form class="cartao" id="responder"><h2>Responder ou encerrar um vínculo</h2>${campo("linkId", "Código da solicitação enviado pelo familiar", "required")}
  <label for="permission">O que o familiar poderá fazer</label><select id="permission" name="permission"><option value="VIEW_ONLY">Apenas ver</option><option value="ORGANIZATION_SUPPORT">Ver e ajudar a organizar</option></select>
  <div class="acoes"><button value="approve">Aprovar</button><button class="sec" value="reject">Recusar</button><button class="sec" value="revoke">Encerrar vínculo</button></div></form>
  ${acompanhado ? `<section class="cartao"><h2>Pessoa que acompanho</h2><p>Funciona depois que ela aprovar seu pedido.</p><button id="ver">${estado.dono ? "Voltar para minha conta" : "Ver os cuidados dessa pessoa"}</button></section>` : ""}`;
  aoClicar("#convite", async () => {
    const c = await api("/family/invites", { method: "POST" });
    main.querySelector("#codigo").innerHTML = `<span class="hora">${esc(c.code)}</span><br>Válido até ${new Date(c.expiresAt).toLocaleString("pt-BR")}.`;
  });
  aoEnviar(main.querySelector("#pedir"), async d => {
    const v = await api("/family/links/request", { method: "POST", body: { code: d.code.trim() } });
    try { localStorage.setItem(chave(), v.ownerId); } catch {}
    main.querySelector("#pedido").innerHTML = `Pedido enviado. Envie este código da solicitação para a pessoa aprovar:<br><b>${esc(v.id)}</b>`;
  });
  const f = main.querySelector("#responder");
  f.addEventListener("submit", async e => {
    e.preventDefault();
    const acao = e.submitter.value, { linkId, permission } = Object.fromEntries(new FormData(f));
    if (!await confirmar(`Confirmar: ${e.submitter.textContent}?`)) return;
    try {
      await api(`/family/links/${encodeURIComponent(linkId.trim())}/${acao}${acao === "approve" ? "?permission=" + permission : ""}`, { method: "PUT" });
      avisar("Vínculo atualizado.");
    } catch (erro) { avisar(erro.message, true); }
  });
  aoClicar("#ver", () => { estado.dono = estado.dono ? null : acompanhado; location.hash = "inicio"; });
}
