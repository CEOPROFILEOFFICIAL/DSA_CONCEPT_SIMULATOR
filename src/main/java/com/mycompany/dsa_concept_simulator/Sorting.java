/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.dsa_concept_simulator;

/**
 *
 * @author Harram Khan
 */
import java.util.Arrays;
class Sorting {
    private final Main ui;

    private long comparisons;
    private long movements;
    private long startTime;

    Sorting(Main ui) {
        this.ui = ui;
    }

    void bubbleSort(int[] values) {
        bubbleSort(values, true);
    }

    void bubbleSort(int[] values, boolean ascending) {
        begin();

        for (int pass = 0; pass < values.length - 1; pass++) {
            boolean changed = false;

            for (int j = 0; j < values.length - 1 - pass; j++) {
                comparisons++;
                boolean outOfOrder = isOutOfOrder(
                    values[j], values[j + 1], ascending
                );

                ui.bars(
                    "Bubble Sort, pass " + (pass + 1) + ": compare "
                        + values[j] + " and " + values[j + 1] + ".\n"
                        + (outOfOrder
                            ? "They are out of order, so swap them."
                            : "They are in order, so leave them.")
                        + "\nComparisons: " + comparisons
                        + "  Movements: " + movements,
                    values, j, j + 1, values.length - pass, values.length
                );

                if (outOfOrder) {
                    swap(values, j, j + 1);
                    movements += 3;
                    changed = true;
                    ui.bars(
                        "Swapped the pair.\nComparisons: " + comparisons
                            + "  Movements: " + movements,
                        values, j, j + 1, values.length - pass, values.length
                    );
                }
            }

            if (!changed) {
                break;
            }
        }

        finish("Bubble Sort", values, ascending);
    }

    void selectionSort(int[] values) {
        selectionSort(values, true);
    }

    void selectionSort(int[] values, boolean ascending) {
        begin();

        for (int i = 0; i < values.length - 1; i++) {
            int selected = i;

            for (int j = i + 1; j < values.length; j++) {
                comparisons++;

                ui.bars(
                    "Selection Sort: compare " + values[j]
                        + " with the current selected value "
                        + values[selected] + ".",
                    values, j, selected, 0, i
                );

                if (isBefore(values[j], values[selected], ascending)) {
                    selected = j;
                }
            }

            if (selected != i) {
                swap(values, i, selected);
                movements += 3;
            }

            ui.bars(
                "Place the next selected value at index " + i + ".\n"
                    + "Comparisons: " + comparisons
                    + "  Movements: " + movements,
                values, i, -1, 0, i + 1
            );
        }

        finish("Selection Sort", values, ascending);
    }

    void insertionSort(int[] values) {
        insertionSort(values, true);
    }

    void insertionSort(int[] values, boolean ascending) {
        begin();

        for (int i = 1; i < values.length; i++) {
            int current = values[i];
            int j = i - 1;

            ui.bars(
                "Pick up " + current + " and insert it into the sorted "
                    + "section to its left.",
                values, i, -1, 0, i
            );

            while (j >= 0) {
                comparisons++;

                if (!isBefore(current, values[j], ascending)) {
                    break;
                }

                values[j + 1] = values[j];
                movements++;
                ui.bars(
                    "Move " + values[j] + " one position right "
                        + "to make room for " + current + ".\n"
                        + "Comparisons: " + comparisons
                        + "  Movements: " + movements,
                    values, j, j + 1, 0, i + 1
                );
                j--;
            }

            values[j + 1] = current;
            movements++;

            ui.bars(
                "Insert " + current + " at index " + (j + 1) + ".",
                values, j + 1, -1, 0, i + 1
            );
        }

        finish("Insertion Sort", values, ascending);
    }

    void mergeSort(int[] values) {
        mergeSort(values, true);
    }

    void mergeSort(int[] values, boolean ascending) {
        begin();
        mergeSort(values, 0, values.length, ascending);
        finish("Merge Sort", values, ascending);
    }

