/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.dsa_concept_simulator;

/**
 *
 * @author Harram Khan
 */
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

final class QuestionSeed {

    private QuestionSeed() {
    }

    /** topic, prompt, four options, index of the correct option, explanation. */
    private static String[] q(
            String topic, String prompt,
            String a, String b, String c, String d,
            int correct, String explanation) {
        return new String[] {
            topic, prompt, a, b, c, d, String.valueOf(correct), explanation
        };
    }

    private static final String[][] QUESTIONS = {
        // ---------------------------------------------------------- Stack
        q("Stack",
            "A stack contains bottom-to-top: 4, 7, 9. What does Pop return?",
            "4", "7", "9", "The stack becomes empty", 2,
            "A stack is LIFO, so Pop removes the top item, which is 9."),
        q("Stack",
            "Which principle does a stack follow?",
            "FIFO", "LIFO", "Random access", "Sorted order", 1,
            "Last In, First Out: the most recently pushed item leaves first."),
        q("Stack",
            "What is it called when you Pop from an empty stack?",
            "Underflow", "Overflow", "Rotation", "Collision", 0,
            "Removing from an empty stack is called underflow."),

        // ---------------------------------------------------------- Queue
        q("Queue",
            "Which principle does a queue follow?",
            "LIFO", "FIFO", "Binary order", "Priority order", 1,
            "First In, First Out: the item that arrived first leaves first."),
        q("Queue",
            "Items 5, 8, 2 are enqueued in this order. Which item does "
                + "Dequeue remove first?",
            "2", "8", "5", "All of them", 2,
            "A queue is FIFO, so 5, which entered first, leaves first."),
        q("Queue",
            "A queue holds 3, 6, 9 (front to rear). After one Dequeue and "
                + "Enqueue(4), which item is at the front?",
            "3", "6", "9", "4", 1,
            "Dequeue removes 3, leaving 6, 9. Enqueue(4) adds 4 at the "
                + "rear, so 6 is now at the front."),

        // ---------------------------------------------------- Linked List
        q("Linked List",
            "What is the time complexity of inserting a node at the head "
                + "of a linked list?",
            "O(1)", "O(n)", "O(log n)", "O(n^2)", 0,
            "Only the new node and the head pointer change, so it takes "
                + "constant time."),
        q("Linked List",
            "Why is searching a linked list O(n)?",
            "Nodes must be followed one by one from the head",
            "The nodes are always sorted",
            "It needs a hash table",
            "It must be sorted first", 0,
            "There is no direct access, so every node may have to be "
                + "visited in turn."),
        q("Linked List",
            "In a singly linked list, what does the last node's next "
                + "pointer hold?",
            "null", "The head node", "The previous node", "The value 0", 0,
            "The last node points to nothing, which is shown as null."),

        // ---------------------------------------- Binary Search Tree
        q("Binary Search Tree",
            "In a BST, where is a value smaller than the current node "
                + "inserted?",
            "In the left subtree", "In the right subtree",
            "At the root", "At the end of the tree", 0,
            "Smaller values go left and larger values go right."),
        q("Binary Search Tree",
            "Which traversal of a BST visits the values in ascending order?",
            "Inorder", "Preorder", "Postorder", "Level order", 0,
            "Inorder visits left, node, right, which gives sorted order "
                + "in a BST."),
        q("Binary Search Tree",
            "Values 50, 30, 70 are inserted into an empty BST in that "
                + "order. What is the root?",
            "50", "30", "70", "It depends on the height", 0,
            "The first value inserted becomes the root."),
        q("Binary Search Tree",
            "What is the worst-case search time in a BST that has become "
                + "a straight line?",
            "O(n)", "O(log n)", "O(1)", "O(n log n)", 0,
            "Inserting sorted values makes a chain, so a search may "
                + "visit every node."),

        // --------------------------------------------------------- Hashing
        q("Hashing",
            "With table size 7 and h(k) = k mod 7, which index does the "
                + "key 85 get?",
            "1", "2", "5", "0", 0,
            "85 = 12 x 7 + 1, so 85 mod 7 = 1."),
        q("Hashing",
            "Which collision technique keeps a linked list inside every "
                + "bucket?",
            "Separate chaining", "Linear probing", "Quadratic probing",
            "Double hashing", 0,
            "Separate chaining adds colliding keys to the list of the "
                + "bucket, so nothing has to move."),
        q("Hashing",
            "What does linear probing do when the slot a key hashes to "
                + "is already occupied?",
            "It checks the next slot, then the next, until one is empty",
            "It adds the key to a list in that slot",
            "It jumps by 1, 4, 9, 16 slots",
            "It overwrites the old key", 0,
            "Linear probing tries (h + 1) mod m, (h + 2) mod m and so on "
                + "until it finds an empty slot."),

        // --------------------------------------------------------- Sorting
        q("Sorting",
            "Bubble Sort compares 5 and 2 in the array [5, 2, 4]. What "
                + "does it do?",
            "Swaps 5 and 2", "Swaps 2 and 4", "Swaps 5 and 4",
            "Leaves them unchanged", 0,
            "5 is larger than 2 and comes first, so they are swapped."),
        q("Sorting",
            "After the first full pass of Bubble Sort on [4, 3, 2, 1], "
                + "which value is in the last position?",
            "4", "1", "3", "2", 0,
            "Each pass pushes the largest value to the end: "
                + "[3, 2, 1, 4]."),
        q("Sorting",
            "Selection Sort is run on [29, 10, 14, 37, 13]. What is the "
                + "array after the first pass?",
            "[10, 29, 14, 37, 13]", "[29, 10, 14, 13, 37]",
            "[10, 14, 29, 13, 37]", "[13, 10, 14, 37, 29]", 0,
            "The smallest value, 10, is swapped into the first position."),
        q("Sorting",
            "Which sorting algorithm uses divide and conquer and always "
                + "runs in O(n log n)?",
            "Merge Sort", "Bubble Sort", "Insertion Sort",
            "Selection Sort", 0,
            "Merge Sort always splits in half and merges, so it is "
                + "O(n log n) in every case."),
        q("Sorting",
            "What is the worst-case time complexity of Quick Sort?",
            "O(n^2)", "O(n log n)", "O(n)", "O(log n)", 0,
            "With very unbalanced partitions, such as always picking the "
                + "smallest value as pivot, it degrades to O(n^2)."),
        q("Sorting",
            "Insertion Sort works best on which kind of input?",
            "A nearly sorted array", "A reverse-sorted array",
            "An array with no duplicates", "A very large random array", 0,
            "On sorted data each item needs almost no shifting, giving "
                + "close to O(n)."),

        // ------------------------------------------------------- Searching
        q("Searching",
            "Binary Search starts on [2, 5, 8, 12, 17, 21, 30]. Which "
                + "value is checked first?",
            "8", "12", "17", "21", 1,
            "The middle position holds 12."),
        q("Searching",
            "What must be true before Binary Search can be used?",
            "The array is sorted", "The array has no duplicates",
            "The array has an even size",
            "The array holds only positive numbers", 0,
            "Binary Search discards half of the array each step, which "
                + "only works if the values are in order."),
        q("Searching",
            "Linear Search looks for 43 in [38, 27, 43, 3, 9]. How many "
                + "comparisons are made?",
            "3", "1", "5", "2", 0,
            "It checks 38, 27 and then 43, so 3 comparisons."),

        // -------------------------------------------------------- Dijkstra
        q("Dijkstra",
            "What does Dijkstra's algorithm find?",
            "Shortest paths from a source vertex",
            "A minimum spanning tree", "The longest path",
            "A topological order", 0,
            "It finds the shortest distance from one source to the "
                + "other vertices."),
        q("Dijkstra",
            "Dijkstra's algorithm can give wrong answers when the graph "
                + "has:",
            "Negative edge weights", "Weighted edges",
            "More than five vertices", "Undirected edges", 0,
            "It assumes that adding an edge never makes a path shorter, "
                + "which negative weights break."),

        // ------------------------------------- Minimum Spanning Tree
        q("Minimum Spanning Tree",
            "Kruskal's algorithm has accepted A-B (1) and B-C (2). What "
                + "happens when it considers A-C (3)?",
            "It is accepted", "It is rejected because it makes a cycle",
            "It replaces A-B", "It is ignored until the end", 1,
            "A, B and C are already connected, so adding A-C would "
                + "create a cycle."),
        q("Minimum Spanning Tree",
            "How does Prim's algorithm grow the spanning tree?",
            "It adds the cheapest edge that reaches a new vertex",
            "It sorts all edges and skips ones that make cycles",
            "It always starts with the heaviest edge",
            "It removes the heaviest edge from each cycle", 0,
            "Prim starts from one vertex and keeps adding the cheapest "
                + "edge leading to a vertex not yet in the tree."),
        q("Minimum Spanning Tree",
            "A connected graph has 8 vertices. How many edges does its "
                + "minimum spanning tree have?",
            "7", "8", "9", "6", 0,
            "A spanning tree over V vertices always has V - 1 edges.")
    };

    /** Adds any question that is not in the database yet. */
    static void insertMissing(Connection connection) throws SQLException {
        String sql = """
            INSERT OR IGNORE INTO Questions
                (topic, prompt, option_a, option_b, option_c, option_d,
                 correct_option, explanation)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

        boolean autoCommit = connection.getAutoCommit();
        connection.setAutoCommit(false);

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (String[] question : QUESTIONS) {
                for (int i = 0; i < 6; i++) {
                    statement.setString(i + 1, question[i]);
                }
                statement.setInt(7, Integer.parseInt(question[6]));
                statement.setString(8, question[7]);
                statement.addBatch();
            }
            statement.executeBatch();
            connection.commit();
        } catch (SQLException ex) {
            connection.rollback();
            throw ex;
        } finally {
            connection.setAutoCommit(autoCommit);
        }
    }
}