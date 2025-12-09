package aed.trees;

import java.util.ArrayList;
import java.util.Random;

//this is defined as an outer class because that way we can save 8 bytes for each node.
//and we don't really need a pointer to the UAlgTree Object anyway
class UAlgTreeNode<Key extends Comparable<Key>,Value> implements IUAlgTreeNode<Key, Value>
{
    Key key;
    Value value;
    int size;
    UAlgTreeNode<Key,Value> left;
    UAlgTreeNode<Key,Value> right;

    //implement your node logic in this class
    //you can add any fields to the class, if you think they are necessary
    public UAlgTreeNode(Key key, Value value)
    {
        this.key = key;
        this.value = value;
        this.size = 1;
        this.left = null;
        this.right = null;
    }

    //you need to implement all the interface methods or else your project won't pass
    //most of the Mooshak tests
    //Although you can, you don't need to use these methods on your code, these are for testing purposes
    @Override
    public IUAlgTreeNode<Key, Value> getLeft()
    {
        return left;
    }

    @Override
    public IUAlgTreeNode<Key, Value> getRight()
    {
        return right;
    }

    @Override
    public int getSize()
    {
        return size;
    }

    @Override
    public int getWeight()
    {
       return size + 1;
    }

    @Override
    public Key getKey()
    {
        return key;
    }

    @Override
    public Value getValue()
    {
        return value;
    }
}



public class UAlgTree<Key extends Comparable<Key>,Value>
{
    private UAlgTreeNode<Key,Value> root;
    private Value temp;
    private boolean umarotacao;

    public UAlgTree()
    {
        this.root = null;
    }

    //This method is used only because of automatic tests using Mooshak
    //so that I can be sure you are implementing the UAlgTree correctly
    //Normally, I would not make an internal data structure public, because we're breaking
    //data abstraction barriers, which is often a bad idea
    //Anyway, at least I'm using an interface which creates some separation between
    //your code and the interface I will use. This means that you are free to implement
    //the node as you best see fit. Also, I'm only using getters for the interface, which
    // implies I cannot change your nodes.

    public IUAlgTreeNode<Key,Value> getRoot()
    {
        return root;
    }


    public int size()
    {
        return size(root);
    }


    private int size(UAlgTreeNode<Key, Value> n)
    {
        return n == null ? 0 : n.size;
    }


    private int weight(UAlgTreeNode<Key, Value> n)
    {
        return n == null ? 1 : n.getWeight();            // função w(n) se for null é 1 caso contrário calcula com o getWeight()
    }


    public Value get(Key k)
    {
        if(this.root == null)
        {
            return null;
        }
        temp = null;
        umarotacao = false;

        this.root = getget(this.root, k);
        return temp;
    }


    public UAlgTreeNode<Key,Value> getget(UAlgTreeNode<Key,Value> n, Key k)
    {
        if(n == null)
        {
            return null;
        }
        int comp = k.compareTo(n.getKey());

        if(comp < 0)        // a key é menor
        {
            n.left = getget(n.left, k);
            if(!umarotacao && n.left != null && temp != null)
            {
                if(n == this.root || IsSafeRight(n))
                {
                    n = rotateRight(n);
                    umarotacao = true;
                }
            }
        }
        else if(comp > 0)      // a key é maior
        {
            n.right = getget(n.right, k);
            if(!umarotacao && n.right != null && temp != null)
            {
                if(n == this.root || IsSafeLeft(n))
                {
                    n = rotateLeft(n);
                    umarotacao = true;
                }
            }
        }
        else        // encontramos a key k
        {
            temp = n.getValue();
            return n;
        }
        return n;
    }

    // as funções IsSafe vão ver se podemos fazer rotações no metodo get
    public boolean IsSafeLeft(UAlgTreeNode<Key,Value> n)
    {
        UAlgTreeNode<Key,Value> filho = n.right;
        if(filho == null)
        {
            return false;
        }
        else
        {
            double pesoPai = weight(n);
            double pesofilhodir = weight(filho.right);
            double pesofilhoesq = weight(filho.left);

            if(pesoPai <= 3.5 * pesofilhodir && pesoPai <= 3.5 * pesofilhoesq + pesofilhodir)
            {
                return true;
            }
            else
            {
                return false;
            }
        }
    }


