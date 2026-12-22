const req = (url, method, body) => api(url, { method, body, dono: estado.dono });

async function medicamentos() {
  const meds = await req("/medications");
  main.innerHTML = `<h1>Meus medicamentos</h1><p><a class="botao" href="#medicamento/novo">Cadastrar medicamento</a></p>
  <div class="med-grid">${meds.map(m => `<article class="med-card"><h2>${esc(m.name)}</h2><p>${[m.dosage, m.presentation].filter(Boolean).map(esc).join(", ")}</p><a class="botao sec" href="#medicamento/${esc(m.id)}">Ver detalhes e horários</a></article>`).join("")
  || `<p class="cartao">Você ainda não cadastrou medicamentos.</p>`}</div>`;
}

async function medicamento(id) {
  const novo = id === "novo";
  const [m, horarios] = novo ? [{}, []] : await Promise.all([req(`/medications/${id}`), req(`/medications/${id}/schedules`)]);
  main.innerHTML = `<h1>${novo ? "Novo medicamento" : esc(m.name)}</h1>
  ${novo ? "" : `<h2>Horários</h2>${horarios.sort((a, b) => a.scheduledTime.localeCompare(b.scheduledTime)).map(h => `<form class="cartao horario" data-id="${esc(h.id)}"><label>Horário das ${hora(h.scheduledTime)}<input type="time" name="scheduledTime" value="${hora(h.scheduledTime)}" required></label><div class="acoes"><button>Salvar horário</button><button type="button" class="sec" data-excluir="${esc(h.id)}">Excluir</button></div></form>`).join("") || "<p>Nenhum horário cadastrado.</p>"}
  <form id="add" class="cartao">${campo("scheduledTime", "Novo horário", `type="time" required`)}<button>Adicionar horário</button></form><h2>Dados do medicamento</h2>`}
  <form id="med" class="cartao">${campo("name", "Nome do medicamento", `required maxlength="150"`, m.name)}
  ${campo("dosage", "Dosagem, como na receita (opcional)", `maxlength="100"`, m.dosage)}
  ${campo("presentation", "Apresentação, como comprimido ou gotas (opcional)", `maxlength="50"`, m.presentation)}
  <label for="notes">Observações (opcional)</label><textarea id="notes" name="notes" rows="3">${esc(m.notes)}</textarea>
  <button>Salvar medicamento</button></form>
  <div class="acoes"><a class="botao sec" href="#medicamentos">Voltar</a>${novo ? "" : `<button class="sec" id="apagar">Excluir medicamento</button>`}</div>`;
  const recarregar = async msg => { await medicamento(id); avisar(msg); };
  aoEnviar(main.querySelector("#med"), async d => {
    const salvo = await req(novo ? "/medications" : `/medications/${id}`, novo ? "POST" : "PUT", d);
    if (novo) location.hash = `medicamento/${salvo.id}`; else await recarregar("Medicamento salvo.");
  });
  if (novo) return;
  aoEnviar(main.querySelector("#add"), async d => { await req(`/medications/${id}/schedules`, "POST", d); await recarregar("Horário adicionado."); });
  main.querySelectorAll(".horario").forEach(f => aoEnviar(f, async d => { await req(`/schedules/${f.dataset.id}`, "PUT", d); await recarregar("Horário atualizado."); }));
  aoClicar("[data-excluir]", async b => {
    if (!await confirmar("Excluir este horário?")) return;
    await req(`/schedules/${b.excluir}`, "DELETE"); await recarregar("Horário excluído.");
  });
  aoClicar("#apagar", async () => {
    if (!await confirmar(`Excluir ${m.name}?`)) return;
    await req(`/medications/${id}`, "DELETE"); location.hash = "medicamentos";
  });
}
