// App Từ vựng IT tiếng Nhật — frontend gọi REST API Spring Boot
const THEMES = ["Quy trình phát triển","Thiết kế & đặc tả","Test & chất lượng",
  "Vận hành & bảo trì","Họp & báo cáo","Java & Spring"];
let user = null, words = [], stats = [], tab = "home";
let authMode = "register", showPw = false;
let session = null; // phiên học/quiz hiện tại
const $ = s => document.querySelector(s);
const esc = s => (s ?? "").toString().replace(/[&<>"]/g, c => ({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;"}[c]));

async function api(path, opts = {}) {
  const res = await fetch(path, {headers: {"Content-Type": "application/json"}, ...opts});
  const data = await res.json().catch(() => ({}));
  if (!res.ok) throw new Error(data.message || "Có lỗi xảy ra, thử lại nhé.");
  return data;
}
function toast(msg) {
  const t = document.createElement("div"); t.className = "toast"; t.textContent = msg;
  document.body.appendChild(t); setTimeout(() => t.remove(), 2600);
}
function speak(text) {
  if (!("speechSynthesis" in window)) return toast("Trình duyệt này chưa hỗ trợ phát âm.");
  const u = new SpeechSynthesisUtterance(text); u.lang = "ja-JP"; u.rate = 0.9;
  speechSynthesis.cancel(); speechSynthesis.speak(u);
}
const learnedCount = () => words.filter(w => w.learned).length;
function streak() {
  const days = new Set(stats.filter(s => s.activities > 0).map(s => s.date));
  let n = 0; const d = new Date();
  if (!days.has(d.toISOString().slice(0,10))) d.setDate(d.getDate() - 1);
  while (days.has(d.toISOString().slice(0,10))) { n++; d.setDate(d.getDate() - 1); }
  return n;
}
async function loadAll() {
  [words, stats] = await Promise.all([api("/api/words"), api("/api/stats")]);
}
async function recordStudy(xp) {
  user = await api("/api/study", {method: "POST", body: JSON.stringify({xp})});
  stats = await api("/api/stats");
}

/* ---------- Đăng nhập: Bước 1 tài khoản, Bước 2 tên hiển thị ---------- */
function renderAuth(error = "") {
  $("#app").innerHTML = `
  <div class="auth"><div class="auth-box card">
    <img class="mascot" src="/assets/mascot.gif" alt="Bé rồng mint học tiếng Nhật">
    <h1>Từ vựng IT tiếng Nhật</h1>
    <p class="sub">Học cùng bé rồng mint, mỗi ngày một chút thôi 🐲</p>
    <p class="step">BƯỚC 1 · TÀI KHOẢN</p>
    <div class="tabs">
      <button class="${authMode==="register"?"on":""}" onclick="setAuthMode('register')">Tạo tài khoản</button>
      <button class="${authMode==="login"?"on":""}" onclick="setAuthMode('login')">Đăng nhập</button>
    </div>
    ${error ? `<div class="err">${esc(error)}</div>` : ""}
    <form onsubmit="submitAuth(event)">
      <div class="field"><label>Email</label>
        <input id="email" type="email" required placeholder="ban@example.com" autocomplete="email"></div>
      <div class="field"><label>Mật khẩu</label>
        <div class="pw"><input id="password" type="${showPw?"text":"password"}" required minlength="6"
          placeholder="Ít nhất 6 ký tự" autocomplete="${authMode==="register"?"new-password":"current-password"}">
        <button type="button" onclick="togglePw()">${showPw?"Ẩn":"Hiện"}</button></div></div>
      ${authMode==="register" ? `<div class="field"><label>Nhập lại mật khẩu</label>
        <input id="confirm" type="${showPw?"text":"password"}" required placeholder="Nhập lại cho chắc nhé"></div>` : ""}
      <button class="btn btn-block">${authMode==="register"?"Tạo tài khoản 🎉":"Đăng nhập"}</button>
    </form>
    <p class="muted" style="margin-top:14px">Chưa có nút Google/Facebook giả đâu —
      sau này gắn OAuth2 thật theo hướng dẫn trong README nhé.</p>
  </div></div>`;
}
function setAuthMode(m) { authMode = m; renderAuth(); }
function togglePw() {
  const email = $("#email")?.value || "";
  showPw = !showPw; renderAuth(); $("#email").value = email;
}
async function submitAuth(e) {
  e.preventDefault();
  const body = {email: $("#email").value, password: $("#password").value};
  if (authMode === "register") body.confirmPassword = $("#confirm").value;
  try {
    user = await api(`/api/auth/${authMode}`, {method: "POST", body: JSON.stringify(body)});
    await loadAll();
    user.displayName ? renderApp() : renderNameStep();
  } catch (err) { renderAuth(err.message); }
}
function renderNameStep(error = "") {
  $("#app").innerHTML = `
  <div class="auth"><div class="auth-box card">
    <img class="mascot" src="/assets/mascot.gif" alt="Bé rồng mint">
    <h1>Sắp xong rồi!</h1>
    <p class="step">BƯỚC 2 · TÊN HIỂN THỊ</p>
    <p class="sub">Bé rồng nên gọi bạn là gì nè?</p>
    ${error ? `<div class="err">${esc(error)}</div>` : ""}
    <form onsubmit="submitName(event)">
      <div class="field"><label>Tên hiển thị</label>
        <input id="displayName" required maxlength="40" placeholder="Ví dụ: Hieu"></div>
      <button class="btn btn-mint btn-block">Bắt đầu học thôi 🚀</button>
    </form>
  </div></div>`;
}
async function submitName(e) {
  e.preventDefault();
  try {
    user = await api("/api/auth/profile", {method: "PUT",
      body: JSON.stringify({displayName: $("#displayName").value})});
    renderApp(); toast(`Chào ${user.displayName}! Học vui nhé 🐲`);
  } catch (err) { renderNameStep(err.message); }
}
async function logout() {
  await api("/api/auth/logout", {method: "POST"}).catch(() => {});
  user = null; words = []; stats = []; session = null; renderAuth();
}

