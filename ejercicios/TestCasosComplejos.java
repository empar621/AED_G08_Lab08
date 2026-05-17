package ejercicios;

import actividades.AVLTree;
public class TestCasosComplejos {

    public static void main(String[] args) {
        AVLTree<Integer> arbol = new AVLTree<>();

        // FASE 1: INSERCIÓN CON CASOS DE DESBALANCE
        System.out.println("=========================================================");
        System.out.println("  FASE 1: CONSTRUCCIÓN DEL ÁRBOL Y ROTACIONES DE INSERCIÓN");
        System.out.println("=========================================================");

        insertarYMostrar(arbol, 50);
        insertarYMostrar(arbol, 25);
        insertarYMostrar(arbol, 75);
        insertarYMostrar(arbol, 12);
        
        System.out.println("\n*** Próxima inserción (30) forzará una Rotación Doble Derecha (RDR) ***");
        insertarYMostrar(arbol, 30);
        
        insertarYMostrar(arbol, 85);

        System.out.println("\n*** Próxima inserción (35) forzará una Rotación Doble Izquierda (RDL) ***");
        insertarYMostrar(arbol, 35);

        insertarYMostrar(arbol, 28);

        // FASE 2: ELIMINACIÓN QUE PROVOCA NUEVAS ROTACIONES EN CADENA
        System.out.println("\n=========================================================");
        System.out.println("  FASE 2: ELIMINACIÓN DE NODOS Y REBALANCEO");
        System.out.println("=========================================================");

        System.out.println("\n*** Eliminando el nodo 85 (Provocará rebalanceo estructural) ***");
        eliminarYMostrar(arbol, 85);
        
        System.out.println("\n*** Eliminando el nodo 75 (Caso BST con un hijo o sustitución) ***");
        eliminarYMostrar(arbol, 75);
    }

    private static void insertarYMostrar(AVLTree<Integer> arbol, int valor) {
        try {
            System.out.println("\n--> Insertando clave: " + valor);
            arbol.insert(valor);
            arbol.inOrder(); 
        } catch (Exception e) {
            System.out.println("Error en la inserción: " + e.getMessage());
        }
    }

    private static void eliminarYMostrar(AVLTree<Integer> arbol, int valor) {
        System.out.println("\n--> Eliminando clave: " + valor);
        arbol.remove(valor);
        arbol.inOrder();
    }
}