    public boolean IsSafeRight(UAlgTreeNode<Key,Value> n)
    {
        UAlgTreeNode<Key,Value> filho = n.left;
        if(filho == null)
        {
            return false;
        }
        else
        {
            double pesoPai = weight(n);
            double pesofilhodir = weight(filho.right);
            double pesofilhoesq = weight(filho.left);

            if(pesoPai <= 3.5 * pesofilhoesq && pesoPai <= 3.5 * pesofilhodir + pesofilhoesq)
            {
                return true;
            }
            else
            {
                return false;
            }
        }
    }


    public boolean contains(Key k)
    {
        return contains2(k, this.root);
    }


    public boolean contains2(Key k, IUAlgTreeNode<Key,Value> n)
    {
        if(n == null)
        {
            return false;
        }

        int comp = k.compareTo(n.getKey());
        if(comp < 0)
        {
            return contains2(k, n.getLeft());
        }
        else if(comp > 0)
        {
            return contains2(k, n.getRight());
        }
        else
        {
            return true;
        }
    }


    private UAlgTreeNode<Key, Value> rotateRight(UAlgTreeNode<Key, Value> n)
    {
        UAlgTreeNode<Key, Value> filhoesq = n.left;
        n.left = filhoesq.right;
        filhoesq.right = n;

        UpdateDoNo(n);
        UpdateDoNo(filhoesq);

        return filhoesq;
    }


    private UAlgTreeNode<Key, Value> rotateLeft(UAlgTreeNode<Key, Value> n)
    {
        UAlgTreeNode<Key, Value> filhodir = n.right;
        n.right = filhodir.left;
        filhodir.left = n;

        UpdateDoNo(n);
        UpdateDoNo(filhodir);

        return filhodir;
    }


    public UAlgTreeNode<Key,Value> balance(UAlgTreeNode<Key,Value> n)
    {
        UAlgTreeNode<Key,Value> nodePai = n;
        UAlgTreeNode<Key,Value> nodefilhoDir = n.right;
        UAlgTreeNode<Key,Value> nodefilhoEsq = n.left;

        double pesoNodeFilhoDir = weight(nodefilhoDir);
        double pesoNodeFilhoEsq = weight(nodefilhoEsq);

        // o filho 'gordo' é o direito
        if(pesoNodeFilhoEsq < pesoNodeFilhoDir / 2.5)
        {
            UAlgTreeNode<Key,Value> nodeNetodir = nodefilhoDir.right;
            UAlgTreeNode<Key,Value> nodeNetoesq = nodefilhoDir.left;
            double pesoNodeNetoEsq = weight(nodeNetoesq);
            double pesoNodeNetoDir = weight(nodeNetodir);

            if(pesoNodeNetoEsq > 1.5 * pesoNodeNetoDir)
            {
                n.right = rotateRight(nodefilhoDir);
            }
            n = rotateLeft(n);
        }
        // o filho 'gordo' é o esquerdo
        else if(pesoNodeFilhoDir < pesoNodeFilhoEsq / 2.5)
        {
            UAlgTreeNode<Key,Value> nodeNetodir2 = nodefilhoEsq.right;
            UAlgTreeNode<Key,Value> nodeNetoesq2 = nodefilhoEsq.left;
            double pesoNodeNetoEsq2 = weight(nodeNetoesq2);
            double pesoNodeNetoDir2 = weight(nodeNetodir2);

            if(pesoNodeNetoDir2 > 1.5 * pesoNodeNetoEsq2)
            {
                n.left = rotateLeft(nodefilhoEsq);
            }
            n = rotateRight(n);
        }
        return n;
    }


    public void put(Key k, Value v)
    {
        if(v == null)
        {
            delete(k);
            return;
        }
        this.root = add(this.root, k, v);
    }


    public UAlgTreeNode<Key,Value> add(UAlgTreeNode<Key,Value> n, Key k, Value v)
    {
        if(n == null)
        {
            return new UAlgTreeNode<Key,Value>(k, v);
        }
        int comp = k.compareTo(n.getKey());

        if(comp < 0)
        {
            n.left = add(n.left, k, v);
        }
        else if(comp > 0)
        {
            n.right = add(n.right, k, v);
        }
        else
        {
            n.value = v;
            return n;   // Retornamos n diretamente, pq a estrutura não mudou (não precisamos de balancear)
        }
        UpdateDoNo(n);
        return balance(n);
    }


