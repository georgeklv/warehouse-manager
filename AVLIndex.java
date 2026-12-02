import java.util.ArrayList;

//avl tree index, sorted by stock code
//BSTMap and AVLTreeMap below are ansh's program 1 classes, changed from int keys/values
//to String keys (stock codes) and Product values. print helpers were removed.
//AVLIndex at the bottom wraps the tree, the same way HashMapIndex wraps java.util.HashMap

/*
Changes to original:

Types: int key → String key, and int value → Product value.
Comparisons: == → .equals(), and > → .compareTo(...) > 0, in findNode, find, putNode and eraseNode.
Removed: the print methods, TreeMapStats and Main, because the project doesn't use them.
Added: the AVLIndex class at the bottom, which only passes calls through to the tree.

also added the 3 methods

*/

/*
# Purpose: simple ordered map using a binary search tree (BST) with a linked-structure representation
# keys are stock codes (String), values are Products
*/
class BSTMap
{
    class Node {
        public String key;   //was int
        public Product value; //was int
        public Node left;
        public Node right;
        public Node parent;

        public Node() {
            left = null;
            right = null;
            parent = null;
        }

        public Node(String k, Product v, Node l, Node r, Node p) {
            key = k;
            value = v;
            left = l;
            right = r;
            parent = p;
        }
    }

    // data member: tree root node
    protected Node root;
    // data member: tree size (number of nodes/map entries)
    private int n;

    // (hook) auxiliary node creation utility
    protected Node createNode(String k, Product v, Node l, Node r, Node p) {
        return new Node(k, v, l, r, p);
    }

    /*
      # INPUT: nodes p, c in the BST, and isLeft as a predicate
      # POSTCONDITION: c becomes the left child of p if isLeft is true
      # and the right child otherwise; and p becomes the parent of c
    */
    protected void makeChild(Node p, Node c, boolean isLeft) {
        if (p != null) { 
            if (isLeft) //check which child is c, then make the respective child index of p to be c
                p.left = c;
            else 
                p.right = c;
        }
        if (c != null) 
            c.parent = p; //make the parent node of c be p
    }

    /*
      # INPUT: a node w in the BST
      # OUTPUT: the parent of w, which may be NULL if w is the root of the BST
      # PRECONDITION: the left or right subtree, or both, of w are empty
      # POSTCONDITION: the size of the BST is reduced by 1 after w is properly removed from the BST
    */
    private Node removeNode(Node w) {
        Node z = w.parent;
        // identify child if it exists
        Node x = (w.left == null) ? w.right : w.left;
        makeChild(z, x, (z == null) || (z.left == w));
        if (z == null)
            root = x;
        n--;
        return z;
    }

    /*
      # INPUT: a key k
      # OUTPUT: the last node visited while trying to find a node with key k in the BST
    */
    protected Node findNode(String k) {
        Node w = root;
        Node z = null;
        // while current node is not null and we haven't found the key...
        while ((w != null) && !w.key.equals(k)) { //was w.key != k; strings must use equals
            z = w;
            // check left or right child depending on input
            w = (w.key.compareTo(k) > 0) ? w.left : w.right; //was w.key > k
        }
        return (w == null) ? z : w;
    }

    /*
      # INPUT: a key k
      # OUTPUT: the BST node with key k if in the map; otherwise returns NULL
    */
    public Node find(String k) {
        Node w = findNode(k);
        return ((w != null) && w.key.equals(k)) ? w : null; //was w.key == k
    }

    /*
      # INPUT: a key-value pair k and v
      # OUTPUT: if k is already in the map, the node containing k (with v replacing the old value);
      # otherwise, the new node with key k and value v
    */
    protected Node putNode(String k, Product v) {
        Node w = findNode(k);
        // if key already exists, just update value
        if ((w != null) && w.key.equals(k)) { //was w.key == k
            w.value = v;
            return w;
        }
        // otherwise create new node and make it a child of the last searched node
        Node x = createNode(k, v, null, null, w);
        if (w == null) root = x;
        else makeChild(w, x, w.key.compareTo(k) > 0); //was w.key > k
        n++;
        return x;
    }

    public void put(String k, Product v) {
        putNode(k, v);
    }

    /*
      # INPUT: a key k
      # OUTPUT: the parent of the node actually removed; or, if k is not in the map,
      # the last node visited during the search (NULL if the tree is empty)
    */
    protected Node eraseNode(String k) {
        Node w = findNode(k);

        if (w != null && w.key.equals(k)) //if the node exists and is found in the map (it exists in the tree)
        {
            if (w.right != null && w.left != null) // the node has left and right childs
            {
                // 20-30-40     removing 30
                Node sucessor = successor(w); // the smallest node of the right subtree (the next node that appears in the in-order list) (20-30-40)
                w.key = sucessor.key; // we copy over from the successor node to the current node (20-40-40)
                w.value = sucessor.value;
                w = sucessor;
            }
            w = removeNode(w); // remove the successor node (20-40-X) (20-40)
        }

        return w;
    }

