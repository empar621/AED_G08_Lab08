package ejemplos;

public class GestionAlmacenAVL {

    static class ProductoNode {
        int codigo;
        int height;
        ProductoNode left, right;

        ProductoNode(int codigo) {
            this.codigo = codigo;
            this.height = 1;
        }
    }

    private ProductoNode root;

    private int height(ProductoNode n) { return n == null ? 0 : n.height; }
    private int getBalance(ProductoNode n) { return n == null ? 0 : height(n.right) - height(n.left); }

    private ProductoNode rotateRight(ProductoNode y) {
        ProductoNode x = y.left;
        ProductoNode T2 = x.right;
        x.right = y;
        y.left = T2;
        y.height = Math.max(height(y.left), height(y.right)) + 1;
        y.height = Math.max(height(y.left), height(y.right)) + 1;
        return x;
    }

    private ProductoNode rotateLeft(ProductoNode x) {
        ProductoNode y = x.right;
        ProductoNode T2 = y.left;
        y.left = x;
        x.right = T2;
        x.height = Math.max(height(x.left), height(x.right)) + 1;
        y.height = Math.max(height(y.left), height(y.right)) + 1;
        return y;
    }

    public void insertar(int codigo) { root = insertar(root, codigo); }
    private ProductoNode insertar(ProductoNode node, int codigo) {
        if (node == null) return new ProductoNode(codigo);

        if (codigo < node.codigo) node.left = insertar(node.left, codigo);
        else if (codigo > node.codigo) node.right = insertar(node.right, codigo);
        else return node; 

        node.height = 1 + Math.max(height(node.left), height(node.right));
        int balance = getBalance(node);

        // caso izquierda-izquierda
        if (balance < -1 && codigo < node.left.codigo) {
            System.out.println("-> [ROTACIÓN] Simple Derecha en producto " + node.codigo);
            return rotateRight(node);
        }
        // caso derecha-derecha
        if (balance > 1 && codigo > node.right.codigo) {
            System.out.println("-> [ROTACIÓN] Simple Izquierda en producto " + node.codigo);
            return rotateLeft(node);
        }
        // caso izquierda-derecha
        if (balance < -1 && codigo > node.left.codigo) {
            System.out.println("-> [ROTACIÓN] Doble Derecha (RDR) en producto " + node.codigo);
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        // caso derecha-izquierda
        if (balance > 1 && codigo < node.right.codigo) {
            System.out.println("-> [ROTACIÓN] Doble Izquierda (RDL) en producto " + node.codigo);
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }
        return node;
    }

    public boolean buscar(int codigo) { return buscar(root, codigo); }
    private boolean buscar(ProductoNode node, int codigo) {
        if (node == null) return false;
        if (codigo == node.codigo) return true;
        return codigo < node.codigo ? buscar(node.left, codigo) : buscar(node.right, codigo);
    }

    public void eliminar(int codigo) { root = eliminar(root, codigo); }
    private ProductoNode eliminar(ProductoNode node, int codigo) {
        if (node == null) return null;

        if (codigo < node.codigo) node.left = eliminar(node.left, codigo);
        else if (codigo > node.codigo) node.right = eliminar(node.right, codigo);
        else {
            // caso 1 y 2 hoja o un solo hijo
            if (node.left == null || node.right == null) {
                node = (node.left != null) ? node.left : node.right;
            } else {
                // caso 3 dos hijos sucesor Inorden
                ProductoNode temp = getMin(node.right);
                node.codigo = temp.codigo;
                node.right = eliminar(node.right, temp.codigo);
            }
        }

        if (node == null) return null;

        node.height = 1 + Math.max(height(node.left), height(node.right));
        int balance = getBalance(node);

        // rebalanceo post-eliminacion
        if (balance < -1 && getBalance(node.left) <= 0) return rotateRight(node);
        if (balance < -1 && getBalance(node.left) > 0) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        if (balance > 1 && getBalance(node.right) >= 0) return rotateLeft(node);
        if (balance > 1 && getBalance(node.right) < 0) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }
        return node;
    }

    private ProductoNode getMin(ProductoNode node) {
        while (node.left != null) node = node.left;
        return node;
    }

    // RECORRIDO INORDEN 
    public void mostrarInorden() { mostrarInorden(root); System.out.println(); }
    private void mostrarInorden(ProductoNode node) {
        if (node != null) {
            mostrarInorden(node.left);
            System.out.print(node.codigo + " ");
            mostrarInorden(node.right);
        }
    }

    // IMPRESIÓN DEL ÁRBOL
    public void imprimirArbol() { imprimirArbol(root, "", true); }
    private void imprimirArbol(ProductoNode node, String prefix, boolean isTail) {
        if (node != null) {
            System.out.println(prefix + (isTail ? "└── " : "├── ") + node.codigo + " (h=" + node.height + ")");
            imprimirArbol(node.left, prefix + (isTail ? "    " : "│   "), false);
            imprimirArbol(node.right, prefix + (isTail ? "    " : "│   "), true);
        }
    }

    // --- PRUEBA DEL SISTEMA ---
    public static void main(String[] args) {
        GestionAlmacenAVL almacen = new GestionAlmacenAVL();

        System.out.println("=== 1. REGISTRO DE PRODUCTOS (Simulando inserción desbalanceada) ===");
        almacen.insertar(100);
        almacen.insertar(120);
        almacen.insertar(140); 
        almacen.insertar(90);
        almacen.insertar(80); 

        System.out.println("\nEstructura actual del almacén en memoria:");
        almacen.imprimirArbol();

        System.out.println("\n=== 2. RECORRIDO DE VERIFICACIÓN ===");
        System.out.print("Códigos de productos en inventario (Inorden): ");
        almacen.mostrarInorden();

        System.out.println("\n=== 3. BÚSQUEDA EN TIEMPO REAL ===");
        int[] codigosABuscar = {120, 999};
        for (int c : codigosABuscar) {
            System.out.println("¿Existe el código " + c + "? -> " + (almacen.buscar(c) ? "SI" : "NO"));
        }

        System.out.println("\n=== 4. RETIRO / ELIMINACIÓN DE PRODUCTOS ===");
        System.out.println("Eliminando producto descontinuado (Código 140)...");
        almacen.eliminar(140);
        almacen.imprimirArbol();
    }
}