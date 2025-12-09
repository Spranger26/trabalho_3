package aed.tables;

import java.util.function.Function;
import java.util.ArrayList;

class UAlshBucket<Key,Value> implements IUAlshBucket<Key,Value>  // bucket é a variável que vai guardar cava par <Key, Value> nas tabelas
{
    //devem guardar no balde tudo o que for necessário para implementar
    //as funções públicas da interface. Mas podem também adicionar outros
    //campos e métodos (incluindo o construtor), caso o entendam.

    Key key;
    Value value;
    int hc1;
    int hc2;


    public UAlshBucket(Key key, Value value,  int hc1, int hc2)
    {
        this.key = key;
        this.value = value;
        this.hc1 = hc1;
        this.hc2 = hc2;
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


    @Override
    public boolean isEmpty()
    {
        return key == null && value == null;
    }


    @Override
    public boolean isDeleted()
    {
        return key != null && value == null;
    }
}

public class UAlshTable<Key,Value>
{
    int size;
    int primeIndex;
    int deletedNotRemoved;
    long numComparacoes = 0; // Mudado para public para facilitar teste ou cria getters
    long numPuts = 0;
    long numSearches = 0;

    private static final int L = 5;              // L é o numero de tableas
    UAlshBucket<Key, Value>[][] M;               // M vai ser um array grande que vai armazenar as outras 5 tabelas
    UAlshBucket<Key, Value>[] T1;
    UAlshBucket<Key, Value>[] T2;
    UAlshBucket<Key, Value>[] T3;
    UAlshBucket<Key, Value>[] T4;
    UAlshBucket<Key, Value>[] T5;

    Function<Key,Integer> hc2;

    //maxSt é uma variável max Shared Table

    private static final int[] primes =
    {
            5, 7, 11, 17, 37, 79, 163, 331,
            673, 1361, 2729, 5471, 10949,
            21911, 43853, 87719, 175447, 350899,
            701819, 1403641, 2807303, 5614657,
            11229331, 22458671, 44917381, 89834777, 179669557
    };


    @SuppressWarnings("unchecked")
    public UAlshTable(Function<Key,Integer> hc2)
    {
        this.size = 0;
        this.primeIndex = 4;
        this.deletedNotRemoved = 0;

        this.T1 = (UAlshBucket<Key, Value>[]) new UAlshBucket[primes[4]];
        this.T2 = (UAlshBucket<Key, Value>[]) new UAlshBucket[primes[3]];
        this.T3 = (UAlshBucket<Key, Value>[]) new UAlshBucket[primes[2]];
        this.T4 = (UAlshBucket<Key, Value>[]) new UAlshBucket[primes[1]];
        this.T5 = (UAlshBucket<Key, Value>[]) new UAlshBucket[primes[0]];

        this.M = new UAlshBucket[L][];          // array que vai conter as tabelas
        this.M[0] = T1;
        this.M[1] = T2;
        this.M[2] = T3;
        this.M[3] = T4;
        this.M[4] = T5;

        this.hc2 = hc2;
    }


    public int size()               // nº de buckets (m)
    {
        return size;
    }


    @SuppressWarnings("unchecked")
    private void resize(boolean up)
    {
        int newIndex = up ? primeIndex + 1 : primeIndex - 1;

        if (newIndex < 4)
        {
            newIndex = 4;
        }
        if (newIndex >= primes.length)
        {
            return;
        }
        if (newIndex == primeIndex)
        {
            return;
        }
        UAlshBucket<Key, Value>[][] oldM = M;
        this.primeIndex = newIndex;

        this.T1 = (UAlshBucket<Key, Value>[]) new UAlshBucket[primes[primeIndex]];
        this.T2 = (UAlshBucket<Key, Value>[]) new UAlshBucket[primes[primeIndex - 1]];
        this.T3 = (UAlshBucket<Key, Value>[]) new UAlshBucket[primes[primeIndex - 2]];
        this.T4 = (UAlshBucket<Key, Value>[]) new UAlshBucket[primes[primeIndex - 3]];
        this.T5 = (UAlshBucket<Key, Value>[]) new UAlshBucket[primes[primeIndex - 4]];

        this.M = new UAlshBucket[L][];
        this.M[0] = T1;
        this.M[1] = T2;
        this.M[2] = T3;
        this.M[3] = T4;
        this.M[4] = T5;

        this.size = 0;
        this.deletedNotRemoved = 0;

        for (int i = 0; i < L; i++)
        {
            UAlshBucket<Key, Value>[] oldTable = oldM[i];
            if (oldTable == null) continue;

            for (UAlshBucket<Key, Value> bucket : oldTable)
            {
                if (bucket != null && !bucket.isDeleted())
                {
                    fastPut(bucket.key, bucket.value);
                }
            }
        }
    }


