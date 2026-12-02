import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;
import java.util.Scanner;

public class Main{
    ArrayList<Transaction> rows = new ArrayList<>(); // every product row from the file, grows as needed

    public ArrayList<Transaction> reader(){

        try (BufferedReader br = new BufferedReader(new FileReader("data/online_retail.csv"))) {
            String line; //each line read
            br.readLine(); //skip a line due to names
            while ((line = br.readLine()) != null) { // run while the line of file not null

                String[] oneRow = parseLine(line); //turn the row into an array of data

                String code = oneRow[1].trim().toUpperCase(); // store code, and make sure its in same format for feasabilty

                if (Character.isDigit(code.charAt(0))){ //make sure we're dealing with a product

                    int quantity = Integer.parseInt(oneRow[3].trim());   // Quantity column
                    double price = Double.parseDouble(oneRow[5].trim()); // UnitPrice column

                    Transaction t = new Transaction(oneRow[0].trim(), code, oneRow[2].trim(), quantity, price);
                    rows.add(t); // add to the end of the list
                }
            }
        } catch (IOException e) {
            System.out.println("Couldn't read file: " + e.getMessage());
        }

        return rows;
    }

    //turns every row into one product per stock code, with a synthetic starting stock
    //starting stock = units sold over the year + random buffer (0-200)
    //so after replaying the sales, each product ends up near its buffer
    public ArrayList<Product> buildProducts(ArrayList<Transaction> rows){
        HashMap<String, Product> seen = new HashMap<>(); //code -> product, to spot repeat codes fast
        ArrayList<Product> products = new ArrayList<>(); //result, in the order codes first appear

        //one pass: create each product once, and total up its units sold in the stock field
        for (Transaction t : rows){
            Product p = seen.get(t.getCode());
            if (p == null){ //first time seeing this code
                p = new Product(t.getCode(), t.getDescription(), 0);
                seen.put(t.getCode(), p);
                products.add(p);
            }
            p.setStock(p.getStock() + t.getQuantity()); //positive = sold, negative = returned
        }

        //turn "units sold" into a starting stock
        Random rng = new Random(42); //fixed seed so every run gives the same numbers
        for (Product p : products){
            int sold = Math.max(0, p.getStock()); //more returns than sales counts as 0
            p.setStock(sold + rng.nextInt(201)); //nextInt(201) gives 0 to 200
        }

        return products;
    }

