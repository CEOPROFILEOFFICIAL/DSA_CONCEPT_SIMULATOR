/* UI wiring for the sorting visualiser. All algorithm logic lives in algorithms.js. */
(function () {
  "use strict";
  const { ALGORITHMS } = window.DsaAlgorithms;

  const els = {
    algorithm: document.getElementById("algorithm"),
    size: document.getElementById("size"),
    speed: document.getElementById("speed"),
    bars: document.getElementById("bars"),
    note: document.getElementById("note"),
    play: document.getElementById("play"),
    step: document.getElementById("step"),
    shuffle: document.getElementById("shuffle"),
    reset: document.getElementById("reset"),
    statStep: document.getElementById("stat-step"),
    statCompare: document.getElementById("stat-compare"),
    statSwap: document.getElementById("stat-swap"),
    infoName: document.getElementById("info-name"),
    infoTime: document.getElementById("info-time"),
    infoSpace: document.getElementById("info-space"),
    infoBest: document.getElementById("info-best"),
  };

  for (const [key, algo] of Object.entries(ALGORITHMS)) {
    const option = document.createElement("option");
    option.value = key;
    option.textContent = algo.name;
    els.algorithm.appendChild(option);
  }

  let values = [];
  let frames = [];
  let index = 0;
  let timer = null;
  let comparisons = 0;
  let swaps = 0;

  function randomValues(count) {
    // Unique-ish heights look clearer; values stay between 8 and 100.
    const pool = new Set();
    while (pool.size < count) pool.add(8 + Math.floor(Math.random() * 93));
    return [...pool];
  }

  function delayMs() {
    return 620 - Number(els.speed.value) * 56; // speed 1 -> 564ms, speed 10 -> 60ms
  }

  function render(frame) {
    const max = Math.max(...frame.values, 1);
    els.bars.innerHTML = "";
    frame.values.forEach((value, i) => {
      const bar = document.createElement("div");
      bar.className = "bar";
      if (frame.sorted.includes(i)) bar.classList.add("sorted");
      if (frame.compare.includes(i)) bar.classList.add("compare");
      if (frame.swap && frame.swap.includes(i)) bar.classList.add("swap");
      bar.style.height = `${Math.max(6, (value / max) * 92)}%`;
      const label = document.createElement("span");
      label.textContent = value;
      bar.appendChild(label);
      els.bars.appendChild(bar);
    });
    els.note.textContent = frame.note;
    els.statStep.textContent = `${index + 1} / ${frames.length}`;
    els.statCompare.textContent = comparisons;
    els.statSwap.textContent = swaps;
  }

  function applyFrame(frame) {
    if (frame.compare.length > 1) comparisons++;
    if (frame.swap) swaps++;
    render(frame);
  }

  function rebuild(keepValues) {
    stop();
    if (!keepValues) values = randomValues(Number(els.size.value));
    const algo = ALGORITHMS[els.algorithm.value];
    frames = algo.run(values);
    index = 0;
    comparisons = 0;
    swaps = 0;
    els.infoName.textContent = algo.name;
    els.infoTime.textContent = algo.time;
    els.infoSpace.textContent = algo.space;
    els.infoBest.textContent = algo.bestFor;
    render(frames[0]);
    els.play.textContent = "▶ Play";
  }

  function advance() {
    if (index >= frames.length - 1) {
      stop();
      els.play.textContent = "↺ Replay";
      return false;
    }
    index++;
    applyFrame(frames[index]);
    if (index >= frames.length - 1) {
      stop();
      els.play.textContent = "↺ Replay";
    }
    return true;
  }

  function stop() {
    if (timer) clearInterval(timer);
    timer = null;
  }

  els.play.addEventListener("click", () => {
    if (timer) {
      stop();
      els.play.textContent = "▶ Play";
      return;
    }
    if (index >= frames.length - 1) rebuild(true);
    els.play.textContent = "⏸ Pause";
    timer = setInterval(() => {
      if (!advance()) stop();
    }, delayMs());
  });

  els.step.addEventListener("click", () => {
    stop();
    els.play.textContent = "▶ Play";
    advance();
  });

  els.shuffle.addEventListener("click", () => rebuild(false));
  els.reset.addEventListener("click", () => rebuild(true));
  els.algorithm.addEventListener("change", () => rebuild(true));
  els.size.addEventListener("input", () => rebuild(false));
  els.speed.addEventListener("input", () => {
    if (!timer) return;
    stop();
    els.play.textContent = "⏸ Pause";
    timer = setInterval(() => {
      if (!advance()) stop();
    }, delayMs());
  });

  rebuild(false);
})();
