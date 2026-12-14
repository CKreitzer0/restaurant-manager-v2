package Restaurant_Manager;
//Vertices: (0 = entrance), (1 = kitchen), (2-7 = tables)
//Edges: walkways. Weight = distance in steps
//Stored as adjacency matrix: matrix[a][b]
public class FloorGraph {
    public static final int entrance = 0;
    public static final int kitchen = 1;
    private static final int no_edge = 0;

    private int[][] matrix;
    private String[] names;
    private int count;
    private int[] xPos;
    private int[] yPos;

    public FloorGraph(){
        count = 8;
        matrix = new int[count][count];
        names = new String[]{"Entrance","Kitchen","Table 1","Table 2","Table 3","Table 4","Table 5","Table 6"};
        xPos = new int[count];
        yPos = new int[count];
        setUpFloor();
        setUpPositions();
    }

    //basic operations
    public int getNodeCount(){
        return count;
    }

    public int tableNode(int tableNum){
        return tableNum + 1;
    }

    public String getName(int node){
        if(node < 0 || node >= count){
            return null;
        }
        return names[node];
    }

    private boolean valid(int node){
        return node >= 0 && node < count;
    }

    public void addEdge(int a, int b, int weight){
        if(!valid(a) || !valid(b) || a ==b || weight < 1){
            return;
        }
        matrix[a][b] = weight;
        matrix[b][a] = weight;
    }

    public void removeEdge(int a, int b){
        if(!valid(a) || !valid(b)){
            return;
        }
        matrix[a][b] = no_edge;
        matrix[b][a] = no_edge;
    }

    public boolean hasEdge(int a, int b){
        return valid(a) && valid(b) && matrix[a][b] != no_edge;
    }

    public int getWeight(int a, int b){
        if(!valid(a) || !valid(b)){
            return no_edge;
        }
        return matrix[a][b];
    }

    private void setPosition(int node, int x, int y){
        xPos[node] = x;
        yPos[node] = y;
    }

    public int getX(int node){
        if(node < 0 || node >= count){
            return -1;
        }
        return xPos[node];
    }

    public int getY(int node){
        if(node < 0 || node >= count){
            return -1;
        }
        return yPos[node];
    }

    //SETUP
    private void setUpFloor(){
        addEdge(entrance, kitchen, 10);
        addEdge(entrance, tableNode(1),2);
        addEdge(entrance, tableNode(2),4);
        addEdge(tableNode(1), tableNode(2), 2);
        addEdge(tableNode(2), tableNode(3), 2);
        addEdge(tableNode(1), tableNode(4), 3);
        addEdge(tableNode(2), tableNode(5), 3);
        addEdge(tableNode(3), tableNode(5), 3);
        addEdge(tableNode(3), tableNode(6), 4);
        addEdge(tableNode(4), tableNode(5), 2);
        addEdge(tableNode(5), tableNode(6), 2);
        addEdge(tableNode(4), kitchen, 3);
        addEdge(tableNode(5), kitchen, 5);
        addEdge(tableNode(6), kitchen, 4);

    }
    private void setUpPositions(){
        setPosition(entrance, 6, 50);
        setPosition(kitchen, 94, 35);
        setPosition(tableNode(1), 26, 22);
        setPosition(tableNode(2), 26, 78);
        setPosition(tableNode(3), 50, 88);
        setPosition(tableNode(4), 55, 12);
        setPosition(tableNode(5), 55, 50);
        setPosition(tableNode(6), 78, 72);
    }

    //Can you walk from one place to the other?
    public boolean pathExists(int from, int to){
        return shortestPath(from, to) != null;
    }

    //Dijkstra's shortest path
    //use pq (MaxHeapPQ) to give the closest unvisited vertex
    //returns the vertices in order
    public int[] shortestPath(int from, int to){
        if(!valid(from) || !valid(to)){
            return null;
        }
        int[] distance = new int[count];
        int[] previous = new int[count];
        boolean[] done = new boolean[count];
        for(int i = 0; i < count; i++){
            distance[i] = Integer.MAX_VALUE;
            previous[i] = -1;
        }

        MaxHeapPQ<PathEntry> pq = new MaxHeapPQ<PathEntry>();
        distance[from] = 0;
        pq.insert(new PathEntry(from, 0));

        while(!pq.isEmpty()){
            PathEntry closest = pq.removeMax();
            int current = closest.getNode();
            if(done[current]){
                continue;
            }
            done[current] = true;
            if(current == to){
                break;
            }
            for(int next = 0; next < count; next++){
                if(matrix[current][next] != no_edge && !done[next]){
                    int newDistance = distance[current] + matrix[current][next];
                    if(newDistance < distance[next]){
                        distance[next] = newDistance;
                        previous[next] = current;
                        pq.insert(new PathEntry(next, newDistance));
                    }
                }
            }
        }
        if(distance[to] == Integer.MAX_VALUE){
            return null;
        }
        return buildPath(previous,from,to);
    }

    public int pathLength(int[] path){
        if(path == null){
            return -1;
        }
        int total = 0;
        for(int i = 0; i < path.length - 1; i++){
            total = total + matrix[path[i]][path[i+1]];
        }
        return total;
    }

    private int[] buildPath(int[] previous, int from, int to){
        int length = 1;
        int node = to;
        while(node != from){
            node = previous[node];
            length++;
        }
        int[] path = new int[length];
        node = to;
        for(int i = length - 1; i >= 0; i--){
            path[i] = node;
            node = previous[node];
        }
        return path;
    }

    //path as text for UI
    public String pathToString(int[] path){
        if(path == null){
            return "No path";
        }
        String text = "";
        for(int i = 0; i < path.length; i++){
            text = text + names[path[i]];
            if(i < path.length - 1){
                text = text + " > ";
            }
        }
        return text;
    }

}