    // Splits one CSV line into its fields.
    // Handles quoted fields: commas inside "..." are part of the field,
    // and "" inside a quoted field means one literal " character.
    public String[] parseLine (String line){
        ArrayList<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++){
            char c = line.charAt(i);

            if (inQuotes){
                if (c == '"'){
                    // "" inside quotes = escaped quote; skip the second one
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"'){
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;   // closing quote
                    }
                } else {
                    current.append(c);      // includes commas inside quotes
                }
            } else {
                if (c == '"'){
                    inQuotes = true;        // opening quote
                } else if (c == ','){
                    fields.add(current.toString());   // end of field
                    current.setLength(0);
                } else {
                    current.append(c);
                }
            }
        }
        fields.add(current.toString());     // last field (no comma after it)

        return fields.toArray(new String[0]);
    }

    //time since start, in milliseconds with 3 decimals (e.g. "0.012 ms")
    public String took(long start){
        double ms = (System.nanoTime() - start) / 1_000_000.0; //nanoTime counts nanoseconds, 1,000,000 ns = 1 ms
        return String.format("%.3f ms", ms);
    }

    //prints how many results there are, then only the first 20, so a big result doesn't flood the screen
    public void printSome(ArrayList<Product> list){
        System.out.println(list.size() + " results:");
        for (int i = 0; i < list.size() && i < 20; i++){
            System.out.println("    " + list.get(i).toTable());
        }
        if (list.size() > 20){
            System.out.println("    ...and " + (list.size() - 20) + " more");
        }
    }

    //asks which structure to use, fills it, then keeps showing the operations menu until the user picks 0
    public void mainMenu(){
        Scanner s = new Scanner (System.in);

        System.out.println ();
        System.out.println ("==================================================");
        System.out.println ("            TUFF WAREHOUSE MANAGER");
        System.out.println ("          by George, Preet and Ansh");
        System.out.println ("==================================================");

        System.out.println ();
        System.out.println ("Which data would you like to use?");
        System.out.println ("  1. Transaction log   (~530,000 invoice lines)");
        System.out.println ("  2. Product log       (~4,000 products)");
        System.out.print ("> ");
        int listChoice = s.nextInt();

        System.out.println ();
        System.out.println ("Which data structure would you like to test?");
        System.out.println ("  1. Hash Map");
        System.out.println ("  2. AVL Tree");
        System.out.println ("  3. Sorted Array");
        System.out.println ("  4. Optimized Approach (Hash Map + AVL Tree)");
        System.out.print ("> ");
        int dataStrChoice = s.nextInt();

        ProductIndex index; //same variable no matter which structure is picked
        switch (dataStrChoice){
            case 1: index = new HashMapIndex(); break;
            case 2: index = new AVLIndex(); break;
            case 3: index = new SortedArrayIndex(); break;
            case 4: index = new OptimizedIndex(); break; //hashmap for lookups + avl for range
            default:
                System.out.println ("Not an option, using Hash Map.");
                index = new HashMapIndex();
        }
        System.out.println ();
        System.out.println ("Great choice! Loading...");

        if (listChoice == 1){
            //transaction log: one entry per invoice line, key = invoice-code (e.g. 536365-85123A)
            //the stock field holds that line's quantity
            //(a few lines repeat the same invoice and code, so the later one replaces the earlier)
            long start = System.nanoTime();
            for (Transaction t : rows){
                index.insert(new Product(t.getInvoiceNo() + "-" + t.getCode(), t.getDescription(), t.getQuantity()));
            }
            System.out.println ("Inserted " + index.size() + " lines in " + took(start));
            System.out.println ("(codes look like 536365-85123A, stock = quantity on that line)");
        } else {
            //product log: fresh products, then replay every sale (rows is the field reader() filled)
            ArrayList<Product> products = buildProducts(rows); //built before the timer, so only inserts are timed
            long start = System.nanoTime();
            for (Product p : products){
                index.insert(p);
            }
            System.out.println ("Inserted " + index.size() + " products in " + took(start));

            start = System.nanoTime();
            for (Transaction t : rows){
                index.updateStock(t.getCode(), -t.getQuantity());
            }
            System.out.println ("Replayed " + rows.size() + " stock updates in " + took(start));
        }

        int option = -1;
        while (option != 0){
            System.out.println ();
            System.out.println ("--------------------- MENU ---------------------");
            System.out.println ("  1. Look up a product");
            System.out.println ("  2. Change stock");
            System.out.println ("  3. Products in a code range");
            System.out.println ("  4. Low stock report");
            System.out.println ("  5. Delete a product");
            System.out.println ("  6. Number of products");
            System.out.println ("  0. Quit");
            System.out.print ("> ");
            option = s.nextInt();
            System.out.println ();

            //each case reads the input first, then times only the index call, so typing isn't counted
            long start;
            switch (option){
                case 1: //get
                    System.out.print("Code: ");
                    String getCode = s.next().toUpperCase(); //codes were stored uppercase
                    start = System.nanoTime();
                    Product found = index.get(getCode);
                    String getTime = took(start);
                    System.out.println(found == null ? "Not found." : found.toTable());
                    System.out.println("Time: " + getTime);
                    break;

                case 2: //updateStock
                    System.out.print("Code: ");
                    String code = s.next().toUpperCase();
                    System.out.print("Amount to add (negative to remove): ");
                    int delta = s.nextInt();
                    start = System.nanoTime();
                    boolean updated = index.updateStock(code, delta);
                    String updateTime = took(start);
                    System.out.println(updated ? index.get(code).toTable() : "Not found.");
                    System.out.println("Time: " + updateTime);
                    break;

                case 3: //range
                    System.out.print("From code: ");
                    String from = s.next().toUpperCase();
                    System.out.print("To code: ");
                    String to = s.next().toUpperCase();
                    start = System.nanoTime();
                    ArrayList<Product> inRange = index.range(from, to);
                    String rangeTime = took(start);
                    printSome(inRange);
                    System.out.println("Time: " + rangeTime);
                    break;

                case 4: //lowStock
                    System.out.print("Show stock below: ");
                    int threshold = s.nextInt();
                    start = System.nanoTime();
                    ArrayList<Product> low = index.lowStock(threshold);
                    String lowTime = took(start);
                    printSome(low);
                    System.out.println("Time: " + lowTime);
                    break;

                case 5: //delete
                    System.out.print("Code: ");
                    String delCode = s.next().toUpperCase();
                    start = System.nanoTime();
                    boolean deleted = index.delete(delCode);
                    String delTime = took(start);
                    System.out.println(deleted ? "Deleted." : "Not found.");
                    System.out.println("Time: " + delTime);
                    break;

                case 6: //size
                    System.out.println(index.size() + " entries");
                    break;

                case 0:
                    System.out.println("Thank you for using our warehouse manager! Bye!");
                    break;

                default:
                    System.out.println("Not an option.");
            }
        }
        s.close();
    }

        public static void main (String[] args){
            Main m = new Main();
            ArrayList<Transaction> rows = m.reader();
            ArrayList<Product> convertToProduct = new ArrayList<>(); // new arrayList to convert all the transactions to products
            ArrayList<Product> products = m.buildProducts(rows);
            System.out.println("Loaded " + rows.size() + " rows, " + products.size() + " products");
            
            
            //swap this one line to test another structure, e.g. new AVLIndex() or new SortedArrayIndex()
            ProductIndex index = new HashMapIndex();

            m.mainMenu(); //interactive menu


          /* // new HashMapIndex();

            //fill the index, then replay every row as a stock movement
            for (Product p : products){
                index.insert(p);
            }

            for (Transaction t : rows){
                index.updateStock(t.getCode(), -t.getQuantity()); //sold 6 -> stock goes down 6, returned 6 -> up 6
            }

            //quick check: every structure must print exactly the same thing here
            System.out.println("size: " + index.size());

            Product found = index.get("85123A");
            System.out.println("get 85123A: " + (found == null ? "not found" : found.toTable()));
            System.out.println("get NOPE: " + index.get("NOPE")); //should print null

            ArrayList<Product> inRange = index.range("22720", "22729");
            System.out.println("range 22720-22729: " + inRange.size() + " products");
            for (Product p : inRange){
                System.out.println("  " + p.toTable());
            }

            ArrayList<Product> low = index.lowStock(5);
            System.out.println("lowStock < 5: " + low.size() + " products, first 5:");
            for (int i = 0; i < 5 && i < low.size(); i++){
                System.out.println("  " + low.get(i).toTable()); 
            }

            System.out.println("delete 85123A: " + index.delete("85123A") + ", again: " + index.delete("85123A") + ", size now: " + index.size());


            for (Transaction t : rows){ //convert the transactions to products for easy use
                convertToProduct.add(new Product(t.getInvoiceNo() + "-" + t.getCode(), t.getDescription(), t.getQuantity()));
                }
            }

            */ 
        }

}





