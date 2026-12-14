package Restaurant_Manager;

public class WaitingList {
    private LinkedDeque<Party> line;

    public WaitingList(){
        line = new LinkedDeque<Party>();
    }

    public void add(Party p){
        if(p.isVIP()){
            line.addFront(p);
        } else{
            line.addRear(p);
        }
    }

    public int size(){
        return line.size();
    }
    public Party get(int i){
        return line.get(i);
    }

    //seats party, parties that don't fit are put back at the rear in the same order, returns the party that was seated
    public Party seatNextFit(Restaurant restaurant){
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
}