    public int hashFunc(int hc1, int hc2, int tableIndex, int m)
    {
        return Math.abs((hc1 + ((tableIndex + 1) * hc2)) % m);
    }

    public int getMainCapacity()
    {
        return T1.length;
    }


    private int[] BucketIndices(Key k, int hc1, int hc2_val)
    {
        int[] indices = new int[L];
        for(int i = 0; i < L; i++)
        {
            indices[i] = hashFunc(hc1, hc2_val, i, M[i].length);
        }
        return indices;
    }


    public int getTotalCapacity()
    {
        int total = 0;
        for(int i = 0; i < L; i++)
        {
            total += M[i].length;
        }
        return total;
    }


    public float getLoadFactor()
    {
        if (getTotalCapacity() == 0)
        {
            return 0.0f;
        }
        return (float) (size + deletedNotRemoved) / getTotalCapacity();
    }


    public int getDeletedNotRemoved()
    {
        return deletedNotRemoved;
    }


    @SuppressWarnings("unchecked")
    public IUAlshBucket<Key,Value>[] getSubTable(int i)
    {
        if (i < 1 || i > L)
        {
            return null;
        }
        return (IUAlshBucket<Key, Value>[]) M[i-1];
    }


    public boolean containsKey(Key k)
    {
        return get(k) != null;
    }


    public Value get(Key k)
    {
        if (k == null)
        {
            return null;
        }
        this.numSearches++;

        int hc1 = k.hashCode();
        int hc2_val = hc2.apply(k);
        int[] indices = BucketIndices(k, hc1, hc2_val);

        for (int i = 0; i < L; i++)
        {
            UAlshBucket<Key, Value> bucket = M[i][indices[i]];
            if (bucket != null)
            {
                if (bucket.hc1 == hc1 && bucket.hc2 == hc2_val)
                {
                    this.numComparacoes++;
                    if (bucket.key.equals(k))
                    {
                        if (bucket.isDeleted())
                        {
                            return null;
                        }
                        return bucket.value;
                    }
                }
            }
        }
        return null;
    }


    public void put(Key k, Value v)
    {
        if (k == null)
        {
            return;
        }
        if (v == null)
        {
            delete(k);
            return;
        }
        this.numPuts++;

        int hc1 = k.hashCode();
        int hc2_val = hc2.apply(k);
        int[] indices = BucketIndices(k, hc1, hc2_val);

        for (int i = 0; i < L; i++)
        {
            UAlshBucket<Key, Value> bucket = M[i][indices[i]];
            if (bucket != null && bucket.hc1 == hc1 && bucket.hc2 == hc2_val)
            {
                this.numComparacoes++;
                if (bucket.key.equals(k))
                {
                    bucket.value = v;
                    if (bucket.isDeleted())         // Se o balde estava "apagado", revivemo-lo
                    {
                        size++;
                        deletedNotRemoved--;
                    }
                    return;
                }
            }
        }
        if (size >= T1.length)
        {
            resize(true);
            put(k, v);
            return;
        }
        for (int i = 0; i < L; i++)          // INSERIR numa nova posição
        {
            UAlshBucket<Key, Value> bucket = M[i][indices[i]];
            if (bucket == null || bucket.isDeleted())           // Podemos inserir se for null ou isDeleted
            {
                if (bucket == null)
                {
                    M[i][indices[i]] = new UAlshBucket<>(k, v, hc1, hc2_val);       // Cria um novo balde
                    size++;
                }
                else
                {
                    // Reciclar balde apagado
                    bucket.key = k;
                    bucket.value = v;
                    bucket.hc1 = hc1;
                    bucket.hc2 = hc2_val;
                    size++;
                    deletedNotRemoved--;
                }
                return; // Inserido com sucesso
            }
        }
        resize(true);
        put(k, v);
    }