/* ---------- Khung app ---------- */
function greeting() {
  const h = new Date().getHours();
  return h < 11 ? "Chào buổi sáng" : h < 18 ? "Chào buổi chiều" : "Chào buổi tối";
}
function renderApp() {
  const dark = localStorage.getItem("theme") === "dark";
  document.body.classList.toggle("dark", dark);
  $("#app").innerHTML = `
  <header><div class="head-in">
    <img class="head-mascot" src="/assets/mascot.gif" alt="Bé rồng mint">
    <div><h1>${greeting()}, ${esc(user.displayName)}!</h1>
      <div class="chips">
        <span class="chip">🔥 ${streak()} ngày liên tục</span>
        <span class="chip">⭐ Cấp ${user.level} · ${user.xp} XP</span>
        <span class="chip">📚 Đã thuộc ${learnedCount()}/${words.length}</span>
      </div></div>
    <div class="head-actions">
      <button onclick="toggleTheme()">${dark ? "☀️ Sáng" : "🌙 Tối"}</button>
      <button onclick="logout()">Đăng xuất</button>
    </div>
  </div></header>
  <main class="wrap" id="main"></main>
  <nav>
    ${[["home","🏠 Hôm nay"],["book","📖 Sổ từ"],["quiz","🎮 Quiz"],["stats","📊 Thống kê"],["add","➕ Thêm từ"]]
      .map(([k,label]) => `<button class="${tab===k?"on":""}" onclick="go('${k}')">${label}</button>`).join("")}
  </nav>`;
  ({home: viewHome, book: viewBook, quiz: viewQuizHome, stats: viewStats, add: () => viewForm()})[tab]();
}
function go(t) { tab = t; session = null; renderApp(); }
function toggleTheme() {
  localStorage.setItem("theme", document.body.classList.contains("dark") ? "light" : "dark");
  renderApp();
}
function todayDone() {
  const today = new Date().toISOString().slice(0,10);
  return stats.find(s => s.date === today)?.activities || 0;
}
function viewHome() {
  const unlearned = words.filter(w => !w.learned).length;
  const goals = [
    ["Học 5 từ hôm nay", session?.doneToday || todayDone() > 0],
    ["Ôn các từ chưa thuộc", unlearned === 0],
    ["Làm 1 lượt quiz", todayDone() >= 2],
  ];
  const done = goals.filter(g => g[1]).length;
  $("#main").innerHTML = `
  <div class="card goal"><h2>🎯 Mục tiêu hôm nay</h2>
    <div class="bar"><i style="width:${done/goals.length*100}%"></i></div>
    <ul>${goals.map(g => `<li>${g[1] ? "✅" : "⬜"} ${g[0]}</li>`).join("")}</ul>
    <div class="shortcut">
      <button class="btn btn-mint" onclick="startCards('today')">Học 5 từ hôm nay</button>
      <button class="btn btn-yellow" onclick="go('quiz')">Làm quiz</button>
      <button class="btn-ghost" onclick="startCards('review')">Ôn tập (${unlearned} từ chưa thuộc)</button>
    </div></div>
  <div class="grid">${THEMES.map(theme => {
    const list = words.filter(w => w.theme === theme);
    const got = list.filter(w => w.learned).length;
    return `<div class="card"><h3>${theme}</h3>
      <p class="muted">Đã thuộc ${got}/${list.length} từ</p>
      <div class="bar"><i style="width:${list.length ? got/list.length*100 : 0}%"></i></div></div>`;
  }).join("")}</div>`;
}

