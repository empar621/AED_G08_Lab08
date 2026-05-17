package actividades;

import exceptions.ItemDuplicated;

public class AVLTree<E extends Comparable<E>> extends BSTree<E> {

    protected class NodeAVL extends Node {
        protected int bf; 

        public NodeAVL(E data) {
            super(data);  
            this.bf = 0;  
        }

        @Override
        public String toString() {
            return data.toString() + " (bf=" + this.bf + ")";
        }
    }

    public AVLTree() {
        super(); 
    }
    
    private boolean height;
    
    @Override
    public void insert(E x) throws ItemDuplicated {
        this.height = false; 
        this.root = insert(x, (NodeAVL) this.root); 
    }

    protected Node insert(E x, NodeAVL node) throws ItemDuplicated {
        NodeAVL fat = node; 

        if (node == null) {
            this.height = true; 
            fat = new NodeAVL(x); 
        } 
        else {
            int resC = node.data.compareTo(x); 

            if (resC == 0) {
                throw new ItemDuplicated(x + " ya se encuentra en el árbol..."); 
            }

            if (resC < 0) { 
                fat.right = insert(x, (NodeAVL) node.right); 
                
                if (this.height) { 
                    switch (fat.bf) {
                        case -1: 
                            fat.bf = 0; 
                            this.height = false; 
                            break;
                        case 0: 
                            fat.bf = 1;
                            this.height = true; 
                            break;
                        case 1: 
                            fat = balanceToLeft(fat); 
                            this.height = false; 
                            break;
                    }
                }
            } 
            else { 
                fat.left = insert(x, (NodeAVL) node.left);
                
                if (this.height) { 
                    switch (fat.bf) {
                        case 1: 
                            fat.bf = 0;
                            this.height = false; 
                            break;
                        case 0: 
                            fat.bf = -1;
                            this.height = true; 
                            break;
                        case -1:
                            fat = balanceToRight(fat); 
                            this.height = false; 
                            break;
                    }
                }
            }
        }
        return fat; 
    }
    
    // 1. ROTACIÓN SIMPLE IZQUIERDA (RSL / rotateSL)
    private NodeAVL rotateSL(NodeAVL node) {
        NodeAVL p = (NodeAVL) node.right;
        node.right = p.left;             
        p.left = node;                    
        return p;                         
    }

    // 2. ROTACIÓN SIMPLE DERECHA (RSR / rotateSR)
    private NodeAVL rotateSR(NodeAVL node) {
        NodeAVL p = (NodeAVL) node.left;  
        node.left = p.right;              
        p.right = node;                  
        return p;                       
    }
    
    // 3. BALANCEO HACIA LA IZQUIERDA (balanceToLeft)
    private NodeAVL balanceToLeft(NodeAVL node) {
        NodeAVL hijo = (NodeAVL) node.right; 

        switch (hijo.bf) {
            case 1: 
                node.bf = 0;
                hijo.bf = 0;
                return rotateSL(node); 

            case 0: 
                node.bf = 1;
                hijo.bf = -1;
                return rotateSL(node);

            case -1:
                NodeAVL nieto = (NodeAVL) hijo.left; 
                
                if (nieto.bf == 1) {
                    node.bf = -1;
                    hijo.bf = 0;  
                } else if (nieto.bf == 0) {
                    node.bf = 0;  
                    hijo.bf = 0;  
                } else { 
                    node.bf = 0;  
                    hijo.bf = 1;
                }
                nieto.bf = 0; 
                node.right = rotateSR(hijo); 
                return rotateSL(node);      
        }
        return node;
    }

    // 4. BALANCEO HACIA LA DERECHA (balanceToRight)
    private NodeAVL balanceToRight(NodeAVL node) {
        NodeAVL hijo = (NodeAVL) node.left; 

        switch (hijo.bf) {
            case -1: 
                node.bf = 0;
                hijo.bf = 0;
                return rotateSR(node);

            case 0: 
                node.bf = -1;
                hijo.bf = 1;
                return rotateSR(node);

            case 1:
                NodeAVL nieto = (NodeAVL) hijo.right; 
                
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
                
                node.left = rotateSL(hijo);
                return rotateSR(node);     
        }
        return node;
    }
    