    public void fastPut(Key k, Value v)
    {
        int hc1 = k.hashCode();
        int hc2_val = hc2.apply(k);
        int[] indices = BucketIndices(k, hc1, hc2_val);

        for (int i = 0; i < L; i++)         // No resize, as tabelas são novas, logo só há nulls e n precisamos de verificar quase nada
        {
            if (M[i][indices[i]] == null)
            {
                M[i][indices[i]] = new UAlshBucket<>(k, v, hc1, hc2_val);
                size++;
                return;
            }
        }
    }


    public void delete(Key k)
    {
        if (k == null) return;

        int hc1 = k.hashCode();
        int hc2_val = hc2.apply(k);
        int[] indices = BucketIndices(k, hc1, hc2_val);
        boolean deleted = false;

        for (int i = 0; i < L; i++)
        {
            UAlshBucket<Key, Value> bucket = M[i][indices[i]];
            if (bucket != null && bucket.hc1 == hc1 && bucket.hc2 == hc2_val)
            {
                this.numComparacoes++;
                if (bucket.key.equals(k))
                {
                    if (!bucket.isDeleted())
                    {
                        bucket.value = null;
                        size--;
                        deletedNotRemoved++;
                        deleted = true;
                    }
                    break;
                }
            }
        }

        if (deleted && T1.length > 37 && size < T1.length / 4.0)
        {
            resize(false);
        }
    }


    public Iterable<Key> keys()
    {
        ArrayList<Key> list = new ArrayList<>();

        for (int i = 0; i < L; i++)
        {
            UAlshBucket<Key, Value>[] table = M[i];
            if (table == null)
            {
                continue;
            }
            for (int j = 0; j < table.length; j++)
            {
                UAlshBucket<Key, Value> bucket = table[j];

                if (bucket != null &&
                        bucket.key != null &&
                        bucket.value != null)
                {
                    list.add(bucket.key);
                }
            }
        }
        return list;
    }


    public void resetCounters()     // vai dar reset para poder fazer um novo teste
    {
        this.numComparacoes = 0;
        this.numPuts = 0;
        this.numSearches = 0;
    }


    public static void main(String[] arg)
    {
        System.out.println("Inicio dos teste");

        Function<Integer, Integer> hash2 = k -> k % 1000;

        UAlshTable<Integer, Integer> table = new UAlshTable<>(hash2);
        int N = 200000;
        System.out.println("PUT: \n");
        System.out.println("Serão inceridos " + N + " elementos");

        table.resetCounters(); // dá reset para poder fazer um novo teste
        long startPut = System.currentTimeMillis();

        for (int i = 0; i < N; i++)
        {
            table.put(i, i);            // Chave i, Valor i
        }
        long tempoPut = System.currentTimeMillis() - startPut;

        System.out.println("Tempo: " + tempoPut + " ms\n");
        System.out.println("Total de Puts: " + table.numPuts);
        System.out.println("Total de Comparacoes: " + table.numComparacoes);
        double avgCompPut = (double) table.numComparacoes / table.numPuts;
        System.out.printf("Media Comparacoes: %.4f \n \n", avgCompPut);

        System.out.println("GET: \n");
        int search_limit = 200000;

        table.resetCounters();      // dá reset novamente para poder fazer um novo teste

        for (int i = 0; i < search_limit; i++)
        {
            table.get(i);
        }

        double avgCompHit = (double) table.numComparacoes / table.numSearches;
        System.out.println("Total: " + table.numSearches);
        System.out.println("Total de Comparacoes: " + table.numComparacoes);
        System.out.printf("Media de Comparacoes: %.4f\n", avgCompHit);

        System.out.println("\nGET(para Chaves INEXISTENTES): \n");

        table.resetCounters();      // dá reset novamente para poder fazer um novo teste

        for (int i = N; i < N + search_limit; i++)
        {
            table.get(i);
        }
        double avgCompMiss = (double) table.numComparacoes / table.numSearches;
        System.out.println("Total pesquisas: " + table.numSearches);
        System.out.println("Total de Comparacoes: " + table.numComparacoes);
        System.out.printf("Media de Comparacoes: %.4f \n", avgCompMiss);
    }
}
