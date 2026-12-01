import java.util.ArrayList;

// Shared interface for every index (HashMap, AVL, sorted array, array baseline).
// Main and Benchmark only call these methods, so swapping structures
// means changing one line: ProductIndex index = new HashMapIndex();
//
// "Not found" rule for every implementation:
//   get -> null, delete/updateStock -> false. Nothing throws.
public interface ProductIndex {

    // Add a product. If a product with the same code exists, replace it.
    void insert(Product p);

    // Return the product with this code, or null if there isn't one.
    Product get(String code);

    // Remove the product with this code. Return false if it wasn't there.
    boolean delete(String code);

    // Add delta to the product's stock (negative delta = units sold).
    // Return false if the code isn't there.
    boolean updateStock(String code, int delta);

    // All products with fromCode <= code <= toCode, sorted by code.
    ArrayList<Product> range(String fromCode, String toCode);

    // All products with stock < threshold, sorted by stock, then by code.
    ArrayList<Product> lowStock(int threshold);

    // Number of products stored.
    int size();
}