    private void mergeSort(
            int[] values, int low, int high, boolean ascending) {

        if (high - low < 2) {
            return;
        }

        int middle = low + (high - low) / 2;

        ui.bars(
            "Divide indexes " + low + " through " + (high - 1)
                + " into two smaller sections.",
            values, -1, -1, low, high
        );

        mergeSort(values, low, middle, ascending);
        mergeSort(values, middle, high, ascending);

        int[] left = Arrays.copyOfRange(values, low, middle);
        int[] right = Arrays.copyOfRange(values, middle, high);
        int i = 0;
        int j = 0;

        for (int k = low; k < high; k++) {
            if (i < left.length && j < right.length) {
                comparisons++;
            }

            if (j >= right.length
                    || (i < left.length
                    && isBeforeOrEqual(left[i], right[j], ascending))) {
                values[k] = left[i++];
            } else {
                values[k] = right[j++];
            }

            movements++;

            ui.bars(
                "Merge the two sorted sections by writing "
                    + values[k] + " at index " + k + ".\n"
                    + "Comparisons: " + comparisons
                    + "  Movements: " + movements,
                values, k, -1, low, k + 1
            );
        }
    }

    void quickSort(int[] values) {
        quickSort(values, true);
    }

    void quickSort(int[] values, boolean ascending) {
        begin();
        quickSort(values, 0, values.length - 1, ascending);
        finish("Quick Sort", values, ascending);
    }

    private void quickSort(
            int[] values, int low, int high, boolean ascending) {

        if (low >= high) {
            return;
        }

        int pivot = values[high];
        int boundary = low;

        ui.bars(
            "Choose " + pivot + " as the pivot. Partition this range "
                + "so values in the requested order go before it.",
            values, high, -1, low, high + 1
        );

        for (int current = low; current < high; current++) {
            comparisons++;

            ui.bars(
                "Compare " + values[current] + " with pivot " + pivot + ".",
                values, current, high, low, boundary
            );

            if (isBefore(values[current], pivot, ascending)) {
                if (boundary != current) {
                    swap(values, boundary, current);
                    movements += 3;
                }
                boundary++;
            }
        }

        if (boundary != high) {
            swap(values, boundary, high);
            movements += 3;
        }

        ui.bars(
            "Place pivot " + pivot + " at its final index " + boundary + ".",
            values, boundary, -1, -1, -1
        );

        quickSort(values, low, boundary - 1, ascending);
        quickSort(values, boundary + 1, high, ascending);
    }

    /** General entry point for module controls and comparison mode. */
    void sort(String algorithm, int[] values, boolean ascending) {
        switch (algorithm) {
            case "Bubble Sort" -> bubbleSort(values, ascending);
            case "Selection Sort" -> selectionSort(values, ascending);
            case "Insertion Sort" -> insertionSort(values, ascending);
            case "Merge Sort" -> mergeSort(values, ascending);
            case "Quick Sort" -> quickSort(values, ascending);
            default -> throw new IllegalArgumentException(
                "Unknown sorting algorithm: " + algorithm
            );
        }
    }

    private void begin() {
        comparisons = 0;
        movements = 0;
        startTime = System.nanoTime();
    }

    private void finish(String algorithm, int[] values, boolean ascending) {
        long elapsedNanos = System.nanoTime() - startTime;
        double elapsedMillis = elapsedNanos / 1_000_000.0;
        String direction = ascending ? "ascending" : "descending";

        ui.bars(
            algorithm + " finished in " + direction + " order.\n"
                + "Comparisons: " + comparisons
                + "  Movements: " + movements
                + "  Time: " + String.format("%.3f ms", elapsedMillis)
                + "\nResult: " + Arrays.toString(values),
            values, -1, -1, 0, values.length
        );
    }

    private static boolean isOutOfOrder(
            int left, int right, boolean ascending) {
        return ascending ? left > right : left < right;
    }

    private static boolean isBefore(
            int left, int right, boolean ascending) {
        return ascending ? left < right : left > right;
    }

    private static boolean isBeforeOrEqual(
            int left, int right, boolean ascending) {
        return ascending ? left <= right : left >= right;
    }

    static void swap(int[] values, int a, int b) {
        int temp = values[a];
        values[a] = values[b];
        values[b] = temp;
    }
}