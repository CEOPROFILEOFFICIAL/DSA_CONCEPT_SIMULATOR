/*
 * DSA Concept Simulator — Web Visualiser
 * Pure sorting-step generators. Each function takes an array of numbers and
 * returns a list of "frames" the UI can play back:
 *   { values, compare: [i, j], swap: [i, j] | null, sorted: [indexes], note }
 * Keeping this logic free of DOM code means it can be unit-tested in Node
 * (see test.js) and reused anywhere.
 */
(function (global) {
  "use strict";

  function frame(values, compare, swap, sorted, note) {
    return {
      values: values.slice(),
      compare: compare || [],
      swap: swap || null,
      sorted: (sorted || []).slice(),
      note: note || "",
    };
  }

  function bubbleSort(input) {
    const a = input.slice();
    const frames = [frame(a, [], null, [], "Bubble Sort: compare neighbours and swap them if they are in the wrong order.")];
    const done = [];
    for (let end = a.length - 1; end > 0; end--) {
      let swapped = false;
      for (let i = 0; i < end; i++) {
        frames.push(frame(a, [i, i + 1], null, done, `Compare ${a[i]} and ${a[i + 1]}.`));
        if (a[i] > a[i + 1]) {
          [a[i], a[i + 1]] = [a[i + 1], a[i]];
          swapped = true;
          frames.push(frame(a, [], [i, i + 1], done, `${a[i + 1]} was bigger, so swap them.`));
        }
      }
      done.push(end);
      frames.push(frame(a, [], null, done, `${a[end]} has bubbled into its final place.`));
      if (!swapped) break;
    }
    frames.push(frame(a, [], null, a.map((_, i) => i), "Sorted. Bubble Sort is simple, but slow on big lists: O(n²)."));
    return frames;
  }

  function selectionSort(input) {
    const a = input.slice();
    const frames = [frame(a, [], null, [], "Selection Sort: find the smallest remaining value and put it first.")];
    const done = [];
    for (let start = 0; start < a.length - 1; start++) {
      let min = start;
      for (let i = start + 1; i < a.length; i++) {
        frames.push(frame(a, [min, i], null, done, `Is ${a[i]} smaller than the current minimum ${a[min]}?`));
        if (a[i] < a[min]) min = i;
      }
      if (min !== start) {
        [a[start], a[min]] = [a[min], a[start]];
        frames.push(frame(a, [], [start, min], done, `Swap the minimum ${a[start]} into position ${start + 1}.`));
      }
      done.push(start);
      frames.push(frame(a, [], null, done, `Position ${start + 1} is final.`));
    }
    frames.push(frame(a, [], null, a.map((_, i) => i), "Sorted. Selection Sort makes few swaps, but still checks everything: O(n²)."));
    return frames;
  }

  function insertionSort(input) {
    const a = input.slice();
    const frames = [frame(a, [], null, [0], "Insertion Sort: take one value at a time and slide it into the sorted part, like sorting cards in your hand.")];
    for (let i = 1; i < a.length; i++) {
      const key = a[i];
      let j = i - 1;
      frames.push(frame(a, [i], null, range(i), `Take ${key} and find where it belongs.`));
      while (j >= 0 && a[j] > key) {
        frames.push(frame(a, [j, j + 1], null, range(i), `${a[j]} is bigger than ${key}, so shift it right.`));
        [a[j], a[j + 1]] = [a[j + 1], a[j]];
        frames.push(frame(a, [], [j, j + 1], range(i), `${key} moves one step left.`));
        j--;
      }
      frames.push(frame(a, [j + 1], null, range(i + 1), `${key} slots in. The first ${i + 1} values are now sorted.`));
    }
    frames.push(frame(a, [], null, a.map((_, i) => i), "Sorted. Insertion Sort is fast on nearly-sorted data: O(n²) worst case, O(n) best case."));
    return frames;
  }

  function range(n) {
    return Array.from({ length: n }, (_, i) => i);
  }

  function mergeSort(input) {
    const a = input.slice();
    const frames = [frame(a, [], null, [], "Merge Sort: split the list in half again and again, sort each half, then merge them back together.")];

    function merge(lo, mid, hi) {
      const left = a.slice(lo, mid + 1);
      const right = a.slice(mid + 1, hi + 1);
      let i = 0, j = 0, k = lo;
      while (i < left.length && j < right.length) {
        frames.push(frame(a, [lo + i, mid + 1 + j], null, [], `Merge: compare ${left[i]} (left half) with ${right[j]} (right half).`));
        if (left[i] <= right[j]) a[k++] = left[i++];
        else a[k++] = right[j++];
        frames.push(frame(a, [k - 1], null, [], `Place ${a[k - 1]} next in the merged order.`));
      }
      while (i < left.length) { a[k++] = left[i++]; frames.push(frame(a, [k - 1], null, [], `Copy the rest of the left half: ${a[k - 1]}.`)); }
      while (j < right.length) { a[k++] = right[j++]; frames.push(frame(a, [k - 1], null, [], `Copy the rest of the right half: ${a[k - 1]}.`)); }
    }

    (function sort(lo, hi) {
      if (lo >= hi) return;
      const mid = Math.floor((lo + hi) / 2);
      frames.push(frame(a, range(hi - lo + 1).map((x) => x + lo), null, [], `Split positions ${lo + 1}–${hi + 1} into two halves.`));
      sort(lo, mid);
      sort(mid + 1, hi);
      merge(lo, mid, hi);
    })(0, a.length - 1);

    frames.push(frame(a, [], null, a.map((_, i) => i), "Sorted. Merge Sort is reliably fast: O(n log n), but it needs extra memory."));
    return frames;
  }

  function quickSort(input) {
    const a = input.slice();
    const frames = [frame(a, [], null, [], "Quick Sort: pick a pivot, move smaller values left of it and bigger values right, then repeat on each side.")];
    const done = [];

    (function sort(lo, hi) {
      if (lo > hi) return;
      if (lo === hi) { done.push(lo); return; }
      const pivot = a[hi];
      frames.push(frame(a, [hi], null, done, `Pivot is ${pivot} (last value). Everything smaller goes left of it.`));
      let i = lo;
      for (let j = lo; j < hi; j++) {
        frames.push(frame(a, [j, hi], null, done, `Is ${a[j]} smaller than the pivot ${pivot}?`));
        if (a[j] < pivot) {
          if (i !== j) {
            [a[i], a[j]] = [a[j], a[i]];
            frames.push(frame(a, [], [i, j], done, `Yes — move ${a[i]} to the left side.`));
          }
          i++;
        }
      }
      [a[i], a[hi]] = [a[hi], a[i]];
      done.push(i);
      frames.push(frame(a, [i], null, done, `Pivot ${pivot} is now in its final place. Repeat on each side.`));
      sort(lo, i - 1);
      sort(i + 1, hi);
    })(0, a.length - 1);

    frames.push(frame(a, [], null, a.map((_, i) => i), "Sorted. Quick Sort averages O(n log n) and is usually the fastest in practice."));
    return frames;
  }

  const ALGORITHMS = {
    bubble: { name: "Bubble Sort", time: "O(n²)", space: "O(1)", bestFor: "Learning the idea of swapping neighbours", run: bubbleSort },
    selection: { name: "Selection Sort", time: "O(n²)", space: "O(1)", bestFor: "When swaps are expensive and the list is small", run: selectionSort },
    insertion: { name: "Insertion Sort", time: "O(n²) worst · O(n) best", space: "O(1)", bestFor: "Small or nearly-sorted lists", run: insertionSort },
    merge: { name: "Merge Sort", time: "O(n log n)", space: "O(n)", bestFor: "Large lists where steady speed matters", run: mergeSort },
    quick: { name: "Quick Sort", time: "O(n log n) average", space: "O(log n)", bestFor: "General-purpose fast sorting", run: quickSort },
  };

  function isSorted(values) {
    return values.every((v, i) => i === 0 || values[i - 1] <= v);
  }

  const api = { ALGORITHMS, bubbleSort, selectionSort, insertionSort, mergeSort, quickSort, isSorted };
  if (typeof module !== "undefined" && module.exports) module.exports = api;
  global.DsaAlgorithms = api;
})(typeof window !== "undefined" ? window : globalThis);