/* ---------- Flashcard: hôm nay / ôn tập ---------- */
function startCards(mode) {
  const pool = mode === "today"
    ? [...words.filter(w => !w.learned), ...words.filter(w => w.learned)].slice(0, 5)
    : words.filter(w => !w.learned).sort(() => Math.random() - .5).slice(0, 10);
  if (!pool.length) return toast("Không còn từ nào để học, giỏi quá! 🎉");
  session = {type: "cards", mode, pool, i: 0, flipped: false, known: 0};
  renderApp(); viewCard();
}
function viewCard() {
  const s = session, w = s.pool[s.i];
  $("#main").innerHTML = `
  <p class="center muted">${s.mode === "today" ? "🌸 5 từ hôm nay" : "🔁 Ôn tập"} · ${s.i+1}/${s.pool.length}</p>
  <div class="flash ${s.flipped ? "flipped" : ""}" onclick="flipCard()">
    <div class="flash-in">
      <div class="face front"><span class="theme-tag">${esc(w.theme)}</span>
        <div class="term">${esc(w.term)}</div><div class="reading">${esc(w.reading)}</div>
        <p class="muted">Chạm vào thẻ để lật xem nghĩa</p></div>
      <div class="face back"><div class="meaning">${esc(w.meaning)}</div>
        <div class="example">${esc(w.exampleJp)}<small>${esc(w.exampleVi)}</small></div></div>
    </div></div>
  <div class="actions">
    <button class="icon-btn" title="Nghe phát âm" onclick="speak('${esc(w.term)}。${esc(w.exampleJp)}')">🔊</button>
    <button class="btn" onclick="answerCard(false)">Chưa thuộc</button>
    <button class="btn btn-mint" onclick="answerCard(true)">Đã thuộc ✓</button>
  </div>`;
}
function flipCard() { session.flipped = !session.flipped; viewCard(); }
async function answerCard(known) {
  const s = session, w = s.pool[s.i];
  if (known && !w.learned) {
    const updated = await api(`/api/words/${w.id}/learned`, {method: "PATCH"});
    Object.assign(words.find(x => x.id === w.id), updated); s.known++;
  } else if (!known && w.learned) {
    const updated = await api(`/api/words/${w.id}/learned`, {method: "PATCH"});
    Object.assign(words.find(x => x.id === w.id), updated);
  }
  s.i++; s.flipped = false;
  if (s.i < s.pool.length) return viewCard();
  await recordStudy(10 + s.known * 5);
  $("#main").innerHTML = `<div class="card center">
    <img class="mascot" src="/assets/mascot.gif" alt="Bé rồng mint">
    <h2>Học xong rồi, giỏi lắm! 🎉</h2>
    <p class="muted">Đã thuộc ${s.known}/${s.pool.length} từ trong lượt này · +${10 + s.known*5} XP</p>
    <div class="actions"><button class="btn btn-mint" onclick="go('home')">Về trang chủ</button>
    <button class="btn btn-yellow" onclick="go('quiz')">Làm quiz luôn</button></div></div>`;
  renderHeaderOnly();
}
function renderHeaderOnly() { const keep = $("#main").innerHTML; renderApp(); $("#main").innerHTML = keep; }

