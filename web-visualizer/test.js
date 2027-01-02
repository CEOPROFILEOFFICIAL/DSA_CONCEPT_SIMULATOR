/* Run with: node test.js */
const assert = require("node:assert");
const { ALGORITHMS, isSorted } = require("./algorithms.js");

const cases = [
  [],
  [42],
  [5, 4, 3, 2, 1],
  [1, 2, 3, 4, 5],
  [7, 3, 7, 1, 9, 3, 5],
  [88, 12, 45, 3, 67, 29, 91, 54, 20, 73],
];

for (const [key, algo] of Object.entries(ALGORITHMS)) {
  for (const input of cases) {
    const frames = algo.run(input);
    assert.ok(frames.length >= 1, `${key}: should produce frames`);
    const final = frames[frames.length - 1].values;
    assert.deepStrictEqual(
      final,
      input.slice().sort((x, y) => x - y),
      `${key}: final frame must be the sorted input for [${input}]`
    );
    assert.ok(isSorted(final), `${key}: final frame must be sorted`);
    for (const f of frames) {
      assert.strictEqual(typeof f.note, "string", `${key}: every frame explains itself`);
      assert.strictEqual(f.values.length, input.length, `${key}: frame size stays constant`);
      // In-place sorts keep the same values in every frame. Merge Sort writes
      // merged values back over the array, so mid-merge frames can repeat a
      // value briefly — that is exactly how the real algorithm behaves.
      if (key !== "merge") {
        assert.deepStrictEqual(
          f.values.slice().sort((x, y) => x - y),
          input.slice().sort((x, y) => x - y),
          `${key}: every frame must keep the same values`
        );
      }
    }
  }
  console.log(`ok - ${algo.name}`);
}

console.log("All tests passed.");

/* ---- Searching: Linear & Binary ---- */
const { SEARCH_ALGORITHMS } = require("./algorithms.js");
const searchCases = [
  { input: [], target: 5 },
  { input: [42], target: 42 },
  { input: [42], target: 7 },
  { input: [5, 4, 3, 2, 1], target: 1 },
  { input: [5, 4, 3, 2, 1], target: 99 },
  { input: [7, 3, 7, 1, 9, 3, 5], target: 7 },
  { input: [88, 12, 45, 3, 67, 29, 91, 54, 20, 73], target: 29 },
  { input: [88, 12, 45, 3, 67, 29, 91, 54, 20, 73], target: 100 },
];
for (const [key, algo] of Object.entries(SEARCH_ALGORITHMS)) {
  for (const { input, target } of searchCases) {
    const frames = algo.run(input, target);
    assert.ok(frames.length >= 1, `${key}: should produce frames`);
    const last = frames[frames.length - 1];
    if (input.includes(target)) {
      assert.ok(last.found >= 0, `${key}: must find ${target} in [${input}]`);
      assert.strictEqual(last.values[last.found], target, `${key}: found bar must equal target`);
    } else {
      assert.strictEqual(last.found, -1, `${key}: must report ${target} missing from [${input}]`);
    }
    if (key === "binary") {
      assert.ok(isSorted(last.values), "binary: bars must be sorted first");
      const checks = frames.filter((f) => f.compare.length === 1).length;
      const limit = input.length ? Math.floor(Math.log2(input.length)) + 1 : 0;
      assert.ok(checks <= limit, `binary: ${checks} checks must be <= ${limit} for n=${input.length}`);
    }
    for (const f of frames) assert.strictEqual(typeof f.note, "string", `${key}: every frame explains itself`);
  }
  console.log(`ok - ${algo.name}`);
}
console.log("All searching tests passed.");
