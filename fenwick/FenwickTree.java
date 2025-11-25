package fenwick;
/*Реализовать класс FenwickTree, поддерживающий:
- void build(int[] arr) — построение по массиву;
- void update(int index, int delta) — обновление элемента;
- int prefixSum(int index) — сумма от 0 до index;
- int rangeSum(int left, int right) — сумма на отрезке.*/
public class FenwickTree {
    private int size; //размер массива
    private int[] tree; //дерево Фенвика (индексация с 1 для корректной работы формулы F)
    private int[] values; //массив с изначальными значениями элементов (индексация с 0)

    public FenwickTree() {
        this.size = 0;
        this.tree = new int[0];
        this.values = new int[0];
    }


    private void isBuilt() { //проверка, построено ли дерево
        if (tree == null || tree.length == 0) {
            throw new IllegalStateException("Дерево ещё не построено. Сначала вызовите build(arr).");
        }
    }

    private void checkIndex(int idx) { //проверка, лежит ли индекс в нужном диапазоне
        if (idx < 0 || idx >= size) {
            throw new IndexOutOfBoundsException("Индекс вне диапазона: " + idx);
        }
    }

    public void build(int[] arr) { //построение по массиву
        if (arr == null) {
            throw new IllegalArgumentException("Исходный массив не может быть пустым!");
        }
        this.size = arr.length;
        this.tree = new int[size + 1];
        this.values = new int[size];
        System.arraycopy(arr, 0, values, 0, size);
        for (int i = 1; i <= size; i++) {
            tree[i] += values[i - 1];
            int j = i + (i & -i);
            if (j <= size) {
                tree[j] += tree[i];
            }
        }
    }

    public void update(int index, int delta) { //обновление элемента
        isBuilt();
        checkIndex(index);
        values[index] += delta;
        index += 1; //переход к  1-based индексации
        while (index <= size) {
            tree[index] += delta;
            index += (index & -index);
        }
    }

    public int prefixSum(int index) { //сумма от 0 до index
        isBuilt();
        checkIndex(index);
        int result = 0;
        index += 1; //переход к  1-based индексации
        while (index > 0) {
            result += tree[index];
            index -= (index & -index);
        }
        return result;
    }

    public int rangeSum(int left, int right) { //сумма на отрезке
        isBuilt();
        checkIndex(left);
        checkIndex(right);
        if (left > right) {
            throw new IllegalArgumentException("Значение левого конца отрезка больше значения правого!");
        }
        return prefixSum(right) - (left == 0 ? 0: prefixSum(left - 1));
    }


    public int getSize() { return size; }

    public int[] getValues() {
        isBuilt();
        int[] out = new int[size];
        for (int i = 0; i < size; ++i) {
            out[i] = (int) values[i];
        }
        return out;
    }

    public int[] getTree() {
        isBuilt();
        int[] out = new int[size + 1];
        for (int i = 1; i <= size; ++i) {
            out[i] = tree[i];
        }
        return out;
    }

}
