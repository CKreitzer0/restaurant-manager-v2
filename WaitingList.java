package Restaurant_Manager;

public class WaitingList {
    private LinkedDeque<Party> line;
    private LinkedDeque<Party> VIPline;

    public WaitingList(){
        line = new LinkedDeque<Party>();
        VIPline = new LinkedDeque<Party>();
    }

    public void add(Party p){
        if(p.isVIP()){
            VIPline.addRear(p);
        } else{
            line.addRear(p);
        }
    }

    public int size(){
        return line.size() + VIPline.size();
    }
    public int lineSize(){
        return line.size();
    }
    public int VIPlineSize(){
        return VIPline.size();
    }
    public Party get(int i){
        if (i < VIPline.size()){
            return VIPline.get(i);
        }
        return line.get(i - VIPline.size());
    }

    //seats party, parties that don't fit are put back at the rear in the same order, returns the party that was seated
    public Party seatNextFit(Restaurant restaurant){
        Party seated = seatFromLine(VIPline, restaurant);
        if(seated == null){
            seated = seatFromLine(line, restaurant);
        }
        return seated;
    }
    private Party seatFromLine(LinkedDeque<Party> line, Restaurant restaurant){
        Party seated = null;
        int count = line.size();

        for(int i = 0; i < count; i++){
            Party party = line.removeFront();

            if(seated == null){
                Table table = restaurant.seatGroup(party.getSize());
                if(table != null){
                    party.setTableNum(table.getNum());
                    seated = party;
                    continue;
                }
            }
            line.addRear(party);
        }
        return seated;
    }

    public Party removeParty(int index){
        if(index < 0 || index >= size()){
            return null;
        }
        if(index < VIPline.size()){
            return removeFromLine(VIPline, index);
        }
        return removeFromLine(line, index - VIPline.size());
    }

    private Party removeFromLine(LinkedDeque<Party> theLine, int index){
        Party removed = null;
        int count = theLine.size();
        for(int i = 0; i < count; i++){
            Party party = theLine.removeFront();
            if(i == index){
                removed = party;
            } else{
                theLine.addRear(party);
            }
        }
        return removed;
    }
}