/* ---------- Sổ từ ---------- */
let bookFilter = {q: "", theme: "all", fav: false};
function viewBook() {
  const list = words.filter(w =>
    (bookFilter.theme === "all" || w.theme === bookFilter.theme) &&
    (!bookFilter.fav || w.favorite) &&
    (w.term + w.reading + w.meaning).toLowerCase().includes(bookFilter.q.toLowerCase()));
  $("#main").innerHTML = `
  <div class="toolbar">
    <input placeholder="🔎 Tìm từ, cách đọc hoặc nghĩa..." value="${esc(bookFilter.q)}"
      oninput="bookFilter.q=this.value;viewBook();const i=document.querySelector('.toolbar input');i.focus();i.setSelectionRange(i.value.length,i.value.length)">
    <select onchange="bookFilter.theme=this.value;viewBook()">
      <option value="all">Tất cả chủ đề</option>
      ${THEMES.map(t => `<option ${bookFilter.theme===t?"selected":""}>${t}</option>`).join("")}
    </select>
    <button class="btn-ghost" onclick="bookFilter.fav=!bookFilter.fav;viewBook()">
      ${bookFilter.fav ? "⭐ Đang lọc yêu thích" : "☆ Yêu thích"}</button>
  </div>
  ${list.length ? list.map(w => `
    <div class="card word"><div class="sp">
      <div class="t">${esc(w.term)} <span class="reading" style="font-size:16px">${esc(w.reading)}</span></div>
      <div class="m">${esc(w.meaning)} · ${esc(w.theme)}</div>
      <div class="muted">${esc(w.exampleJp)}</div></div>
      <button class="mini" onclick="speak('${esc(w.term)}')">🔊</button>
      <button class="mini ${w.favorite?"fav":""}" onclick="toggleFav(${w.id})">${w.favorite?"⭐":"☆"}</button>
      <button class="mini ${w.learned?"learned":""}" onclick="toggleLearned(${w.id})">${w.learned?"Đã thuộc ✓":"Chưa thuộc"}</button>
      <button class="mini" onclick="viewForm(${w.id})">Sửa</button>
      <button class="mini" onclick="deleteWord(${w.id})">Xoá</button>
    </div>`).join("") : `<div class="card center"><p class="muted">Chưa có từ nào khớp. Thêm từ mới nhé!</p></div>`}`;
}
async function toggleFav(id) {
  const u = await api(`/api/words/${id}/favorite`, {method: "PATCH"});
  Object.assign(words.find(w => w.id === id), u); viewBook();
}
async function toggleLearned(id) {
  const u = await api(`/api/words/${id}/learned`, {method: "PATCH"});
  Object.assign(words.find(w => w.id === id), u); viewBook();
}
async function deleteWord(id) {
  if (!confirm("Xoá từ này khỏi sổ của bạn nhé?")) return;
  await api(`/api/words/${id}`, {method: "DELETE"});
  words = words.filter(w => w.id !== id); toast("Đã xoá từ."); viewBook();
}

