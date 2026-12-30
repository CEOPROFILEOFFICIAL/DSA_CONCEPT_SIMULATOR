/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.dsa_concept_simulator;

/**
 *
 * @author Harram Khan
 */
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

class BST {

    private static class TreeNode {
        int value;
        TreeNode left, right;

        TreeNode(int value) {
            this.value = value;
        }
    }

    private TreeNode root;
    private final Main ui;
    private int highlighted = Integer.MIN_VALUE;

    BST(Main ui) {
        this.ui = ui;
    }

    private TreeNode copy(TreeNode node) {
        if (node == null) return null;

        TreeNode n = new TreeNode(node.value);
        n.left = copy(node.left);
        n.right = copy(node.right);
        return n;
    }

    private void drawTree(String message, int highlight) {
        TreeNode snapshot = copy(root);

        ui.step(message, g -> {
            g.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g.setColor(Main.INK);
            g.drawString("BINARY SEARCH TREE", 40, 30);

            if (snapshot == null) {
                g.drawString("Tree is empty", 430, 210);
                return;
            }

            List<Point> positions = new ArrayList<>();
            List<TreeNode> nodes = new ArrayList<>();
            int[] index = {0};

            assignPositions(snapshot, 0, index, positions, nodes);

            // Draw edges first
            for (int i = 0; i < nodes.size(); i++) {
                TreeNode n = nodes.get(i);
                Point p = positions.get(i);

                if (n.left != null) {
                    Point child = findPosition(n.left, nodes, positions);
                    if (child != null) {
                        g.setColor(Main.LINE);
                        g.setStroke(new BasicStroke(3));
                        g.drawLine(p.x, p.y, child.x, child.y);
                    }
                }

                if (n.right != null) {
                    Point child = findPosition(n.right, nodes, positions);
                    if (child != null) {
                        g.setColor(Main.LINE);
                        g.setStroke(new BasicStroke(3));
                        g.drawLine(p.x, p.y, child.x, child.y);
                    }
                }
            }

            // Draw nodes
            for (int i = 0; i < nodes.size(); i++) {
                TreeNode n = nodes.get(i);
                Point p = positions.get(i);

                Color color = n.value == highlight
                        ? Main.ACTIVE : Theme.PINE;

                g.setColor(color);
                g.fillOval(p.x - 25, p.y - 25, 50, 50);

                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(2));
                g.drawOval(p.x - 25, p.y - 25, 50, 50);

                String value = String.valueOf(n.value);
                g.drawString(value,
                        p.x - g.getFontMetrics().stringWidth(value) / 2,
                        p.y + 5);
            }
        });
    }

    private void assignPositions(
            TreeNode node,
            int depth,
            int[] index,
            List<Point> positions,
            List<TreeNode> nodes) {

        if (node == null) return;

        assignPositions(node.left, depth + 1, index, positions, nodes);

        int x = 80 + index[0] * 100;
        int y = 90 + depth * 90;

        positions.add(new Point(x, y));
        nodes.add(node);
        index[0]++;

        assignPositions(node.right, depth + 1, index, positions, nodes);
    }

    private Point findPosition(
            TreeNode target,
            List<TreeNode> nodes,
            List<Point> positions) {

        for (int i = 0; i < nodes.size(); i++) {
            if (nodes.get(i) == target) {
                return positions.get(i);
            }
        }

        return null;
    }

    private void refresh() {
        ui.move(0);
    }

    void insert(String input) {
        int value = Integer.parseInt(input.trim());

        TreeNode current = root;

        if (root == null) {
            root = new TreeNode(value);
            drawTree("Tree is empty. Insert " + value + " as the root node.", value);
            refresh();
            return;
        }

        while (current != null) {
            drawTree("Compare " + value + " with " + current.value + ".", current.value);

            if (value == current.value) {
                drawTree("Duplicate values are not allowed. " + value + " already exists.", value);
                refresh();
                return;
            }

            if (value < current.value) {
                if (current.left == null) {
                    current.left = new TreeNode(value);
                    drawTree(value + " is smaller than " + current.value
                            + ". Insert it on the left.", value);
                    refresh();
                    return;
                }
                current = current.left;
            } else {
                if (current.right == null) {
                    current.right = new TreeNode(value);
                    drawTree(value + " is greater than " + current.value
                            + ". Insert it on the right.", value);
                    refresh();
                    return;
                }
                current = current.right;
            }
        }
    }

    void search(String input) {
        int value = Integer.parseInt(input.trim());
        TreeNode current = root;

        while (current != null) {
            drawTree("Searching for " + value
                    + ". Compare with " + current.value + ".", current.value);

            if (value == current.value) {
                drawTree("Value " + value + " found in the tree.", value);
                refresh();
                return;
            }

            current = value < current.value
                    ? current.left : current.right;
        }

        drawTree(value + " was not found in the tree.", Integer.MIN_VALUE);
        refresh();
    }

    void delete(String input) {
        int value = Integer.parseInt(input.trim());

        if (!contains(value)) {
            drawTree(value + " does not exist. Nothing to delete.", Integer.MIN_VALUE);
            refresh();
            return;
        }

        root = deleteNode(root, value);
        drawTree("Deletion complete. The BST property is maintained.", Integer.MIN_VALUE);
        refresh();
    }

    private TreeNode deleteNode(TreeNode node, int value) {
        if (node == null) return null;

        if (value < node.value) {
            node.left = deleteNode(node.left, value);
        } else if (value > node.value) {
            node.right = deleteNode(node.right, value);
        } else {
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;

            TreeNode successor = minimum(node.right);
            node.value = successor.value;
            node.right = deleteNode(node.right, successor.value);
        }

        return node;
    }

    private boolean contains(int value) {
        TreeNode current = root;

        while (current != null) {
            if (current.value == value) return true;

            current = value < current.value
                    ? current.left : current.right;
        }

        return false;
    }

    private TreeNode minimum(TreeNode node) {
        while (node.left != null) node = node.left;
        return node;
    }

    private void inorder(TreeNode node, List<Integer> result) {
        if (node == null) return;

        inorder(node.left, result);
        result.add(node.value);
        inorder(node.right, result);
    }

    private void preorder(TreeNode node, List<Integer> result) {
        if (node == null) return;

        result.add(node.value);
        preorder(node.left, result);
        preorder(node.right, result);
    }

    private void postorder(TreeNode node, List<Integer> result) {
        if (node == null) return;

        postorder(node.left, result);
        postorder(node.right, result);
        result.add(node.value);
    }

    private void levelOrder(List<Integer> result) {
        if (root == null) return;

        java.util.Queue<TreeNode> queue = new java.util.LinkedList<>();
        queue.add(root);

        while (!queue.isEmpty()) {
            TreeNode current = queue.remove();
            result.add(current.value);

            if (current.left != null) queue.add(current.left);
            if (current.right != null) queue.add(current.right);
        }
    }

    void showTraversals() {
        if (root == null) {
            drawTree("The tree is empty. Insert nodes first.", Integer.MIN_VALUE);
            refresh();
            return;
        }

        List<Integer> in = new ArrayList<>();
        List<Integer> pre = new ArrayList<>();
        List<Integer> post = new ArrayList<>();
        List<Integer> level = new ArrayList<>();

        inorder(root, in);
        preorder(root, pre);
        postorder(root, post);
        levelOrder(level);

        drawTree(
            "INORDER: " + in
            + "\nPREORDER: " + pre
            + "\nPOSTORDER: " + post
            + "\nLEVEL ORDER: " + level,
            Integer.MIN_VALUE
        );

        refresh();
    }

    void showInformation() {
    if (root == null) {
        drawTree("Tree is empty.", Integer.MIN_VALUE);
        refresh();
        return;
    }

    int min = minimum(root).value;
    int max = maximum(root);
    int height = height(root);
    int count = count(root);
    int leaves = leaves(root);

    drawTree(
        "Minimum: " + min
        + "\nMaximum: " + max
        + "\nHeight (edges): " + height
        + "\nTotal nodes: " + count
        + "\nLeaf nodes: " + leaves,
        Integer.MIN_VALUE
    );

    refresh();
}

    private int maximum(TreeNode node) { 
        while (node.right != null) node = node.right;
        return node.value;
    }

    private int height(TreeNode node) {
        if (node == null) return -1;
        return 1 + Math.max(height(node.left), height(node.right));
    }

    private int count(TreeNode node) {
        if (node == null) return 0;
        return 1 + count(node.left) + count(node.right);
    }

    private int leaves(TreeNode node) {
        if (node == null) return 0;

        if (node.left == null && node.right == null) return 1;

        return leaves(node.left) + leaves(node.right);
    }

    void clear() {
        root = null;
        drawTree("Tree cleared. You can start inserting new values.", Integer.MIN_VALUE);
        refresh();
    }
}