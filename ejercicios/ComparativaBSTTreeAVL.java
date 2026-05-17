package ejercicios;

public class ComparativaBSTTreeAVL {

    // 1. BST TRADICIONAL
    static class BSTNode {
        int data;
        BSTNode left, right;
        BSTNode(int data) { this.data = data; }
    }

    static class SimpleBST {
        BSTNode root;

        void insert(int data) { root = insert(root, data); }
        private BSTNode insert(BSTNode node, int data) {
            if (node == null) return new BSTNode(data);
            if (data < node.data) node.left = insert(node.left, data);
            else if (data > node.data) node.right = insert(node.right, data);
            return node;
        }

        int getHeight() { return getHeight(root); }
        private int getHeight(BSTNode node) {
            if (node == null) return 0;
            return 1 + Math.max(getHeight(node.left), getHeight(node.right));
        }

        void inOrder() { inOrder(root); System.out.println(); }
        private void inOrder(BSTNode node) {
            if (node != null) {
                inOrder(node.left);
                System.out.print(node.data + " ");
                inOrder(node.right);
            }
        }
    }

    // 2.  ARBOL AVL
    static class AVLNode {
        int data, height;
        AVLNode left, right;
        AVLNode(int data) { this.data = data; this.height = 1; }
    }

    static class SimpleAVL {
        AVLNode root;

        int height(AVLNode n) { return n == null ? 0 : n.height; }
        int getBalance(AVLNode n) { return n == null ? 0 : height(n.right) - height(n.left); }

        AVLNode rotateRight(AVLNode y) {
            AVLNode x = y.left;
            AVLNode T2 = x.right;
            x.right = y;
            y.left = T2;
            y.height = Math.max(height(y.left), height(y.right)) + 1;
            x.height = Math.max(height(x.left), height(x.right)) + 1;
            return x;
        }

        AVLNode rotateLeft(AVLNode x) {
            AVLNode y = x.right;
            AVLNode T2 = y.left;
            y.left = x;
            x.right = T2;
            x.height = Math.max(height(x.left), height(x.right)) + 1;
            y.height = Math.max(height(y.left), height(y.right)) + 1;
            return y;
        }

        void insert(int data) { root = insert(root, data); }
        private AVLNode insert(AVLNode node, int data) {
            if (node == null) return new AVLNode(data);
            if (data < node.data) node.left = insert(node.left, data);
            else if (data > node.data) node.right = insert(node.right, data);
            else return node;

            node.height = 1 + Math.max(height(node.left), height(node.right));
            int balance = getBalance(node);

            // caso izquierda-izquierda
            if (balance < -1 && data < node.left.data) return rotateRight(node);
            // caso derecha-derecha
            if (balance > 1 && data > node.right.data) return rotateLeft(node);
            // caso izquierda-derecha
            if (balance < -1 && data > node.left.data) {
                node.left = rotateLeft(node.left);
                return rotateRight(node);
            }
            // caso derecha-izquierda
            if (balance > 1 && data < node.right.data) {
                node.right = rotateRight(node.right);
                return rotateLeft(node);
            }
            return node;
        }

        int getHeight() { return height(root); }

        void inOrder() { inOrder(root); System.out.println(); }
        private void inOrder(AVLNode node) {
            if (node != null) {
                inOrder(node.left);
                System.out.print(node.data + " ");
                inOrder(node.right);
            }
        }
    }

    // 3. PRUEBA Y COMPARACION
    public static void main(String[] args) {
        SimpleBST bst = new SimpleBST();
        SimpleAVL avl = new SimpleAVL();

        // datos ordenados de forma ascendente
        int[] datos = {10, 20, 30, 40, 50, 60, 70};

        System.out.println("Insertando datos idénticos en ambos árboles: [10, 20, 30, 40, 50, 60, 70]\n");

        for (int x : datos) {
            bst.insert(x);
            avl.insert(x);
        }

        // 1. recorridos Inorden
        System.out.print("Recorrido Inorden BST: ");
        bst.inOrder();
        System.out.print("Recorrido Inorden AVL: ");
        avl.inOrder();
        System.out.println("--------------------------------------------------");

        // 2. comparacion alturas obtenidas
        System.out.println("Altura final del BST tradicional : " + bst.getHeight());
        System.out.println("Altura final del Árbol AVL       : " + avl.getHeight());
        System.out.println("--------------------------------------------------");

        // 3. analisis eficiencia conceptual
        System.out.println("ANÁLISIS DE RENDIMIENTO EN BÚSQUEDAS:");
        System.out.println(" -> En el BST (degradado a lista lineal):");
        System.out.println("    Para buscar el '70' se requieren realizar " + bst.getHeight() + " comparaciones. Costo: O(n).");
        System.out.println(" -> En el Árbol AVL (auto-balanceado):");
        System.out.println("    Para buscar el '70' se requieren realizar un máximo de " + avl.getHeight() + " comparaciones. Costo: O(log n).");
    }
}