/* ---------- Thêm / sửa từ ---------- */
function viewForm(id = null) {
  const w = id ? words.find(x => x.id === id) : {};
  $("#main").innerHTML = `<div class="card"><h2>${id ? "✏️ Sửa từ" : "➕ Thêm từ mới"}</h2>
  <form onsubmit="submitWord(event, ${id || "null"})">
    ${[["term","Từ tiếng Nhật *",w.term],["reading","Cách đọc",w.reading],
       ["meaning","Nghĩa tiếng Việt *",w.meaning],["exampleJp","Câu ví dụ tiếng Nhật",w.exampleJp],
       ["exampleVi","Dịch câu ví dụ",w.exampleVi]].map(([name,label,val]) => `
      <div class="field"><label>${label}</label>
      <input name="${name}" value="${esc(val || "")}" ${label.includes("*") ? "required" : ""}></div>`).join("")}
    <div class="field"><label>Chủ đề</label><select name="theme">
      ${THEMES.map(t => `<option ${w.theme===t?"selected":""}>${t}</option>`).join("")}</select></div>
    <button class="btn btn-mint btn-block">${id ? "Lưu thay đổi" : "Thêm vào sổ từ"}</button>
  </form></div>`;
}
async function submitWord(e, id) {
  e.preventDefault();
  const body = Object.fromEntries(new FormData(e.target).entries());
  try {
    if (id) {
      const u = await api(`/api/words/${id}`, {method: "PUT", body: JSON.stringify(body)});
      Object.assign(words.find(w => w.id === id), u);
    } else {
      words.push(await api("/api/words", {method: "POST", body: JSON.stringify(body)}));
    }
    toast("Đã lưu từ 🎉"); go("book");
  } catch (err) { toast(err.message); }
}

/* ---------- Quiz ---------- */
function viewQuizHome() {
  $("#main").innerHTML = `<div class="card center">
    <img class="mascot" src="/assets/mascot.gif" alt="Bé rồng mint">
    <h2>🎮 Quiz trắc nghiệm</h2>
    <p class="muted">10 câu, 4 đáp án. Trả lời đúng liên tiếp để ăn ⭐ Combo và nhiều XP hơn!</p>
    <button class="btn btn-yellow" onclick="startQuiz()">Bắt đầu quiz</button></div>`;
}
function shuffle(a) { return [...a].sort(() => Math.random() - .5); }
function startQuiz() {
  if (words.length < 4) return toast("Cần ít nhất 4 từ để làm quiz.");
  const qs = shuffle(words).slice(0, 10).map(w => ({
    word: w, options: shuffle([w, ...shuffle(words.filter(x => x.id !== w.id)).slice(0, 3)]),
  }));
  session = {type: "quiz", qs, i: 0, score: 0, combo: 0, bestCombo: 0, picked: null, correctIds: []};
  viewQuiz();
}
function viewQuiz() {
  const s = session, q = s.qs[s.i];
  $("#main").innerHTML = `<div class="card">
    <p class="muted">Câu ${s.i+1}/${s.qs.length} · Điểm: ${s.score}
      ${s.combo >= 2 ? `· <span class="combo">⭐ Combo x${s.combo}</span>` : ""}</p>
    <div class="bar"><i style="width:${s.i/s.qs.length*100}%"></i></div>
    <h2 class="center" style="font-size:40px;margin:18px 0 2px">${esc(q.word.term)}</h2>
    <p class="center reading">${esc(q.word.reading)}</p>
    <p class="center muted">Nghĩa đúng là gì nè?</p>
    ${q.options.map(o => {
      let cls = "opt";
      if (s.picked !== null) {
        if (o.id === q.word.id) cls += " right";
        else if (o.id === s.picked) cls += " wrong";
      }
      return `<button class="${cls}" ${s.picked!==null?"disabled":""} onclick="pickQuiz(${o.id})">${esc(o.meaning)}</button>`;
    }).join("")}
    ${s.picked !== null ? `<div class="actions"><button class="btn btn-mint" onclick="nextQuiz()">
      ${s.i+1 < s.qs.length ? "Câu tiếp theo →" : "Xem kết quả 🏁"}</button></div>` : ""}
  </div>`;
}
function pickQuiz(id) {
  const s = session, q = s.qs[s.i];
  s.picked = id;
  if (id === q.word.id) {
    s.combo++; s.bestCombo = Math.max(s.bestCombo, s.combo);
    s.score += 10 + (s.combo - 1) * 2; s.correctIds.push(q.word.id);
  } else s.combo = 0;
  viewQuiz();
}
async function nextQuiz() {
  const s = session;
  s.i++; s.picked = null;
  if (s.i < s.qs.length) return viewQuiz();
  await recordStudy(s.score);
  $("#main").innerHTML = `<div class="card center">
    <img class="mascot" src="/assets/mascot.gif" alt="Bé rồng mint">
    <h2>${s.score >= 90 ? "Xuất sắc luôn! 🏆" : s.score >= 60 ? "Giỏi lắm! 🎉" : "Cố thêm chút nữa nhé 💪"}</h2>
    <p class="muted">Đúng ${s.correctIds.length}/${s.qs.length} câu · Combo cao nhất x${s.bestCombo} · +${s.score} XP</p>
    <div class="actions">
      <button class="btn btn-mint" onclick="markQuizLearned()">Đánh dấu từ đúng là Đã thuộc</button>
      <button class="btn btn-yellow" onclick="startQuiz()">Chơi lại</button>
      <button class="btn-ghost" onclick="go('home')">Về trang chủ</button>
    </div></div>`;
  renderHeaderOnly();
}
async function markQuizLearned() {
  for (const id of session.correctIds) {
    const w = words.find(x => x.id === id);
    if (w && !w.learned) Object.assign(w, await api(`/api/words/${id}/learned`, {method: "PATCH"}));
  }
  toast("Đã đánh dấu các từ trả lời đúng ✓"); go("home");
}

