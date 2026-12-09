package com.epam.jmp.task5.tree;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class BinaryTree<T> {
    private final Node<T> root;

    public BinaryTree(Node<T> root) {
        this.root = root;
    }

    public List<T> traverse(TraversalOrder order) {
        Objects.requireNonNull(order, "order");
        List<T> values = new ArrayList<>();
        traverse(root, order, values);
        return List.copyOf(values);
    }

    private void traverse(Node<T> node, TraversalOrder order, List<T> values) {
        if (node == null) {
            return;
        }
        if (order == TraversalOrder.PRE_ORDER) {
            values.add(node.value);
        }
        traverse(node.left, order, values);
        if (order == TraversalOrder.IN_ORDER) {
            values.add(node.value);
        }
        traverse(node.right, order, values);
        if (order == TraversalOrder.POST_ORDER) {
            values.add(node.value);
        }
    }

    public enum TraversalOrder {
        PRE_ORDER,
        IN_ORDER,
        POST_ORDER
    }

    public static final class Node<T> {
        private final T value;
        private final Node<T> left;
        private final Node<T> right;

        public Node(T value, Node<T> left, Node<T> right) {
            this.value = Objects.requireNonNull(value, "value");
            this.left = left;
            this.right = right;
        }

        public T value() {
            return value;
        }

        public Node<T> left() {
            return left;
        }

        public Node<T> right() {
            return right;
        }
    }
}
