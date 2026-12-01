// One cleaned row from data/online_retail.csv (only the columns we use).
// Rows are kept in memory so they can be used twice: once to work out each
// product's synthetic starting stock, then again to replay the sales.
public class Transaction {

    private final String invoiceNo;    // e.g. "536365", or "C536379" for a cancellation
    private final String code;         // stock code, e.g. "85123A" (trimmed, upper case)
    private final String description;  // product name as written on this row
    private final int quantity;        // units sold; negative on a cancellation
    private final double unitPrice;    // price per unit in GBP

    public Transaction(String invoiceNo, String code, String description,
                       int quantity, double unitPrice) {
        this.invoiceNo = invoiceNo;
        this.code = code;
        this.description = description;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public String getInvoiceNo() { return invoiceNo; }
    public String getCode() { return code; }
    public String getDescription() { return description; }
    public int getQuantity() { return quantity; }
    public double getUnitPrice() { return unitPrice; }

    // Invoices starting with "C" are cancellations (the units come back into stock).
    public boolean isCancellation() {
        return invoiceNo.startsWith("C");
    }

    // One-line summary for printing, same style as Product.toTable()
    public String toTable() {
        return invoiceNo + " " + code + " " + description + " x" + quantity + " @ " + unitPrice;
    }
}
