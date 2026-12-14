package Restaurant_Manager;
//NEW ADDITION
//Binary Search tree of the receipts, ordered by receipt number
public class ReceiptTree {
    private ReceiptNode root;
    private int size;

    public ReceiptTree(){
        root = null;
        size = 0;
    }

    public int size(){
        return size;
    }
    public boolean isEmpty(){
        return size ==0;
    }
    //Insert: smaller numbers left, bigger right
    public void insert(Receipt r){
        root = insert(root,r);
        size++;
    }

    private ReceiptNode insert(ReceiptNode node, Receipt r){
        if(node == null){
            return new ReceiptNode(r);
        }
        if(r.getTotal() < node.data.getTotal()){
            node.left = insert(node.left, r);
        } else{
            node.right = insert(node.right, r);
        }
        return node;
    }

    public Receipt getBiggest(){
        if(root == null){
            return null;
        }
        ReceiptNode current = root;
        while(current.right != null){
            current = current.right;
        }
        return current.data;
    }

    public Receipt getSmallest(){
        if(root==null){
            return null;
        }
        ReceiptNode current = root;
        while(current.left != null){
            current = current.left;
        }
        return current.data;
    }

    public Receipt[] getInRange(double low, double high){
        Receipt[] found = new Receipt[size];
        int count = collect(root, low, high, found, 0);
        Receipt[] result = new Receipt[count];
        for(int i = 0; i < count; i++){
            result[i] = found [i];
        }
        return result;
    }

    private int collect(ReceiptNode node, double low, double high, Receipt[] arr, int index){
        if(node==null){
            return index;
        }
        double total = node.data.getTotal();
        if(low < total){
            index = collect(node.left, low, high, arr, index);
        }
        if(total >= low && total <= high){
            arr[index] = node.data;
            index++;
        }
        if(high >= total){
            index = collect(node.right, low, high, arr, index);
        }
        return index;
    }

    //sum of receipt total
    public double getTotalRevenue(){
        return sum(root);
    }

    private double sum(ReceiptNode node){
        if(node == null){
            return 0;
        }
        return node.data.getTotal() + sum(node.left) + sum(node.right);
    }

    public double getAverage(){
        if(size == 0){
            return 0;
        }
        return getTotalRevenue() / size;
    }

    //height. 0 means tree is empty
    public int getHeight(){
        return height(root);
    }

    private int height(ReceiptNode node){
        if(node == null){
            return 0;
        }
        int left = height(node.left);
        int right = height(node.right);
        if(left > right){
            return left + 1;
        }
        return right + 1;
    }

    //Gives receipts in order
    public Receipt[] toArray(){
        Receipt[] result = new Receipt[size];
        fill(root, result, 0);
        return result;
    }

    //returns next free index in array
    private int fill(ReceiptNode node, Receipt[] arr, int index){
        if(node == null){
            return index;
        }
        index = fill(node.left, arr, index);
        arr[index] = node.data;
        index++;
        return fill(node.right, arr, index);
    }
}
