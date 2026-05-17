package ejercicios;

import java.util.NoSuchElementException;

public class GestorTicketsAVL {

    static class Node {
        protected int data;
        protected int bf; 
        protected Node left;
        protected Node right;

        public Node(int data) {
            this.data = data;
            this.bf = 0;
            this.left = null;
            this.right = null;
        }

        @Override
        public String toString() {
            return data + " (bf=" + bf + ")";
        }
    }

    private Node root;
    private boolean heightChanged; // indicador cambio altura

    private Node rotateLeft(Node node) {
        Node newRoot = node.right;
        Node temp = newRoot.left;
        newRoot.left = node;
        node.right = temp;
        return newRoot;
    }

    private Node rotateRight(Node node) {
        Node newRoot = node.left;
        Node temp = newRoot.right;
        newRoot.right = node;
        node.left = temp;
        return newRoot;
    }

    private Node balanceToLeft(Node node) {
        Node hijo = node.right;
        if (hijo.bf >= 0) { 
            node.bf = 0;
            hijo.bf = 0;
            return rotateLeft(node);
        } else { 
            Node nieto = hijo.left;
            if (nieto.bf == 1) {
                node.bf = -1;
                hijo.bf = 0;
            } else if (nieto.bf == 0) {
                node.bf = 0;
                hijo.bf = 0;
            } else { // nieto.bf == -1
                node.bf = 0;
                hijo.bf = 1;
            }
            nieto.bf = 0;
            node.right = rotateRight(hijo);
            return rotateLeft(node);
        }
    }

    private Node balanceToRight(Node node) {
        Node hijo = node.left;
        if (hijo.bf <= 0) { 
            node.bf = 0;
            hijo.bf = 0;
            return rotateRight(node);
        } else { 
            Node nieto = hijo.right;
            if (nieto.bf == -1) {
                node.bf = 1;
                hijo.bf = 0;
            } else if (nieto.bf == 0) {
                node.bf = 0;
                hijo.bf = 0;
            } else { 
                node.bf = 0;
                hijo.bf = -1;
            }
            nieto.bf = 0;
            node.left = rotateLeft(hijo);
            return rotateRight(node);
        }
    }

    public void insert(int data) {
        this.heightChanged = false;
        this.root = insert(this.root, data);
    }

    private Node insert(Node node, int data) {
        if (node == null) {
            this.heightChanged = true;
            return new Node(data);
        }

        if (data < node.data) {
            node.left = insert(node.left, data);
            if (this.heightChanged) {
                switch (node.bf) {
                    case 1:  node.bf = 0;  this.heightChanged = false; break;
                    case 0:  node.bf = -1; this.heightChanged = true;  break;
                    case -1: node = balanceToRight(node); this.heightChanged = false; break;
                }
            }
        } else if (data > node.data) {
            node.right = insert(node.right, data);
            if (this.heightChanged) {
                switch (node.bf) {
                    case -1: node.bf = 0; this.heightChanged = false; break;
                    case 0:  node.bf = 1; this.heightChanged = true;  break;
                    case 1:  node = balanceToLeft(node);  this.heightChanged = false; break;
                }
            }
        }
        return node;
    }

    public boolean search(int data) {
        return search(this.root, data);
    }

    private boolean search(Node node, int data) {
        if (node == null) return false;
        if (data == node.data) return true;
        return data < node.data ? search(node.left, data) : search(node.right, data);
    }

    public void remove(int data) {
        this.heightChanged = false;
        this.root = remove(this.root, data);
    }

    private Node remove(Node node, int data) {
        if (node == null) return null;

        if (data < node.data) {
            node.left = remove(node.left, data);
            if (this.heightChanged) node = checkBalanceRemoveLeft(node);
        } else if (data > node.data) {
            node.right = remove(node.right, data);
            if (this.heightChanged) node = checkBalanceRemoveRight(node);
        } else { 
            if (node.left == null || node.right == null) { // Caso 1 o 2 (0 o 1 hijo)
                Node temp = (node.left != null) ? node.left : node.right;
                this.heightChanged = true;
                return temp;
            } else { // Caso 3 
                Node successor = getMin(node.right);
                node.data = successor.data;
                node.right = remove(node.right, successor.data);
                if (this.heightChanged) node = checkBalanceRemoveRight(node);
            }
        }
        return node;
    }

    private Node getMin(Node node) {
        while (node.left != null) node = node.left;
        return node;
    }

    private Node checkBalanceRemoveLeft(Node node) {
        switch (node.bf) {
            case -1: node.bf = 0; this.heightChanged = true; return node;
            case 0:  node.bf = 1; this.heightChanged = false; return node;
            case 1: 
                Node hijo = node.right;
                int anteriorBf = hijo.bf;
                Node nuevo = balanceToLeft(node);
                this.heightChanged = (anteriorBf != 0);
                return nuevo;
        }
        return node;
    }

    private Node checkBalanceRemoveRight(Node node) {
        switch (node.bf) {
            case 1:  node.bf = 0; this.heightChanged = true; return node;
            case 0:  node.bf = -1; this.heightChanged = false; return node;
            case -1:
                Node hijo = node.left;
                int anteriorBf = hijo.bf;
                Node nuevo = balanceToRight(node);
                this.heightChanged = (anteriorBf != 0);
                return nuevo;
        }
        return node;
    }

    public void inOrder() {
        inOrder(this.root);
        System.out.println();
    }

    private void inOrder(Node node) {
        if (node != null) {
            inOrder(node.left);
            System.out.print(node.data + " ");
            inOrder(node.right);
        }
    }

    public void printTree() {
        printTree(this.root, "", true);
    }

    private void printTree(Node node, String prefix, boolean isTail) {
        if (node != null) {
            System.out.println(prefix + (isTail ? "└── " : "├── ") + node);
            printTree(node.left, prefix + (isTail ? "    " : "│   "), false);
            printTree(node.right, prefix + (isTail ? "    " : "│   "), true);
        }
    }

    // --- MÉTODO PRINCIPAL DE PRUEBA (MAIN) ---
    public static void main(String[] args) {
        GestorTicketsAVL gestor = new GestorTicketsAVL();
        int[] ticketsAAgregar = {30, 10, 20, 40, 50, 25};

        System.out.println("=========================================");
        System.out.println("   FASE DE INSERCIÓN DE TICKETS URGENTES ");
        System.out.println("=========================================");
        for (int ticket : ticketsAAgregar) {
            System.out.println("\n>> Insertando ticket: " + ticket);
            gestor.insert(ticket);
            gestor.printTree();
        }

        System.out.println("\n=========================================");
        System.out.println("          RECORRIDO INORDEN ACTUAL       ");
        System.out.println("=========================================");
        System.out.print("Tickets ordenados: ");
        gestor.inOrder();

        System.out.println("\n=========================================");
        System.out.println("            FASE DE BÚSQUEDA             ");
        System.out.println("=========================================");
        int[] ticketsABuscar = {20, 60};
        for (int ticket : ticketsABuscar) {
            System.out.println("¿Existe el ticket " + ticket + "? -> " + (gestor.search(ticket) ? "SÍ" : "NO"));
        }

        System.out.println("\n=========================================");
        System.out.println("          FASE DE ELIMINACIÓN            ");
        System.out.println("=========================================");
        int[] ticketsAEliminar = {10, 40, 30};
        for (int ticket : ticketsAEliminar) {
            System.out.println("\n>> Eliminando ticket: " + ticket);
            gestor.remove(ticket);
            gestor.printTree();
        }
    }
}