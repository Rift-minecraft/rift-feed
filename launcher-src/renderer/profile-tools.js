/* Profil-Werkzeuge: Vorlagen, Teilen per Chunk-Code, Code einlösen, Mod-Verwaltung (einzelne Updates, Versionswechsel, Aktiv-Schalter) */
function dlg(html) {
  const bg = document.createElement('div'); bg.className = 'dlgbg'; bg.innerHTML = `<div class="dlgbox">${html}</div>`;
  const close = () => { bg.classList.add('out'); setTimeout(() => bg.remove(), 160); };
  bg.addEventListener('mousedown', (e) => { if (e.target === bg) close(); }); document.body.append(bg);
  return { el: bg.firstElementChild, close };
}
const TEMPLATE_UI = [
  { id: 'pvp', name: 'PvP / Leistung', desc: 'Sodium, Lithium, FerriteCore, Entity Culling, ImmediatelyFast – maximale FPS.' },
  { id: 'survival', name: 'Survival Plus', desc: 'Leistung + Iris, JourneyMap, AppleSkin, Jade.' },
  { id: 'shader', name: 'Shader-Look', desc: 'Sodium + Iris + Complementary Reimagined, 6 GB RAM.' },
  { id: 'minimal', name: 'Minimal', desc: 'Nur Sodium und Lithium – schnell und schlank.' },
];
async function openTemplates() {
  const vs = (await versions().catch(() => ['1.21.11', '1.21.4', '1.21.1', '1.20.4', '1.20.1'])).filter((v) => /^\d+\.\d+(\.\d+)?$/.test(v)).slice(0, 14);
  const d = dlg(`<h3 style="margin:0 0 4px">Profil-Vorlagen</h3><div class="mute" style="margin-bottom:12px">Fertig eingerichtete Fabric-Profile. Mods werden automatisch geladen.</div>
    <div class="row" style="margin-bottom:12px;gap:8px"><span class="mute">Minecraft</span><select id="tplv">${vs.map((v) => `<option>${esc(v)}</option>`).join('')}</select></div>
    <div class="tpls">${TEMPLATE_UI.map((t) => `<div class="tpl" data-id="${t.id}"><b>${esc(t.name)}</b><small class="mute">${esc(t.desc)}</small></div>`).join('')}</div>`);
  d.el.querySelectorAll('.tpl').forEach((el) => (el.onclick = guard(async () => {
    el.classList.add('busy'); toast('Erstelle Profil…');
    const r = await api('profiles:fromTemplate', el.dataset.id, d.el.querySelector('#tplv').value); S = r.state; renderChrome(); d.close();
    toast(r.miss.length ? `Fertig – ${r.miss.length} Mod(s) gibt es für diese Version nicht: ${r.miss.join(', ')}` : 'Profil erstellt!'); go('profiles');
  })));
}
async function openShare(p) {
  const d = dlg(`<h3 style="margin:0 0 4px">„${esc(p.name)}“ teilen</h3><div class="mute" id="shs" style="margin-bottom:10px">Erstelle Code…</div><div id="shbody"></div>`);
  let code; try { code = await api('profiles:share', p.id); } catch (e) { d.el.querySelector('#shs').textContent = e.message; return; }
  d.el.querySelector('#shs').textContent = 'Schick den Code oder das Chunk-Bild an Freunde. Sie lösen es im Launcher ein (Profile → Code einlösen).';
  const cv = ChunkCode.render(code); cv.style.cssText = 'width:240px;height:240px;image-rendering:pixelated;border-radius:8px;display:block;margin:0 auto 12px';
  d.el.querySelector('#shbody').append(cv);
  d.el.querySelector('#shbody').insertAdjacentHTML('beforeend', `<div class="sharecode" id="shc">${code.slice(0, 5)}-${code.slice(5)}</div><div class="row" style="justify-content:center;gap:8px;margin-top:10px"><button class="b primary" id="shcp">Code kopieren</button><button class="b" id="shpng">Bild speichern</button></div>`);
  d.el.querySelector('#shcp').onclick = () => { navigator.clipboard.writeText(code); toast('Code kopiert.'); };
  d.el.querySelector('#shpng').onclick = () => { const a = document.createElement('a'); a.download = `rift-${code}.png`; a.href = cv.toDataURL('image/png'); a.click(); };
}
function openImport() {
  const d = dlg(`<h3 style="margin:0 0 4px">Code einlösen</h3><div class="mute" style="margin-bottom:10px">Gib den 10-stelligen Code ein oder ziehe das Chunk-Bild hierher.</div>
    <div class="row" style="gap:8px"><input id="impc" placeholder="XXXXX-XXXXX" maxlength="11" style="flex:1;text-transform:uppercase;letter-spacing:2px;font-family:monospace" spellcheck="false"><button class="b primary" id="impgo">Importieren</button></div>
    <div class="dz2" id="impdz" style="margin-top:12px"><b>⬇ Chunk-Bild hier ablegen</b></div>`);
  const run = guard(async (code) => {
    d.el.querySelector('#impgo').disabled = true; toast('Importiere Profil…'); const r = await api('profiles:importCode', code); S = r.state; renderChrome(); d.close();
    toast(r.miss.length ? `Importiert – ${r.miss.length} Mod(s) fehlen: ${r.miss.slice(0, 4).join(', ')}` : 'Profil importiert!'); go('profiles');
  });
  d.el.querySelector('#impgo').onclick = () => run(d.el.querySelector('#impc').value);
  d.el.querySelector('#impc').onkeydown = (e) => { if (e.key === 'Enter') run(e.target.value); };
  const dz = d.el.querySelector('#impdz');
  dz.ondragover = (e) => { e.preventDefault(); dz.classList.add('over'); }; dz.ondragleave = () => dz.classList.remove('over');
  dz.ondrop = guard(async (e) => { e.preventDefault(); dz.classList.remove('over'); const f = e.dataTransfer.files[0]; if (!f) return; const c = await ChunkCode.decode(f).catch(() => null); if (!c) throw new Error('Kein gültiger Chunk-Code im Bild gefunden.'); run(c); });
}

