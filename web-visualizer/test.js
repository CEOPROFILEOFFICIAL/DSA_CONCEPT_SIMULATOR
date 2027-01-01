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
