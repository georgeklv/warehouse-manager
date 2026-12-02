import java.util.ArrayList;

//preet: array kept sorted by stock code at all times
//get/updateStock/range use binary search; insert/delete shift elements to keep the order
public class SortedArrayIndex implements ProductIndex {

    private Product[] arr = new Product[16]; //starts small, doubles when full
    private int count = 0; //slots in use; arr[0..count-1] is always sorted by code

    //binary search for code in arr[0..count-1]: O(log n)
    //returns its index if found, otherwise -(insertPoint + 1), where insertPoint is where it would go
    //(the +1 keeps "goes at index 0" negative, so it can't be confused with "found at index 0")
    private int search(String code){
        int lo = 0;
        int hi = count - 1;
        while (lo <= hi){
            int mid = (lo + hi) / 2; //middle of the part still being searched
            int cmp = arr[mid].getCode().compareTo(code);
            if (cmp < 0){
                lo = mid + 1; //middle code is smaller, so the answer is in the right half
            } else if (cmp > 0){
                hi = mid - 1; //middle code is bigger, so the answer is in the left half
            } else {
                return mid; //found it
            }
        }
        return -(lo + 1); //not found; lo is where it would go
    }

    @Override
    public void insert(Product p){
        int i = search(p.getCode());
        if (i >= 0){
            arr[i] = p; //code already there, replace it
            return;
        }
        int spot = -(i + 1); //undo the encoding to get the insert point

        if (count == arr.length){ //full: make a new array twice as big and copy everything over
            Product[] bigger = new Product[arr.length * 2];
            System.arraycopy(arr, 0, bigger, 0, count);
            arr = bigger;
        }

        //shift arr[spot..count-1] one place right to open a gap at spot: O(n)
        System.arraycopy(arr, spot, arr, spot + 1, count - spot);
        arr[spot] = p;
        count++;
    }

    @Override
    public Product get(String code){
        int i = search(code);
        return (i >= 0) ? arr[i] : null;
    }

    @Override
    public boolean delete(String code){
        int i = search(code);
        if (i < 0){
            return false; //code not there
        }
        //shift arr[i+1..count-1] one place left to close the gap: O(n)
        System.arraycopy(arr, i + 1, arr, i, count - i - 1);
        count--;
        arr[count] = null; //clear the old last slot
        return true;
    }

    @Override
    public boolean updateStock(String code, int delta){
        int i = search(code);
        if (i < 0){
            return false; //code not there
        }
        arr[i].setStock(arr[i].getStock() + delta); //array is sorted by code, not stock, so nothing moves
        return true;
    }

    @Override
    public ArrayList<Product> range(String fromCode, String toCode){
        ArrayList<Product> result = new ArrayList<>();

        //binary search finds where fromCode is (or would be): O(log n)
        int i = search(fromCode);
        int start = (i >= 0) ? i : -(i + 1);

        //walk right until a code is past toCode: O(k), already sorted by code
        for (int j = start; j < count && arr[j].getCode().compareTo(toCode) <= 0; j++){
            result.add(arr[j]);
        }
        return result;
    }

    @Override
    public ArrayList<Product> lowStock(int threshold){
        ArrayList<Product> result = new ArrayList<>();

        //array is sorted by code, not stock, so check every product: O(n)
        for (int i = 0; i < count; i++){
            if (arr[i].getStock() < threshold){
                result.add(arr[i]);
            }
        }

        //sort the matches by stock, then code, like the other indexes: O(k log k)
        result.sort((a, b) -> {
            if (a.getStock() != b.getStock()) {
                return Integer.compare(a.getStock(), b.getStock());
            }
            return a.getCode().compareTo(b.getCode());
        });
        return result;
    }

    @Override
    public int size(){
        return count;
    }
}
