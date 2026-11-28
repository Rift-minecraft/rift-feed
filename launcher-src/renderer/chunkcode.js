/* Chunk-Code: 10-stelliger Profil-Code als Minecraft-Chunk (16x16 Bloecke). Die ersten 32 Bloecke tragen den Code (+Pruefsumme), der Rest ist Deko. */
window.ChunkCode = (() => {
  const AB = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789', N = 16, CELL = 20;
  const PAL = [[93, 155, 58], [134, 96, 67], [125, 125, 125], [59, 111, 216]];   // Gras, Erde, Stein, Wasser
  const FRAME = [27, 27, 27];
  const crc = (bits) => { let c = 0; for (const b of bits) c = ((c << 1) & 0x3fff) ^ ((((c >> 13) & 1) ^ b) ? 0x2b3d : 0); return c; };
  const toBits = (code) => { const b = []; for (const ch of code) { const v = AB.indexOf(ch); for (let i = 4; i >= 0; i--) b.push((v >> i) & 1); } const c = crc(b); for (let i = 13; i >= 0; i--) b.push((c >> i) & 1); return b; };
  const rng = (a) => () => { a |= 0; a = (a + 0x6d2b79f5) | 0; let t = Math.imul(a ^ (a >>> 15), 1 | a); t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t; return ((t ^ (t >>> 14)) >>> 0) / 4294967296; };
  function render(code) {
    code = String(code).toUpperCase(); const bits = toBits(code), cv = document.createElement('canvas'); cv.width = cv.height = (N + 2) * CELL; const g = cv.getContext('2d');
    g.fillStyle = `rgb(${FRAME})`; g.fillRect(0, 0, cv.width, cv.height);
    let seed = 0; for (const ch of code) seed = (seed * 31 + AB.indexOf(ch) + 1) | 0; const R = rng(seed);
    for (let i = 0; i < N * N; i++) {
      let v; if (i < 32) v = (bits[i * 2] << 1) | bits[i * 2 + 1]; else v = Math.floor(R() * 4);
      const x = (1 + (i % N)) * CELL, y = (1 + Math.floor(i / N)) * CELL, c = PAL[v];
      g.fillStyle = `rgb(${c})`; g.fillRect(x, y, CELL, CELL);
      for (let px = 0; px < CELL; px += 5) for (let py = 0; py < CELL; py += 5) { const d = Math.floor((R() - 0.5) * 22); g.fillStyle = `rgb(${c[0] + d},${c[1] + d},${c[2] + d})`; g.fillRect(x + px, y + py, 5, 5); }
      g.strokeStyle = 'rgba(0,0,0,.18)'; g.strokeRect(x + .5, y + .5, CELL - 1, CELL - 1);
    }
    return cv;
  }
  const near = (r, g, b) => { let bi = 0, bd = 1e9; PAL.forEach((c, i) => { const d = (c[0] - r) ** 2 + (c[1] - g) ** 2 + (c[2] - b) ** 2; if (d < bd) { bd = d; bi = i; } }); return bi; };
  function readGrid(d, W, x0, y0, size) {
    const cell = size / (N + 2), bits = [];
    for (let i = 0; i < 32; i++) {
      const cx = Math.round(x0 + (1 + (i % N) + 0.5) * cell), cy = Math.round(y0 + (1 + Math.floor(i / N) + 0.5) * cell); let r = 0, g = 0, b = 0, n = 0;
      for (let dx = -2; dx <= 2; dx++) for (let dy = -2; dy <= 2; dy++) { const k = ((cy + dy) * W + (cx + dx)) * 4; if (k < 0 || k >= d.length) continue; r += d[k]; g += d[k + 1]; b += d[k + 2]; n++; }
      if (!n) return null; const v = near(r / n, g / n, b / n); bits.push(v >> 1, v & 1);
    }
    let code = ''; for (let i = 0; i < 10; i++) { let v = 0; for (let j = 0; j < 5; j++) v = (v << 1) | bits[i * 5 + j]; code += AB[v]; }
    let c = 0; for (let j = 0; j < 14; j++) c = (c << 1) | bits[50 + j];
    return crc(bits.slice(0, 50)) === c ? code : null;
  }
  async function decode(file) {
    const bmp = await createImageBitmap(file), W = bmp.width, H = bmp.height, cv = document.createElement('canvas'); cv.width = W; cv.height = H;
    const g = cv.getContext('2d', { willReadFrequently: true }); g.drawImage(bmp, 0, 0); const d = g.getImageData(0, 0, W, H).data;
    let x1 = W, y1 = H, x2 = -1, y2 = -1;   // Rahmen suchen (sehr dunkle Pixel)
    for (let y = 0; y < H; y++) for (let x = 0; x < W; x++) { const k = (y * W + x) * 4; if (d[k + 3] > 200 && d[k] < 50 && d[k + 1] < 50 && d[k + 2] < 50) { if (x < x1) x1 = x; if (x > x2) x2 = x; if (y < y1) y1 = y; if (y > y2) y2 = y; } }
    if (x2 > x1 && y2 > y1) { const r = readGrid(d, W, x1, y1, Math.max(x2 - x1, y2 - y1) + 1); if (r) return r; }
    return readGrid(d, W, 0, 0, Math.min(W, H));
  }
  return { render, decode, AB, _t: { toBits, readGrid, PAL, N, CELL } };
})();
