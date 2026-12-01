public class Product{

    String code; 
    String description; 
    int stock; 
    Product (String code, String description, int stock){
        this.code = code; 
        this.description = description; 
        this.stock = stock; 
    }

    Product(){}

    public String getCode(){return code; }
    public String getDescription(){return description; }
    public int getStock(){ return stock; }

    // No setCode: code is the index key. Changing it after insert would
    // leave the product in the wrong bucket / tree node / array slot.
    public void setDescription(String description){ this.description = description; }
    public void setStock(int stock){ this.stock = stock; }
    
    String toTable (){ return ("StockCode: " + code + ", " + "Description: " + description + ", Stock: " + stock); }


    
}