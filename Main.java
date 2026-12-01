import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

public class Main{
    Product[] prods = new Product[2000000];
    int count = 0; 


    public Product[] reader(){
        
        try (BufferedReader br = new BufferedReader(new FileReader("data/online_retail.csv"))) {
            String line; //each line read
            br.readLine(); //skip a line due to names
            while ((line = br.readLine()) != null) { // run while the line of file not null
                
                String[] oneRow = parseLine(line); //turn the row into an array of data

                String code = oneRow[1].trim().toUpperCase(); // store code, and make sure its in same format for feasabilty
               
                if (Character.isDigit(code.charAt(0))){ //make sure we're dealing with a product

                    Product p = find(code); // new object with the code created

                    if (p == null){ // if an object with that code is not found...

                        p = new Product (code, oneRow[2].trim(), 0); // add it to the array of products with the data from oneRow, make sure description is trimmed for feasability
                        prods[count] = p; 
                        count++; //incriment should we store a new product
                    } 

                    //p.stock += Integer.parseInt(oneRow[3]);
                }
            }
        } catch (IOException e) {
            System.out.println("Couldn't read file: " + e.getMessage());
}       
    //System.out.println (counter); 

        return prods; 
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

    Product find (String code){

        for (int i = 0; i < count; i++){
            if (prods[i].getCode().equals(code)){
                return prods[i];
            }
        }
        return null; 
    }

    public void menu(){

        System.out.println ("Welcome to the Tuff Warehouse Manager! Please select which data structure you'd like to use!"); 
        System.out.println ("Great choice!"); 
    }


        public static void main (String[] args){
            Main m = new Main(); 
            Product[] p = m.reader(); 

            for (int i = 0; i < p.length; i++){
                System.out.println (p[i].toTable()); 
            }
        }

}