/* ---- Mod-Verwaltung ---- */
async function renderManage(p) {
  content.innerHTML = `<h2>Meine Mods <small>${esc(p.name)} · Minecraft ${esc(p.mcVersion)}</small><span class="row" style="margin-left:auto;gap:8px"><button class="b" id="mgBack">← Entdecken</button><button class="b" id="mgChk">Updates prüfen</button><button class="b primary" id="mgAll" disabled>Alle aktualisieren</button></span></h2>
    <div class="row" style="margin-bottom:12px"><input id="mgQ" placeholder="Filtern…" style="flex:1"></div><div id="mgList" class="mglist"><div class="empty">Lade…</div></div>`;
  $('#mgBack').onclick = () => { mrState.view = 'browse'; renderMods(); };
  let rows = [];
  const draw = () => {
    const q = $('#mgQ').value.trim().toLowerCase(), box = $('#mgList'); const vis = rows.filter((r) => !q || r.title.toLowerCase().includes(q));
    const ups = rows.filter((r) => r.latest).length; $('#mgAll').disabled = !ups; $('#mgAll').textContent = ups ? `Alle aktualisieren (${ups})` : 'Alle aktuell';
    box.innerHTML = vis.length ? '' : '<div class="empty">Nichts gefunden.</div>';
    for (const r of vis) {
      const el = document.createElement('div'); el.className = 'mgcard' + (r.disabled ? ' off' : '');
      el.innerHTML = `<img src="${esc(r.icon || '')}" onerror="this.style.visibility='hidden'"><div class="mgmeta"><b title="${esc(r.title)}">${esc(r.title)}</b><span class="mute">${esc(r.type)} · ${r.local ? 'lokale Datei' : r.version ? 'v' + esc(r.version.number) : '…'}${r.latest ? ` <span class="mgnew">→ v${esc(r.latest.number)}</span>` : ''}</span></div>
        <div class="mgbtn">${r.latest ? '<button class="b primary mini" data-a="up">⬆ Update</button>' : ''}${r.local ? '' : '<button class="b mini" data-a="ver">Version ▾</button>'}<label class="swt" title="Aktiv"><input type="checkbox" data-a="tg" ${r.disabled ? '' : 'checked'}><i></i></label><button class="b mini danger" data-a="rm" title="Entfernen">✕</button></div>`;
      el.onclick = guard(async (e) => {
        const a = e.target.dataset.a || e.target.closest('[data-a]')?.dataset.a; if (!a) return;
        if (a === 'up') { e.target.disabled = true; e.target.textContent = 'Lade…'; await api('mods:setVersion', p.id, r.projectId, r.latest.id); toast(r.title + ' aktualisiert.'); load(); }
        else if (a === 'rm') { if (!confirm(`„${r.title}“ entfernen?`)) return; await api('profiles:removeMod', p.id, r.projectId); load(); }
        else if (a === 'tg') { await api('mods:toggle', p.id, r.projectId); r.disabled = !r.disabled; el.classList.toggle('off', r.disabled); }
        else if (a === 'ver') verPicker(r, e.target);
      });
      box.append(el);
    }
  };
  const verPicker = async (r, anchor) => {
    document.querySelectorAll('.verpop').forEach((x) => x.remove());
    const pop = document.createElement('div'); pop.className = 'verpop'; pop.innerHTML = '<div class="mute" style="padding:8px">Lade Versionen…</div>'; anchor.closest('.mgcard').append(pop);
    const close = (ev) => { if (!pop.contains(ev.target)) { pop.remove(); document.removeEventListener('mousedown', close, true); } }; setTimeout(() => document.addEventListener('mousedown', close, true), 0);
    let vs; try { vs = await api('mods:versions', p.id, r.projectId); } catch (e) { pop.textContent = e.message; return; }
    pop.innerHTML = vs.length ? vs.map((v) => `<div class="verrow ${r.version && v.id === r.version.id ? 'cur' : ''}" data-id="${v.id}"><b>v${esc(v.number)}</b><span class="tag">${esc(v.type)}</span><small class="mute">${new Date(v.date).toLocaleDateString('de-DE')}</small></div>`).join('') : '<div class="mute" style="padding:8px">Keine Versionen für dieses Profil.</div>';
    pop.querySelectorAll('.verrow').forEach((row) => (row.onclick = guard(async () => { if (r.version && row.dataset.id === r.version.id) return pop.remove(); pop.innerHTML = '<div class="mute" style="padding:8px">Installiere…</div>'; await api('mods:setVersion', p.id, r.projectId, row.dataset.id); toast('Version gewechselt.'); load(); })));
  };
  const load = guard(async () => {
    const quick = await api('profiles:installed', p.id); rows = quick.map((i) => ({ ...i, file: i.file, local: String(i.projectId).startsWith('local:'), disabled: /\.disabled$/i.test(i.file || ''), version: null, latest: null })); draw();
    rows = await api('mods:list', p.id); draw();
  });
  $('#mgQ').oninput = draw; $('#mgChk').onclick = () => load();
  $('#mgAll').onclick = guard(async () => { const todo = rows.filter((r) => r.latest); $('#mgAll').disabled = true; let n = 0; for (const r of todo) { $('#mgAll').textContent = `Aktualisiere ${++n}/${todo.length}…`; try { await api('mods:setVersion', p.id, r.projectId, r.latest.id); } catch {} } toast(`${n} aktualisiert.`); load(); });
  load();
}