    public void erase(String k) {
        eraseNode(k);
    }

    /*
      # OUTPUT: the youngest right/left ancestor of w (depending on check_left), or NULL
    */
    public Node youngestAncestorType(Node w, boolean check_left) {
        if (w == null) return null;
        Node z = w;
        Node x = z.parent; // make x be the parent of z
        while ((x != null && ((check_left ? x.left : x.right) == z))) { 
            z = x;
            x = x.parent;
        }
        return x;
    }

    /*
      # OUTPUT: the smallest/largest node (depending on check_left) in the subtree rooted at w, or NULL
    */
    public Node youngestDescendantType(Node w, boolean check_left) {
        if (w == null) return null;
        while ((check_left ? w.left : w.right) != null)
            w = check_left ? w.left : w.right;
        return w;
    }

    // OUTPUT: the node with the next key in order after w, or NULL
    public Node successor(Node w) {
        if (w == null) return null;
        // if no right child, then sucessor is an ancestor
        if (w.right == null) return youngestAncestorType(w, true);
        // otherwise the successor must be in right subtree
        return youngestDescendantType(w.right, true);
    }

    // OUTPUT: the node with the previous key in order before w, or NULL
    public Node predecessor(Node w) {
        if (w == null) return null;
        // if no left child, then predecessor is an ancestor
        if (w.left == null) return youngestAncestorType(w, false);
        // otherwise the predecessor must be in left subtree
        return youngestDescendantType(w.left, false);
    }

    // OUTPUT: size of the tree
    public int size() {
        return n;
    }

    // OUTPUT: true if the tree is empty; false otherwise
    public boolean empty() {
        return (root == null);
    }
}

/*
# Purpose: ordered map using an AVL tree, based on the BSTMap class
# NOTE: basic methods (e.g., put, erase, and find), inherited from BSTMap
*/
class AVLTreeMap extends BSTMap {

    public AVLTreeMap() {
        super();
    }

    // AVL Tree Node class (extends BSTMap's embedded Node class)
    class Node extends BSTMap.Node {

        // data member: node height
        private int ht;

        public Node() {
            super();
        }

        public Node(String k, Product v, Node l, Node r, Node p) {
            super(k, v, l, r, p);
            ht = 1 + Math.max((l == null) ? 0 : l.ht, (r == null) ? 0 : r.ht);
        }
    }

    // (hook) auxiliary node creation utility
    protected BSTMap.Node createNode(String k, Product v, BSTMap.Node l, BSTMap.Node r, BSTMap.Node p) {
        return new Node(k, v, (Node) l, (Node) r, (Node) p);
    }

    /*
      # OUTPUT: the tallest child of w, breaking ties based on breakLeft
    */
    private Node tallestChild(Node w, boolean breakLeft) {
        int l_ht = height((Node) w.left);
        int r_ht = height((Node) w.right);
        return ((Node) (((l_ht > r_ht) || ((l_ht == r_ht) && breakLeft)) ? w.left : w.right));
    }

    /*
      # INPUT: a node z in the AVL Tree
      # OUTPUT: the new root of the subtree originally rooted at z after rebalancing
    */
    private Node rebalance(Node z) {
        Node r = z;
        Node y = tallestChild(z, false); // y is the tallest child of z
        boolean yIsLeft = (z.left == y); // is y a left child of z?

        Node x = tallestChild(y, yIsLeft); // x being the tallest child of y
        boolean xIsLeft = (y.left == x); // is x a left child of y?

        if (xIsLeft == yIsLeft)
        {
            // z-y-x in a straight line we just need a single rotation. y becomes the subtree root (right child of right subtree)
            singleRotation(y, z);
            r = y;
        }
        else
        {
            // z-y-x is in a zig-zag so we need double rotation. x becomes the subtree root (left child of right subtree)
            doubleRotation(x, y, z);
            r = x;
        }

        return r;
    }

    /*
      # INPUT: nodes y and z, y is the tallest child of z
      # POSTCONDITION: y takes z's place, z becomes y's child, heights fixed
    */
    protected void singleRotation(Node y, Node z) {
        BSTMap.Node p = z.parent; // to remember where z is
        boolean zIsLeft = (p != null) && (p.left == z); // does z have a parent and was z the left child of it's parent

        if (z.left == y) // if y is a left child, we rotate z to the right
        {
            makeChild(z, y.right, true); // right subtree of y becomes z's left subtree
            makeChild(y, z, false); // z becomes right child of y
        }
        else // if y is the right child, we left rotate z
        {
            makeChild(z, y.left, false); // left subtree of y becomes z's right subtree
            makeChild(y, z, true); // z becomes left child of y
        }
        makeChild(p, y, zIsLeft); // make y the child of the z's old parent

        if (p == null) // if there was no parent
            root = y; // make y the root of the tree

        //since the heights are now change, we fix z's height first and then y's since height is computed from it's children's height
        resetHeight(z); // z being the child node here, it's height is recalculated first
        resetHeight(y); // then y is recaculated with the correct value of z's height
    }

