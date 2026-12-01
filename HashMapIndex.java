import java.util.ArrayList;
import java.util.HashMap;

// ProductIndex backed by java.util.HashMap, keyed by stock code.
// get/insert/delete/updateStock: O(1) average.
// range/lowStock: O(n) scan + sort, since a hash table keeps no order.
public class HashMapIndex implements ProductIndex {

    // key = stock code (e.g. "85123A"), value = the Product with that code
    private HashMap<String, Product> map = new HashMap<>();

    @Override
    public void insert(Product p) {
        // put() overwrites an existing key, so a duplicate code replaces the old product
        map.put(p.getCode(), p);
    }

    @Override
    public Product get(String code) {
        // HashMap.get already returns null for a missing key, matching the interface rule
        return map.get(code);
    }

    @Override
    public boolean delete(String code) {
        // remove() returns the removed product, or null if the code wasn't there
        return map.remove(code) != null;
    }

    @Override
    public boolean updateStock(String code, int delta) {
        Product p = map.get(code);
        if (p == null) {
            return false;               // code not in the index
        }
        // delta < 0 = units sold, delta > 0 = restock/cancellation.
        // Stock may go negative (the dataset has sales with no matching stock)
        p.setStock(p.getStock() + delta);
        return true;
    }

    @Override
    public ArrayList<Product> range(String fromCode, String toCode) {
        ArrayList<Product> result = new ArrayList<>();

        // A hash table keeps no order, so every product must be checked: O(n)
        for (Product p : map.values()) {
            String code = p.getCode();
            // compareTo: < 0 before, 0 equal, > 0 after. Both ends inclusive.
            if (code.compareTo(fromCode) >= 0 && code.compareTo(toCode) <= 0) {
                result.add(p);
            }
        }

        // Sort only the k matches by code: O(k log k) (Java uses TimSort)
        result.sort((a, b) -> a.getCode().compareTo(b.getCode()));
        return result;
    }

    @Override
    public ArrayList<Product> lowStock(int threshold) {

        ArrayList<Product> result = new ArrayList<>();

        for (Product p : map.values()) {
            if (p.getStock() < threshold){
                result.add(p);
            }
        }

        // Sort by stock (lowest first); equal stock falls back to code order
        result.sort((a, b) -> {
            if (a.getStock() != b.getStock()) {
                return Integer.compare(a.getStock(), b.getStock());
            }
            return a.getCode().compareTo(b.getCode());
        });
        return result;
    }

    @Override
    public int size() {
        return map.size(); 
    }
}