async function openMoments(p) {
  const d = dlg(`<h3 style="margin:0 0 4px">Momente · ${esc(p.name)}</h3><div class="mute" style="margin-bottom:10px">Im Spiel Taste N drücken, um einen Moment zu markieren. Screenshots (F2) um die Zeit werden dazugelegt.</div><div id="momL" class="momgrid"><div class="empty">Lade…</div></div>`);
  let list = []; try { list = await api('moments:list', p.id); } catch (e) { d.el.querySelector('#momL').textContent = e.message; return; }
  d.el.querySelector('#momL').innerHTML = list.length ? list.map((m) => `<div class="mom">${m.img ? `<img src="${m.img}">` : '<div class="momno">kein Screenshot</div>'}<b>${new Date(m.t).toLocaleString('de-DE')}</b><small class="mute">${esc(String(m.dim))} · ${m.x} ${m.y} ${m.z}</small></div>`).join('') : '<div class="empty">Noch keine Momente.</div>';
}

/* Beim ersten Start eines Fabric-Profils fragen: Hotwire / Cheat-Modus (später jederzeit unter Profil → Ändern) */
async function askOptional(p) {
  if (!p || p.optAsked || p.loader !== 'fabric') return;
  await new Promise((res) => {
    const d = dlg(`<h3 style="margin:0 0 4px">Zusatz-Mods für dieses Profil</h3><div class="mute" style="margin-bottom:12px">Optional. Du kannst das später jederzeit unter Profile → Ändern umstellen.</div>
      <div class="pickopt"><label class="sw"><input type="checkbox" id="qHot"><span>Hotwire <small>– Mods direkt im Spiel herunterladen und an/aus schalten</small></span></label>
      <label class="sw"><input type="checkbox" id="qCheat"><span>Cheat-Modus <small>– erlaubt Meteor Client (im Spiel standardmäßig aus, Pause-Menü). Auf den meisten Servern verboten (Bann-Gefahr), nur für Singleplayer oder Anarchy-Server.</small></span></label></div>
      <div class="row" style="justify-content:flex-end;margin-top:14px"><button class="b primary" id="qOk">Weiter</button></div>`);
    const done = async () => { try { S = await api('profiles:save', { id: p.id, name: p.name, mcVersion: p.mcVersion, loader: p.loader, ram: p.ram, hotwire: d.el.querySelector('#qHot').checked, cheat: d.el.querySelector('#qCheat').checked, optAsked: true }); } catch {} d.close(); res(); };
    d.el.querySelector('#qOk').onclick = done;
  });
}
