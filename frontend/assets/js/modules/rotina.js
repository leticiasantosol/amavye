
const nomes = { TAKEN: "✔ Tomado", NOT_TAKEN: "✖ Não tomado", PENDING: "Mais tarde", AWAITING_CONFIRMATION: "Aguardando sua confirmação" };

async function rotina(tela, inicio) {
  const r = await api("/routine/today", { dono: estado.dono });
  const itens = [...r.items].sort((a, b) => a.scheduledAt.localeCompare(b.scheduledAt));
  const falta = itens.filter(i => i.status === "AWAITING_CONFIRMATION").length;
  const feito = itens.filter(i => i.status === "TAKEN").length;
  main.innerHTML = `<h1>${inicio ? `Olá, ${esc(estado.usuario.name.split(" ")[0])}!` : "Minha rotina"}</h1>
  ${inicio ? `<div class="summary-grid">${[["lilac", itens.length, "horários hoje"], ["sage", feito, "tomados"], ["peach", falta, "a confirmar"]].map(([c, v, l]) => `<article class="summary-card ${c}"><div><strong>${v}</strong><span>${l}</span></div></article>`).join("")}</div><h2>Seus cuidados de hoje</h2>` : ""}
  ${itens.map((i, n) => `<article class="routine-card ${i.status}"><div class="time-block">${hora(i.scheduledAt)}</div><div class="routine-info"><strong>${esc(i.medicationName)}</strong><small>${esc(i.dosage)}</small></div><span class="status ${i.status === "TAKEN" ? "done" : "pending"}">${nomes[i.status] || esc(i.status)}</span>
  ${i.status === "AWAITING_CONFIRMATION" ? `<div class="acoes"><button data-n="${n}" data-s="TAKEN">Tomei</button><button class="sec" data-n="${n}" data-s="NOT_TAKEN">Não tomei</button></div>` : ""}</article>`).join("")
  || `<p class="cartao">Nenhum horário para hoje. <a href="#medicamentos">Cadastrar medicamentos</a></p>`}`;
  aoClicar("[data-s]", async ({ n, s }) => {
    const i = itens[n];
    if (!await confirmar(`Registrar "${s === "TAKEN" ? "Tomei" : "Não tomei"}" para ${i.medicationName}?`)) return;
    await api("/intakes", { method: "POST", dono: estado.dono, body: { medicationId: i.medicationId, scheduleId: i.scheduleId, scheduledAt: i.scheduledAt, status: s } });
    await tela(); avisar("Registro salvo.");
  });
}

async function historico(tela, data = agora().slice(0, 10)) {
  const [regs, meds] = await Promise.all([
    api(`/intakes/history?date=${data}`, { dono: estado.dono }),
    api("/medications", { dono: estado.dono })]);
  const nome = id => esc(meds.find(m => m.id === id)?.name || "Medicamento removido");
  main.innerHTML = `<h1>Histórico</h1><form id="dia">${campo("date", "Escolha o dia", `type="date" required max="${agora().slice(0, 10)}"`, data)}<button>Ver dia</button></form><h2>Registros</h2>
  ${regs.map((r, n) => `<article class="cartao ${r.status}"><span class="hora">${hora(r.scheduledAt)}</span><b>${nome(r.medicationId)}</b><br>${nomes[r.status]}<div class="acoes"><button class="sec" data-n="${n}">Corrigir para ${r.status === "TAKEN" ? "não tomado" : "tomado"}</button></div></article>`).join("")
  || `<p class="cartao">Não há registros neste dia.</p>`}`;
  aoEnviar(main.querySelector("#dia"), d => historico(tela, d.date));
  aoClicar("[data-n]", async ({ n }) => {
    const r = regs[n];
    if (!await confirmar("Deseja corrigir este registro?")) return;
    await api(`/intakes/${r.id}`, { method: "PUT", dono: estado.dono, body: { status: r.status === "TAKEN" ? "NOT_TAKEN" : "TAKEN", recordedAt: agora() } });
    await historico(tela, data); avisar("Registro corrigido.");
  });
}
