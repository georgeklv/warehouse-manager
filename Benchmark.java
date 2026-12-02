import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Random;

//times every structure on invoice lines (key = invoice-code, e.g. 536365-85123A)
//at 1k, 10k, 100k and 500k items, and prints one table per operation in microseconds per operation
public class Benchmark{

    int[] sizes = {1000, 10000, 100000, 500000};
    String[] names = {"HashMap", "AVL", "SortedArray", "Optimized"};
    String[] ops = {"insert", "get", "range", "lowStock", "delete"};

    //every unique invoice line as a Product, shuffled
    //shuffled because the file is in invoice order, and sorted input would make the sorted array look too fast
    public ArrayList<Product> makeItems(){
        Main m = new Main();
        ArrayList<Transaction> rows = m.reader();

        HashSet<String> seen = new HashSet<>(); //keys already added, to skip the repeated lines
        ArrayList<Product> items = new ArrayList<>();
        for (Transaction t : rows){
            String key = t.getInvoiceNo() + "-" + t.getCode();
            if (seen.add(key)){ //add returns false if the key was already there
                items.add(new Product(key, t.getDescription(), t.getQuantity()));
            }
        }

        Collections.shuffle(items, new Random(42)); //fixed seed, so every run uses the same order
        return items;
    }

    //a new empty structure: 1 hashmap, 2 avl, 3 sorted array, 4 optimized
    public ProductIndex newIndex(int which){
        switch (which){
            case 1: return new HashMapIndex();
            case 2: return new AVLIndex();
            case 3: return new SortedArrayIndex();
            default: return new OptimizedIndex();
        }
    }

    //microseconds per operation since start
    public double perOp(long start, int count){
        return (System.nanoTime() - start) / 1000.0 / count; //nanoTime is in ns, 1000 ns = 1 microsecond
    }

    //one full run of one structure at size n
    //returns microseconds per op for {insert, get, range, lowStock, delete}
    public double[] runOnce(int which, ArrayList<Product> items, int n){
        ProductIndex index = newIndex(which);
        double[] result = new double[5];

        //insert: the first n items
        long start = System.nanoTime();
        for (int i = 0; i < n; i++){
            index.insert(items.get(i));
        }
        result[0] = perOp(start, n);

        //get: 1000 keys that are in the index (items are shuffled, so these are random ones)
        start = System.nanoTime();
        for (int i = 0; i < 1000; i++){
            index.get(items.get(i).getCode());
        }
        result[1] = perOp(start, 1000);

        //range: 100 queries, each lists every line on one invoice (e.g. 536365- to 536365-Z)
        start = System.nanoTime();
        for (int i = 0; i < 100; i++){
            String invoice = items.get(i).getCode().split("-")[0]; //the part before the dash
            index.range(invoice + "-", invoice + "-Z");
        }
        result[2] = perOp(start, 100);

        //lowStock: 10 reports of lines with quantity below 1 (returns and cancellations)
        start = System.nanoTime();
        for (int i = 0; i < 10; i++){
            index.lowStock(1);
        }
        result[3] = perOp(start, 10);

        //delete: 1000 keys that are in the index (last, because it changes the index)
        start = System.nanoTime();
        for (int i = 0; i < 1000; i++){
            index.delete(items.get(i).getCode());
        }
        result[4] = perOp(start, 1000);

        return result;
    }

    //middle value of the 5 trials, so one slow run doesn't skew the result
    public double median(double[] values){
        double[] copy = values.clone(); //sort a copy, not the original
        Arrays.sort(copy);
        return copy[copy.length / 2];
    }

    public static void main(String[] args) {
        Benchmark b = new Benchmark();
        ArrayList<Product> items = b.makeItems();
        System.out.println("Loaded " + items.size() + " unique invoice lines");

        double[][][] results = new double[5][b.sizes.length][4]; //[operation][size][structure]

        for (int s = 0; s < b.sizes.length; s++){
            for (int w = 0; w < 4; w++){
                b.runOnce(w + 1, items, b.sizes[s]); //warm-up run, thrown away (java speeds code up after it runs a while)

                double[][] trials = new double[5][]; //5 timed runs
                for (int t = 0; t < 5; t++){
                    trials[t] = b.runOnce(w + 1, items, b.sizes[s]);
                }

                //median of the 5 trials, for each operation
                for (int op = 0; op < 5; op++){
                    double[] values = new double[5];
                    for (int t = 0; t < 5; t++){
                        values[t] = trials[t][op];
                    }
                    results[op][s][w] = b.median(values);
                }
                System.out.println("  done: " + b.names[w] + " at " + b.sizes[s]); //progress, since 500k takes a while
            }
        }

        //one table per operation, tab separated so it pastes straight into a spreadsheet
        for (int op = 0; op < 5; op++){
            System.out.println();
            System.out.println(b.ops[op] + " (microseconds per operation, median of 5)");
            System.out.println("n\tHashMap\tAVL\tSortedArray\tOptimized");
            for (int s = 0; s < b.sizes.length; s++){
                String line = "" + b.sizes[s];
                for (int w = 0; w < 4; w++){
                    line += "\t" + String.format("%.3f", results[op][s][w]);
                }
                System.out.println(line);
            }
        }
    }
}
