/* UI wiring for the sorting & searching visualiser.
   All algorithm logic lives in algorithms.js; this file only plays frames. */
(function () {
  "use strict";
  const { ALGORITHMS, SEARCH_ALGORITHMS } = window.DsaAlgorithms;
  const MODES = { sorting: ALGORITHMS, searching: SEARCH_ALGORITHMS };

  const els = {
    tabs: document.querySelector(".tabs"),
    tabSorting: document.getElementById("tab-sorting"),
    tabSearching: document.getElementById("tab-searching"),
    algorithm: document.getElementById("algorithm"),
    targetWrap: document.getElementById("target-wrap"),
    target: document.getElementById("target"),
    targetRandom: document.getElementById("target-random"),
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
    statSwapLabel: document.getElementById("stat-swap-label"),
    infoName: document.getElementById("info-name"),
    infoTime: document.getElementById("info-time"),
    infoSpace: document.getElementById("info-space"),
    infoBest: document.getElementById("info-best"),
    legendCompare: document.getElementById("legend-compare"),
    legendSwap: document.getElementById("legend-swap"),
    legendSwapDot: document.getElementById("legend-swap-dot"),
    legendSorted: document.getElementById("legend-sorted"),
  };

  let mode = "sorting";
  let values = [];
  let frames = [];
  let index = 0;
  let timer = null;
  let comparisons = 0;
  let swaps = 0;

  function fillAlgorithmOptions() {
    els.algorithm.innerHTML = "";
    for (const [key, algo] of Object.entries(MODES[mode])) {
      const option = document.createElement("option");
      option.value = key;
      option.textContent = algo.name;
      els.algorithm.appendChild(option);
    }
  }

  function randomValues(count) {
    // Unique-ish heights look clearer; values stay between 8 and 100.
    const pool = new Set();
    while (pool.size < count) pool.add(8 + Math.floor(Math.random() * 93));
    return [...pool];
  }

  function pickExistingTarget() {
    if (values.length) els.target.value = values[Math.floor(Math.random() * values.length)];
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
      if ((frame.eliminated || []).includes(i)) bar.classList.add("eliminated");
      if (frame.compare.includes(i)) bar.classList.add("compare");
      if (frame.swap && frame.swap.includes(i)) bar.classList.add("swap");
      if (frame.found === i) bar.classList.add("found");
      bar.style.height = `${Math.max(6, (value / max) * 92)}%`;
      const label = document.createElement("span");
      label.textContent = value;
      bar.appendChild(label);
      els.bars.appendChild(bar);
    });
    els.note.textContent = frame.note;
    els.statStep.textContent = `${index + 1} / ${frames.length}`;
    els.statCompare.textContent = comparisons;
    if (mode === "searching") {
      const found = frames[index] && frames[index].found;
      els.statSwap.textContent = found >= 0 ? `pos ${found + 1}` : "—";
    } else {
      els.statSwap.textContent = swaps;
    }
  }

  function applyFrame(frame) {
    // Sorting compares two bars; searching checks one bar per comparison.
    if (mode === "searching" ? frame.compare.length >= 1 && frame.found < 0 : frame.compare.length > 1) comparisons++;
    if (frame.swap) swaps++;
    render(frame);
  }

  function rebuild(keepValues) {
    stop();
    if (!keepValues) {
      values = randomValues(Number(els.size.value));
      if (mode === "searching") pickExistingTarget();
    }
    const algo = MODES[mode][els.algorithm.value];
    frames = mode === "searching"
      ? algo.run(values, Number(els.target.value))
      : algo.run(values);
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

  function setMode(next) {
    if (next === mode) return;
    const direction = next === "searching" ? "slide-from-right" : "slide-from-left";
    mode = next;
    els.tabs.dataset.mode = mode;
    els.tabSorting.classList.toggle("active", mode === "sorting");
    els.tabSearching.classList.toggle("active", mode === "searching");
    els.tabSorting.setAttribute("aria-selected", String(mode === "sorting"));
    els.tabSearching.setAttribute("aria-selected", String(mode === "searching"));
    els.targetWrap.hidden = mode !== "searching";
    els.statSwapLabel.textContent = mode === "searching" ? "found at" : "swaps / moves";
    els.legendCompare.textContent = mode === "searching" ? "checking" : "comparing";
    els.legendSwap.hidden = els.legendSwapDot.hidden = mode === "searching";
    els.legendSorted.textContent = mode === "searching" ? "found / ruled out (dim)" : "in final place";
    fillAlgorithmOptions();
    if (mode === "searching" && !els.target.value) pickExistingTarget();
    els.bars.classList.remove("slide-from-left", "slide-from-right");
    void els.bars.offsetWidth; // restart the directional slide
    els.bars.classList.add(direction);
    rebuild(true);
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

  function playTimer() {
    stop();
    timer = setInterval(() => { if (!advance()) stop(); }, delayMs());
  }

  els.play.addEventListener("click", () => {
    if (timer) { stop(); els.play.textContent = "▶ Play"; return; }
    if (index >= frames.length - 1) rebuild(true);
    els.play.textContent = "⏸ Pause";
    playTimer();
  });
  els.step.addEventListener("click", () => {
    stop(); els.play.textContent = "▶ Play"; advance();
  });
  els.shuffle.addEventListener("click", () => rebuild(false));
  els.reset.addEventListener("click", () => rebuild(true));
  els.algorithm.addEventListener("change", () => rebuild(true));
  els.size.addEventListener("input", () => rebuild(false));
  els.speed.addEventListener("input", () => { if (timer) playTimer(); });
  els.tabSorting.addEventListener("click", () => setMode("sorting"));
  els.tabSearching.addEventListener("click", () => setMode("searching"));
  els.target.addEventListener("change", () => rebuild(true));
  els.targetRandom.addEventListener("click", () => { pickExistingTarget(); rebuild(true); });

  fillAlgorithmOptions();
  rebuild(false);
})();