    private void UpdateDoNo(UAlgTreeNode<Key, Value> n)
    {
        if (n == null)
        {
            return;
        }

        int subArvoreEsq;
        int subArvoreDir;

        // atualiza a sub-árvore esquerda
        if(n.left != null)
        {
            subArvoreEsq = n.left.getSize();
        }
        else
        {
            subArvoreEsq = 0;
        }

        // atualiza a sub-árvore direita
        if(n.right != null)
        {
            subArvoreDir = n.right.getSize();
        }
        else
        {
            subArvoreDir = 0;
        }
        n.size = 1 + subArvoreEsq + subArvoreDir;
    }


    public void delete(Key k)
    {
        this.root = eliminar(this.root, k);
    }


    public UAlgTreeNode<Key, Value> getMinimo(UAlgTreeNode<Key, Value> n)
    {
        if (n == null)
        {
            return null;
        }
        while(n.getLeft() != null)
        {
            n = n.left;
        }
        return n;
    }


    public UAlgTreeNode<Key,Value> eliminar(UAlgTreeNode<Key,Value> n,Key k)
    {
        if(n == null)
        {
            return null;
        }
        int comp = k.compareTo(n.getKey());
        if(comp < 0)
        {
            n.left = eliminar(n.left, k);
        }
        else if(comp > 0)
        {
            n.right = eliminar(n.right, k);
        }
        else
        {
            //temos 3 casos possiveis quando nao tem filhos, quanto tem apenas 1 filho e quando tem 2 filhos
            // 0 filhos basta remover o nó do valor pretendido
            // 1 filho o nó é substituido pelo seu filho
            if(n.getRight() == null)
            {
                return n.left;
            }
            if(n.getLeft() == null)
            {
                return n.right;
            }

            // 2 filhos encontrar n2 que é o nó com menor chave possivel na sub-árvore direita do nó original trocar a posição desses dois valores e remover o novo n2
            UAlgTreeNode<Key, Value> n2 = getMinimo(n.right);
            n.key = n2.key;
            n.value = n2.value;

            // elimina o nó que é pedido após as trocas
            n.right = deleteMin(n.right);
        }
        UpdateDoNo(n);
        return balance(n);
    }


    private UAlgTreeNode<Key, Value> deleteMin(UAlgTreeNode<Key, Value> n) {
        if (n.left == null)
        {
            return n.right;
        }
        n.left = deleteMin(n.left);

        UpdateDoNo(n);
        return balance(n);
    }


    public Iterable<Key> keys()
    {
        ArrayList<Key> Lista = new ArrayList<>();
        listadekeys(this.root, Lista);
        return Lista;
    }


    private void listadekeys(UAlgTreeNode<Key,Value> n, ArrayList<Key> Lista){
        if(n==null)
        {
            return;
        }
        listadekeys(n.left, Lista);

        Lista.add(n.getKey());
        listadekeys(n.right, Lista);
    }


    public Iterable<Value> values()
    {
        ArrayList<Value> Lista2 = new ArrayList<>();
        listadeValues(this.root, Lista2);

        return Lista2;
    }


    private void listadeValues(UAlgTreeNode<Key, Value>n, ArrayList<Value> Lista)
    {
        if(n==null)
        {
            return;
        }
        listadeValues(n.left, Lista);

        Lista.add(n.getValue());
        listadeValues(n.right, Lista);
    }


    public UAlgTree<Key,Value> shallowCopy()
    {
        UAlgTree <Key, Value> copy = new UAlgTree<>();
        copy.root = copyNos(this.root);

        return copy;
    }


    private UAlgTreeNode<Key,Value> copyNos(UAlgTreeNode<Key,Value> n)
    {
        if(n == null)
        {
            return null;
        }
        UAlgTreeNode<Key, Value> newNo = new UAlgTreeNode<>(n.getKey(),n.getValue());

        newNo.size = n.getSize();
        newNo.left = copyNos(n.left);
        newNo.right = copyNos(n.right);

        return newNo;
    }

    // TODO: a partir daqui é tudo funções para a main

    public int profundminima()
    {
        return profundminima(this.root);
    }

