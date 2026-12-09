package com.epam.jmp.task5.tree;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class BinaryTreeTest {
    @Test
    void traversesTreeInPreOrderInOrderAndPostOrder() {
        BinaryTree.Node<Integer> root = new BinaryTree.Node<>(
                1,
                new BinaryTree.Node<>(2,
                        new BinaryTree.Node<>(4, null, null),
                        new BinaryTree.Node<>(5, null, null)),
                new BinaryTree.Node<>(3, null, null));
        BinaryTree<Integer> tree = new BinaryTree<>(root);

        assertEquals(List.of(1, 2, 4, 5, 3), tree.traverse(BinaryTree.TraversalOrder.PRE_ORDER));
        assertEquals(List.of(4, 2, 5, 1, 3), tree.traverse(BinaryTree.TraversalOrder.IN_ORDER));
        assertEquals(List.of(4, 5, 2, 3, 1), tree.traverse(BinaryTree.TraversalOrder.POST_ORDER));
    }

    @Test
    void traversesEmptyTree() {
        assertEquals(List.of(), new BinaryTree<>(null).traverse(BinaryTree.TraversalOrder.IN_ORDER));
    }
}