    private void doubleRotation(Node x, Node y, Node z) {
        singleRotation(x, y);
        singleRotation(x, z);
    }

    /*
      # INPUT: a node w
      # POSTCONDITION: every unbalanced ancestor of w is rebalanced; heights fixed
    */
   //walks from w up toward the root, fixing heights and rotating wherever the AVL rule is broken
    private void rebalanceAncestors(Node w) {
        Node x;
        int old_height;
        while (w != null) {
            x = (Node) w.parent;
            old_height = height(w);
            if (balanced(w))
                resetHeight(w);
            else {
                w = rebalance(w); //rotate, w is now at the top of the subtree
                if (x == null)
                    root = w; // update the new root
            }
            w = (old_height == height(w)) ? null : x; //early exit: if this subtree's height didn't change, nothing above it can be affected, so stop
        }
    }

    public Node putNode(String k, Product v) {
        // first put like in a BST
        Node z = (Node) super.putNode(k, v);
        if (z != null) rebalanceAncestors((Node) z.parent);
        return z;
    }

    public Node eraseNode(String k) {
        // first erase like in a BST
        Node z = (Node) super.eraseNode(k);
        rebalanceAncestors(z);
        return z;
    }

    private int height(Node w) {
        return ((w != null) ? w.ht : 0);
    }

    private void resetHeight(Node w) {
        w.ht = Math.max(height((Node) w.left), height((Node) w.right)) + 1;
    }

    private boolean balanced(Node w) {
        return (Math.abs(height((Node) w.left) - height((Node) w.right)) <= 1);
    }
}

//the ProductIndex version: every method passes through to the avl tree above
public class AVLIndex implements ProductIndex {

    private AVLTreeMap tree = new AVLTreeMap(); //key = stock code, value = the Product

    @Override
    public void insert(Product p){
        tree.put(p.getCode(), p); //putNode already replaces the value if the code exists
    }

    @Override
    public Product get(String code){
        BSTMap.Node w = tree.find(code);
        return (w == null) ? null : w.value; //find returns the node, we want its product
    }

    @Override
    public boolean delete(String code){
        if (tree.find(code) == null){ //erase doesn't say if it removed anything, so check first
            return false;
        }
        tree.erase(code);
        return true;
    }

    @Override
    public boolean updateStock(String code, int delta){
        BSTMap.Node w = tree.find(code); //walk down the tree to the node, O(log n)
        if (w == null){
            return false; //code not in the tree
        }
        Product p = w.value;
        p.setStock(p.getStock() + delta); //tree is sorted by code, not stock, so nothing moves
        return true;
    }

    @Override
    public ArrayList<Product> range(String fromCode, String toCode){ //inclusive ranges
        ArrayList<Product> result = new ArrayList<>();
        rangeAux(tree.root, fromCode, toCode, result);
        return result; //already sorted by code, no sort needed
    }

    //in-order traversal (left, parent , right) that skips subtrees that can't hold codes in the range: [from, to]
    //only visits about log n nodes plus the k matches: O(log n + k)
    
    private void rangeAux(BSTMap.Node w, String from, String to, ArrayList<Product> result){
        if (w == null) 
            return;

        //left subtree has smaller codes, only worth visiting if this code is bigger than 'from'
        if (w.key.compareTo(from) > 0){
            rangeAux(w.left, from, to, result);
        }
        //this node: keep it if from <= code <= to
        if (w.key.compareTo(from) >= 0 && w.key.compareTo(to) <= 0){ 
            result.add(w.value);
        }
        //right subtree has bigger codes, only worth visiting if this code is smaller than to
        if (w.key.compareTo(to) < 0){
            rangeAux(w.right, from, to, result);
        }
    }

    @Override
    public ArrayList<Product> lowStock(int threshold){
        ArrayList<Product> result = new ArrayList<>();
        lowStockAux(tree.root, threshold, result);

        //tree is sorted by code, not stock, so sort the matches like HashMapIndex: O(k log k)
        result.sort((a, b) -> {
            if (a.getStock() != b.getStock()) {
                return Integer.compare(a.getStock(), b.getStock());
            }
            return a.getCode().compareTo(b.getCode());
        });
        return result;
    }

    //visits every node in the in-order traversal (stock isn't the sort key, so nothing can be skipped): O(n)
    private void lowStockAux(BSTMap.Node w, int threshold, ArrayList<Product> result){ //threshold is exclusive (>threshold)
        if (w == null) 
            return;
        lowStockAux(w.left, threshold, result); //move to the left subtree
        if (w.value.getStock() < threshold){//check the currect node
            result.add(w.value);
        }
        lowStockAux(w.right, threshold, result); // move to the right subtree
    }

    @Override
    public int size(){
        return tree.size();
    }
}
