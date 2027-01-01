# DSA Sorting Visualiser — Web Edition

**Live demo: https://dsa-concept-simulator.vercel.app**

Watch five classic sorting algorithms think, step by step, right in your browser.
This is the web companion to the [DSA Concept Simulator](../README.md) Java desktop app —
no install and no sign-up needed.

## What it does

- **Five algorithms:** Bubble, Selection, Insertion, Merge and Quick Sort
- **Play, pause, step, shuffle and reset**, with adjustable bar count and speed
- **Plain-language narration** for every comparison and swap, so you always know *why* a bar moved
- **Live counters** for steps, comparisons and swaps/moves
- **Complexity cards** (time, extra memory, best use) that change with the algorithm
- **Colour legend:** amber = comparing, red = swapping, green = in final place
- Works on phones and desktops; keyboard-focus styles and screen-reader announcements included

## Who it is for

CS students revising Data Structures & Algorithms, teachers demonstrating sorting in class,
and anyone who understands algorithms better by watching them than by reading pseudocode.

## Tech stack

Plain HTML, CSS and JavaScript — no frameworks, no build step, no tracking.
The sorting logic is pure functions that return animation "frames", which keeps it
easy to read and easy to test.

## How to run it

```bash
# Option 1: just open the live demo above.

# Option 2: run it locally
git clone https://github.com/CEOPROFILEOFFICIAL/DSA_CONCEPT_SIMULATOR.git
cd DSA_CONCEPT_SIMULATOR/web-visualizer
# open index.html in your browser, or serve the folder:
npx serve .
```

## Tests

```bash
node test.js
```

The tests run every algorithm on empty, single-item, sorted, reverse-sorted and
duplicate-containing inputs, and check the final result is correctly sorted.

## Project structure

```text
web-visualizer/
├── index.html      # Page structure
├── styles.css      # Styling (responsive, mobile-friendly)
├── algorithms.js   # Pure sorting-step generators (the brain)
├── app.js          # UI wiring: play/pause/step/shuffle
├── test.js         # Node tests for the algorithms
└── README.md       # This file
```

## How it works

Each algorithm in `algorithms.js` takes an array of numbers and returns a list of
frames. A frame holds the current values, which bars are being compared or swapped,
which bars are already in their final place, and a one-line explanation.
`app.js` simply plays those frames back — so the algorithms stay clean and testable,
and the animation can never drift out of sync with the logic.

---

Built by [Chaudhary Muhammad Ahmad](https://cmaworld.vercel.app) ·
[GitHub](https://github.com/CEOPROFILEOFFICIAL)