    // EJERCICIO 3

    @Override
    public void remove(E x) {
        this.height = false; 
        this.root = remove(x, (NodeAVL) this.root);
    }

    protected Node remove(E x, NodeAVL node) {
        if (node == null) {
            System.out.println("El elemento no se encuentra en el árbol.");
            return null;
        }

        int resC = node.data.compareTo(x);

        if (resC < 0) { 
            node.right = remove(x, (NodeAVL) node.right);
            if (this.height) { 
                node = checkBalanceRemoveRight(node);
            }
        } 
        else if (resC > 0) { 
            node.left = remove(x, (NodeAVL) node.left);
            if (this.height) { 
                node = checkBalanceRemoveLeft(node);
            }
        } 
        else { 
            
            // CASO 1: Nodo Hoja o CASO 2: Un solo hijo
            if (node.left == null || node.right == null) {
                NodeAVL temp = (node.left != null) ? (NodeAVL) node.left : (NodeAVL) node.right;
                this.height = true; 
                return temp; 
            } 
            else { 
                // CASO 3: Nodo con dos hijos -> Buscar Sucesor Inorden
                NodeAVL successor = getMin((NodeAVL) node.right);
                node.data = successor.data; 
                
                node.right = remove(successor.data, (NodeAVL) node.right);
                if (this.height) {
                    node = checkBalanceRemoveRight(node);
                }
            }
        }
        return node;
    }

    private NodeAVL getMin(NodeAVL node) {
        NodeAVL current = node;
        while (current.left != null) {
            current = (NodeAVL) current.left;
        }
        return current;
    }

    private NodeAVL checkBalanceRemoveLeft(NodeAVL node) {
        switch (node.bf) {
            case -1: 
                node.bf = 0;
                this.height = true; 
                return node;
            case 0:
                node.bf = 1;
                this.height = false;
                return node;
            case 1: 
                NodeAVL hijoDer = (NodeAVL) node.right;
                int anteriorBf = hijoDer.bf;
                
                node = balanceToLeft(node); 

                this.height = (anteriorBf != 0);
                return node;
        }
        return node;
    }

    private NodeAVL checkBalanceRemoveRight(NodeAVL node) {
        switch (node.bf) {
            case 1: 
                node.bf = 0;
                this.height = true; 
                return node;
            case 0:
                node.bf = -1;
                this.height = false;
                return node;
            case -1: 
                NodeAVL hijoIzq = (NodeAVL) node.left;
                int anteriorBf = hijoIzq.bf;
                
                node = balanceToRight(node); 
                
                this.height = (anteriorBf != 0);
                return node;
        }
        return node;
    }
    
    // EJERCICIO 4
    public void breadthFirstSearch() {
        int maxLevel = getTreeHeight((NodeAVL) this.root);
        
        for (int level = 0; level < maxLevel; level++) {
            printGivenLevel((NodeAVL) this.root, level);
        }
        System.out.println(); 
    }

    private void printGivenLevel(NodeAVL node, int level) {
        if (node == null) {
            return; 
        }
        
        if (level == 0) {
            System.out.print(node.data + " ");
        } 
        else if (level > 0) {
            printGivenLevel((NodeAVL) node.left, level - 1);
            printGivenLevel((NodeAVL) node.right, level - 1);
        }
    }

    private int getTreeHeight(NodeAVL node) {
        if (node == null) {
            return 0;
        }
        return 1 + Math.max(getTreeHeight((NodeAVL) node.left), getTreeHeight((NodeAVL) node.right));
    }
    
    // EJERCICIO 6
    public void preOrder() {
        preOrder((NodeAVL) this.root);
        System.out.println(); 
    }

    protected void preOrder(NodeAVL node) {
        if (node != null) {
            System.out.print(node.data + " ");
            
            preOrder((NodeAVL) node.left);
            
            preOrder((NodeAVL) node.right);
        }
    }
}