/* ---------- Thống kê ---------- */
function viewStats() {
  const byDate = Object.fromEntries(stats.map(s => [s.date, s]));
  const last = n => Array.from({length: n}, (_, i) => {
    const d = new Date(); d.setDate(d.getDate() - (n - 1 - i));
    const key = d.toISOString().slice(0,10);
    return {key, label: ["CN","T2","T3","T4","T5","T6","T7"][d.getDay()],
            activities: byDate[key]?.activities || 0};
  });
  const week = last(7), month = last(30);
  const max = Math.max(1, ...week.map(d => d.activities));
  const xpInLevel = user.xp % 100;
  const badges = [
    ["🔥","7 ngày liên tục", streak() >= 7],
    ["📚","Thuộc 10 từ", learnedCount() >= 10],
    ["🌸","Thuộc 25 từ", learnedCount() >= 25],
    ["🏆","Thuộc 48 từ", learnedCount() >= 48],
    ["⭐","Đạt cấp 2", user.level >= 2],
    ["🚀","Đạt cấp 5", user.level >= 5],
    ["🎮","Học 10 lượt", stats.reduce((a,s) => a + s.activities, 0) >= 10],
    ["🐲","Bạn thân bé rồng", user.xp >= 300],
  ];
  $("#main").innerHTML = `
  <div class="card center"><img class="mascot" style="width:170px" src="/assets/mascot.gif" alt="Bé rồng mint">
    <h2>Cấp ${user.level} · ${user.xp} XP</h2>
    <div class="bar"><i style="width:${xpInLevel}%"></i></div>
    <p class="muted">Còn ${100 - xpInLevel} XP nữa lên cấp ${user.level + 1} · 🔥 ${streak()} ngày liên tục</p></div>
  <div class="card" style="margin-top:16px"><h3>📈 7 ngày gần nhất</h3>
    <div class="chart">${week.map(d => `<div class="col">
      <i style="height:${Math.max(4, d.activities/max*100)}px"></i>${d.label}<br>${d.activities} lượt</div>`).join("")}</div></div>
  <div class="card" style="margin-top:16px"><h3>🗓️ Lịch học 30 ngày</h3>
    <div class="heat">${month.map(d =>
      `<i title="${d.key}: ${d.activities} lượt" class="${d.activities>=3?"l3":d.activities===2?"l2":d.activities===1?"l1":""}"></i>`).join("")}</div>
    <p class="muted">Ô càng đậm là ngày đó học càng nhiều.</p></div>
  <div class="card" style="margin-top:16px"><h3>🏅 Huy hiệu</h3>
    <div class="badges">${badges.map(([em,name,got]) =>
      `<div class="badge ${got?"":"locked"}"><div class="em">${em}</div>${name}</div>`).join("")}</div></div>`;
}

/* ---------- Khởi động ---------- */
(async () => {
  try {
    user = await api("/api/auth/me");
    await loadAll();
    user.displayName ? renderApp() : renderNameStep();
  } catch { renderAuth(); }
})();
