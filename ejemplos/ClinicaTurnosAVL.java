package ejemplos;


public class ClinicaTurnosAVL {

    static class TurnoNode {
        int numeroTurno;
        int height;
        TurnoNode left, right;

        TurnoNode(int numeroTurno) {
            this.numeroTurno = numeroTurno;
            this.height = 1;
        }
    }

    private TurnoNode root;

    private int height(TurnoNode n) { return n == null ? 0 : n.height; }
    private int getBalance(TurnoNode n) { return n == null ? 0 : height(n.right) - height(n.left); }

    // --- OPERACIONES DE ROTACIÓN ---
    private TurnoNode rotateRight(TurnoNode y) {
        TurnoNode x = y.left;
        TurnoNode T2 = x.right;
        x.right = y;
        y.left = T2;
        y.height = Math.max(height(y.left), height(y.right)) + 1;
        x.height = Math.max(height(x.left), height(x.right)) + 1;
        return x;
    }

    private TurnoNode rotateLeft(TurnoNode x) {
        TurnoNode y = x.right;
        TurnoNode T2 = y.left;
        y.left = x;
        x.right = T2;
        x.height = Math.max(height(x.left), height(x.right)) + 1;
        y.height = Math.max(height(y.left), height(y.right)) + 1;
        return y;
    }

    // --- OPERACIÓN: INSERTAR NUEVO TURNO ---
    public void insertarTurno(int numero) { root = insertarTurno(root, numero); }
    private TurnoNode insertarTurno(TurnoNode node, int numero) {
        if (node == null) return new TurnoNode(numero);

        if (numero < node.numeroTurno) node.left = insertarTurno(node.left, numero);
        else if (numero > node.numeroTurno) node.right = insertarTurno(node.right, numero);
        else return node; // no se permiten turnos duplicados

        node.height = 1 + Math.max(height(node.left), height(node.right));
        int balance = getBalance(node);

        // control balanceo automático
        if (balance < -1 && numero < node.left.numeroTurno) return rotateRight(node);
        if (balance > 1 && numero > node.right.numeroTurno) return rotateLeft(node);
        if (balance < -1 && numero > node.left.numeroTurno) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        if (balance > 1 && numero < node.right.numeroTurno) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }
        return node;
    }

    // OPERACION: BUSCAR UN TURNO 
    public boolean buscarTurno(int numero) { return buscarTurno(root, numero); }
    private boolean buscarTurno(TurnoNode node, int numero) {
        if (node == null) return false;
        if (numero == node.numeroTurno) return true;
        return numero < node.numeroTurno ? buscarTurno(node.left, numero) : buscarTurno(node.right, numero);
    }

    // OPERACIÓN: ELIMINAR TURNO 
    public void atenderTurno(int numero) { root = atenderTurno(root, numero); }
    private TurnoNode atenderTurno(TurnoNode node, int numero) {
        if (node == null) return null;

        if (numero < node.numeroTurno) node.left = atenderTurno(node.left, numero);
        else if (numero > node.numeroTurno) node.right = atenderTurno(node.right, numero);
        else {
            if (node.left == null || node.right == null) {
                node = (node.left != null) ? node.left : node.right;
            } else {
                TurnoNode temp = getMin(node.right);
                node.numeroTurno = temp.numeroTurno;
                node.right = atenderTurno(node.right, temp.numeroTurno);
            }
        }

        if (node == null) return null;

        node.height = 1 + Math.max(height(node.left), height(node.right));
        int balance = getBalance(node);

        // rebalanceo estructural post-eliminacion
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

    private TurnoNode getMin(TurnoNode node) {
        while (node.left != null) node = node.left;
        return node;
    }

    // IMPRESIÓN JERÁRQUICA 
    public void mostrarEstructura() { mostrarEstructura(root, "", true); }
    private void mostrarEstructura(TurnoNode node, String prefix, boolean isTail) {
        if (node != null) {
            System.out.println(prefix + (isTail ? "└── Turno " : "├── Turno ") + node.numeroTurno);
            mostrarEstructura(node.left, prefix + (isTail ? "    " : "│   "), false);
            mostrarEstructura(node.right, prefix + (isTail ? "    " : "│   "), true);
        }
    }

    // PRUEBA 
    public static void main(String[] args) {
        ClinicaTurnosAVL clinica = new ClinicaTurnosAVL();

        System.out.println("=== 1. REGISTRO CRONOLÓGICO DE PACIENTES ===");
        System.out.println("Ingresando Turno 10..."); clinica.insertarTurno(10);
        System.out.println("Ingresando Turno 20..."); clinica.insertarTurno(20);
        System.out.println("Ingresando Turno 30... (¡Se disparará rebalanceo automático!)"); 
        clinica.insertarTurno(30);

        System.out.println("\nEstructura actual de la cola de atención:");
        clinica.mostrarEstructura();

        System.out.println("\n=== 2. ATENCIÓN DE PACIENTES (ELIMINACIÓN) ===");
        System.out.println("Atendiendo y liberando el Turno 10...");
        clinica.atenderTurno(10);
        clinica.mostrarEstructura();
    }
}