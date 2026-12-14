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
        if(r.getNumber() < node.data.getNumber()){
            node.left = insert(node.left, r);
        } else{
            node.right = insert(node.right, r);
        }
        return node;
    }

    //Search by receipt number
    public Receipt search(int number){
        return search(root, number);
    }

    private Receipt search(ReceiptNode node, int number){
        if(node == null){
            return null;
        }
        if(number == node.data.getNumber()){
            return node.data;
        }
        if (number < node.data.getNumber()){
            return search(node.left, number);
        }
        return search(node.right, number);
    }

    //newest receipt goes right all the way
    public Receipt getNewest(){
        if(root == null){
            return null;
        }
        ReceiptNode current = root;
        while(current.right != null){
            current = current.right;
        }
        return current.data;
    }

    //oldest receipt goes all the way left
    public Receipt getOldest(){
        if(root == null){
            return null;
        }
        ReceiptNode current = root;
        while(current.left != null){
            current = current.left;
        }
        return current.data;
    }

    //biggest
    public Receipt getBiggest(){
        return biggest(root);
    }

    private Receipt biggest(ReceiptNode node){
        if(node==null){
            return null;
        }
        Receipt best = node.data;
        Receipt leftBest = biggest(node.left);
        Receipt rightBest = biggest(node.right);
        if(leftBest != null && leftBest.getTotal() > best.getTotal()){
            best = leftBest;
        }
        if(rightBest != null && rightBest.getTotal() > best.getTotal()){
            best = rightBest;
        }
        return best;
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
