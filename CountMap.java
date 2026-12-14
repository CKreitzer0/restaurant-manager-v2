package Restaurant_Manager;
//NEW ADDITION

//hash table: dish name -> CountEntry. Using chaining so that each bucket is a LinkedDeque
//so two names that hash to the same spot share a chain.
public class CountMap {
    private static final int TABLE_SIZE = 11;

    private LinkedDeque<CountEntry>[] buckets;
    private int size;   //numer of names in a bucket

    @SuppressWarnings("unchecked")
    public CountMap(){
        buckets = new LinkedDeque[TABLE_SIZE];
        for(int i = 0; i < TABLE_SIZE; i++){
            buckets[i] = new LinkedDeque<CountEntry>();
        }
        size = 0;
    }
//HASH FUNCTION - add up the characters and take the %
    private int hash(String name){
        int sum = 0;
        for( int i = 0; i < name.length(); i++){
            sum = sum + name.charAt(i);
        }
        return sum % TABLE_SIZE;
    }
//look for the name in the chain
    private CountEntry find(String name){
        LinkedDeque<CountEntry> chain = buckets[hash(name)];
        for (int i = 0; i < chain.size(); i++){
            CountEntry e = chain.get(i);
            if (e.getName().equals(name)){
                return e;
            }
        }
        return null;
    }
    //add to a name's totals
    public void add(String name, int quantity, double money){
        CountEntry e = find(name);
        if (e == null){
            e = new CountEntry(name);
            buckets[hash(name)].addRear(e);
            size++;
        }
        e.add(quantity,money);
    }

    public int getCount(String name){
        CountEntry e = find(name);
        if(e == null){
            return 0;
        }
        return e.getCount();
    }

    public double getRevenue(String name){
        CountEntry e = find(name);
        if(e == null){
            return 0;
        }
        return e.getRevenue();
    }

    public int size(){
        return size;
    }

    public int getTableSize(){
        return TABLE_SIZE;
    }
//all entries in one array
    public CountEntry[] getEntries(){
        CountEntry[] all = new CountEntry[size];
        int k = 0;
        for(int b = 0; b < TABLE_SIZE; b++){
            for(int i = 0; i < buckets[b].size(); i++){
                all[k] = buckets[b].get(i);
                k++;
            }
        }
        return all;
    }

    public int getChainLength(int bucket){
        return buckets[bucket].size();
    }

    public CountEntry getChainEntry(int bucket, int index){
        return buckets[bucket].get(index);
    }

    public int getLongestChain(){
        int longest = 0;
        for(int b = 0; b < TABLE_SIZE; b++){
            if(buckets[b].size() > longest){
                longest = buckets[b].size();
            }
        }
        return longest;
    }
//load factor = entries / buckets
    public double getLoadFactor(){
        return (double) size / TABLE_SIZE;
    }
}
