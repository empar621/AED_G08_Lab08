package actividades;


public class BSTree<E extends Comparable<E>> {

    protected class Node {
        protected E data;
        protected Node left;
        protected Node right;

        public Node(E data) {
            this.data = data;
            this.left = null;
            this.right = null;
        }

        @Override
        public String toString() {
            return this.data.toString();
        }
    }

    protected Node root;

    public BSTree() {
        this.root = null;
    }

    public boolean isEmpty() {
        return this.root == null;
    }

    public boolean search(E x) {
        return search(x, this.root);
    }

    protected boolean search(E x, Node node) {
        if (node == null) {
            return false;
        }
        int resC = node.data.compareTo(x);
        if (resC == 0) {
            return true;
        }
        return resC < 0 ? search(x, node.right) : search(x, node.left);
    }

    public void insert(E x) throws Exception {
        this.root = insert(x, this.root);
    }

    protected Node insert(E x, Node node) throws Exception {
        if (node == null) {
            return new Node(x);
        }
        int resC = node.data.compareTo(x);
        if (resC == 0) {
            throw new Exception("Elemento duplicado.");
        }
        if (resC < 0) {
            node.right = insert(x, node.right);
        } else {
            node.left = insert(x, node.left);
        }
        return node;
    }

    public void remove(E x) {
        this.root = remove(x, this.root);
    }

    protected Node remove(E x, Node node) {
        if (node == null) return null;

        int resC = node.data.compareTo(x);
        if (resC < 0) {
            node.right = remove(x, node.right);
        } else if (resC > 0) {
            node.left = remove(x, node.left);
        } else {
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;

            Node successor = getMin(node.right);
            node.data = successor.data;
            node.right = remove(successor.data, node.right);
        }
        return node;
    }

    protected Node getMin(Node node) {
        Node current = node;
        while (current.left != null) {
            current = current.left;
        }
        return current;
    }

    public void inOrder() {
        inOrder(this.root);
        System.out.println();
    }

    protected void inOrder(Node node) {
        if (node != null) {
            inOrder(node.left);
            System.out.print(node.data + " ");
            inOrder(node.right);
        }
    }
}