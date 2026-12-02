import java.util.ArrayList;

//optimized approach: keeps a HashMapIndex and an AVLIndex side by side
//each operation goes to whichever structure is best at it
//both hold the same Product objects (not copies), so a stock change in one shows up in the other
public class OptimizedIndex implements ProductIndex {

    private HashMapIndex hash = new HashMapIndex(); //fast exact lookups: get, updateStock
    private AVLIndex tree = new AVLIndex();         //keeps codes in order: range

    @Override
    public void insert(Product p){
        //add to both so they always hold the same products: O(1) + O(log n)
        hash.insert(p);
        tree.insert(p);
    }

    @Override
    public Product get(String code){
        return hash.get(code); //O(1) average
    }

    @Override
    public boolean delete(String code){
        //remove from both; the tree is only touched if the code was actually there
        if (!hash.delete(code)){
            return false;
        }
        tree.delete(code);
        return true;
    }

    @Override
    public boolean updateStock(String code, int delta){
        //only the hashmap needs it: the tree points at the same Product, so it sees the new stock too
        return hash.updateStock(code, delta); //O(1) average
    }

    @Override
    public ArrayList<Product> range(String fromCode, String toCode){
        return tree.range(fromCode, toCode); //O(log n + k), already sorted by code
    }

    @Override
    public ArrayList<Product> lowStock(int threshold){
        //neither structure is sorted by stock, so both would scan everything; the tree was a bit faster in our runs
        return tree.lowStock(threshold);
    }

    @Override
    public int size(){
        return hash.size(); //both always have the same count
    }
}
