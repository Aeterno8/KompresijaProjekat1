package org.kompresija.models;

public class Node {
    int value;
    int counts;
    Node left, right;

    public Node(final int value, final int counts) {
        this.value = value;
        this.counts = counts;
    }

    public Node(final Node left, final Node right) {
        this.left = left;
        this.right = right;
        this.counts = left.counts + right.counts;
        this.value = -1;
    }

    public boolean isLeaf() {
        return left == null && right == null;
    }

    public Node getLeft() {
        return left;
    }
    public Node getRight() {
        return right;
    }

    public int getCounts() {
        return counts;
    }

    public int getValue() {
        return value;
    }
}
