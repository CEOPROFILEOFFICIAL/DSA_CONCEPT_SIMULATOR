/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.dsa_concept_simulator;

/**
 *
 * @author Harram Khan
 */
class Searching {
    private final Main ui;

    Searching(Main ui) {
        this.ui = ui;
    }

    void linearSearch(int[] values, int key) {
        int comparisons = 0;

        for (int i = 0; i < values.length; i++) {
            comparisons++;

            ui.bars(
                "Compare target " + key + " with index " + i
                    + ", which contains " + values[i] + ".\n"
                    + (values[i] == key
                        ? "They match."
                        : "They do not match. Continue to the next item.")
                    + "\nComparisons so far: " + comparisons,
                values,
                i,
                -1,
                -1,
                -1
            );

            if (values[i] == key) {
                ui.bars(
                    "Found " + key + " at index " + i
                        + ". Total comparisons: " + comparisons + ".",
                    values,
                    i,
                    -1,
                    i,
                    i + 1
                );
                return;
            }
        }

        ui.bars(
            key + " was not found. Total comparisons: " + comparisons + ".",
            values,
            -1,
            -1,
            -1,
            -1
        );
    }

    void binarySearch(int[] values, int key) {
        validateSorted(values);

        int low = 0;
        int high = values.length - 1;
        int comparisons = 0;

        ui.bars(
            "The input is sorted, so Binary Search can halve the search range.",
            values,
            -1,
            -1,
            0,
            values.length
        );

        while (low <= high) {
            int middle = low + (high - low) / 2;
            comparisons++;

            ui.bars(
                "Search indexes " + low + " through " + high + ". "
                    + "The middle index is " + middle
                    + ", containing " + values[middle] + ".\n"
                    + (values[middle] == key
                        ? "The middle value matches the target."
                        : values[middle] < key
                            ? "The middle value is smaller. Continue in the right half."
                            : "The middle value is larger. Continue in the left half.")
                    + "\nComparisons so far: " + comparisons,
                values,
                middle,
                -1,
                low,
                high + 1
            );

            if (values[middle] == key) {
                ui.bars(
                    "Found " + key + " at index " + middle
                        + ". Total comparisons: " + comparisons + ".",
                    values,
                    middle,
                    -1,
                    middle,
                    middle + 1
                );
                return;
            }

            if (values[middle] < key) {
                low = middle + 1;
            } else {
                high = middle - 1;
            }
        }

        ui.bars(
            key + " was not found. Total comparisons: " + comparisons + ".",
            values,
            -1,
            -1,
            -1,
            -1
        );
    }

    private void validateSorted(int[] values) {
        for (int i = 1; i < values.length; i++) {
            if (values[i] < values[i - 1]) {
                throw new IllegalArgumentException(
                    "Binary Search requires a sorted array. "
                        + "The values at indexes " + (i - 1)
                        + " and " + i + " are out of order."
                );
            }
        }
    }
}