    private int profundminima(UAlgTreeNode<Key, Value> n)
    {
        if (n == null)
        {
            return 0;
        }
        // Se um dos lados for nulo, temos de ir pelo outro
        if (n.left == null)
        {
            return 1 + profundminima(n.right);
        }
        if (n.right == null)
        {
            return 1 + profundminima(n.left);
        }
        return 1 + Math.min(profundminima(n.left), profundminima(n.right));
    }


    public int profundmax()
    {
        return profundmax(this.root);
    }


    private int profundmax(UAlgTreeNode<Key, Value> n)
    {
        if (n == null)
        {
            return 0;
        }
        return 1 + Math.max(profundmax(n.left), profundmax(n.right));
    }


    public static void main(String[] args)
    {
        // tamanhos para os testes de razão dobrada
        int[] testes = {100000, 200000};

        double lastTimeUniforme = 0;
        double lastTimePareto = 0;

        // ciclo que vai correr o teu código várias vezes
        for (int numeroChaves : testes)
        {
            System.out.println("testes com " + numeroChaves + " Keys");

            System.out.println("teste de balanceamento: \n");

            //Inserção Aleatória
            UAlgTree<Integer, Integer> novaArvore = new UAlgTree<>();
            Random novoelemento = new Random();

            for (int i = 0; i < numeroChaves; i++)
            {
                novaArvore.put(novoelemento.nextInt(), i);
            }
            int maxR = novaArvore.profundmax();
            int minR = novaArvore.profundminima();
            double racioR = (minR == 0) ? 0 : (double) maxR / minR; // Proteção div por 0
            System.out.println(numeroChaves + " chaves (Aleatorio): ");
            System.out.println("Max: " + maxR);
            System.out.println("Min: " + minR);
            System.out.println("Rácio: " + racioR + "\n");

            //Inserção Crescente Ordenada
            UAlgTree<Integer, Integer> arvoreOrdenada = new UAlgTree<>();

            for (int i = 0; i < numeroChaves; i++)
            {
                arvoreOrdenada.put(i, i);
            }
            int maxO = arvoreOrdenada.profundmax();
            int minO = arvoreOrdenada.profundminima();
            double racioO = (minO == 0) ? 0 : (double) maxO / minO;

            System.out.println(numeroChaves + " chaves: ");
            System.out.println("Max: " + maxO);
            System.out.println("Min: " + minO);
            System.out.println("Rácio: " + racioO + " \n");

            System.out.println("teste de eficiencia: \n");
            UAlgTree<Integer, Integer> t = new UAlgTree<>();
            ArrayList<Integer> lista = new ArrayList<>();
            int n = numeroChaves;
            Random random = new Random();

            for (int i = 0; i < n; i++)
            {
                int k = random.nextInt();
                t.put(k, i);
                lista.add(k);
            }

            // Pesquisa Aleatória (Uniforme)
            int pesquisas = 200000;
            long inicio = System.currentTimeMillis();

            for (int i = 0; i < pesquisas; i++)
            {
                t.get(lista.get(random.nextInt(n)));
            }
            long end = System.currentTimeMillis();
            double timeUniforme = (end - inicio);

            System.out.print("pesquisa aleatória: " + timeUniforme + " ms\n");

            // cálculo da razão dobrada (uniforme)
            if (lastTimeUniforme > 0) {
                double ratio = timeUniforme / lastTimeUniforme;
                System.out.print("Razão Dobrada: " + String.format("%.2f", ratio));
            }
            System.out.println();
            lastTimeUniforme = timeUniforme;

            // Regra de Pareto
            inicio = System.currentTimeMillis();
            int limit = n / 5;

            for (int i = 0; i < pesquisas; i++)
            {
                if (random.nextDouble() < 0.8)
                {
                    t.get(lista.get(random.nextInt(limit)));
                }
                else
                {
                    t.get(lista.get(limit + random.nextInt(n - limit)));
                }
            }
            end = System.currentTimeMillis();
            double timePareto = (end - inicio);

            System.out.print("regra de Pareto: " + timePareto + " ms\n");

            // cálculo da razão dobrada para a regra de Pareto
            if (lastTimePareto > 0) {
                double ratio = timePareto / lastTimePareto;
                System.out.print("Razão Dobrada: " + String.format("%.2f", ratio));
            }
            System.out.println();
            lastTimePareto = timePareto;            // Atualiza para a próxima volta
        }
    }
}