package google;

import com.sun.jdi.event.StepEvent;

import java.util.*;

public class FlightConnectionPlanner {
    public static void main(String [] args){
        List<Flight> flights = Arrays.asList(

                new Flight("A", "B", 1, 10),

                new Flight("A", "B", 2, 6),

                new Flight("A", "B", 3, 4),

                new Flight("B", "C", 5, 8),

                new Flight("B", "D", 7, 9),

                new Flight("C", "D", 9, 12)

        );
        FlightConnectionPlanner obj = new FlightConnectionPlanner();
        Map<String, List<Flight>> flightsBySource = buildGraph(flights);
        System.out.println(obj.canReach(flightsBySource, "A", "D"));
    }

    private static Map<String, List<Flight>> buildGraph(List<Flight> flights) {
        Map<String, List<Flight>> flightsBySource = new HashMap<>();
        for ( Flight flight: flights){
            flightsBySource.putIfAbsent(flight.src, new ArrayList<>());
            flightsBySource.get(flight.src).add(flight);
        }
        return flightsBySource;
    }

    private boolean canReach(Map<String, List<Flight>> graph, String src, String dest) {
        // return dfs(graph, src,0, dest);
        return bfs(graph, src, dest);
    }

    private boolean bfs(Map<String, List<Flight>> flightMap, String src, String dest) {
        Queue<Flight> queue = new LinkedList<>();
        queue.offer(new Flight(src, src, 0, 0));
        while ( !queue.isEmpty()){
            Flight currentFlight = queue.poll();
            if ( currentFlight.dest.equals(dest)) return true;
            for ( Flight outgoingFlight: flightMap.getOrDefault(currentFlight.dest, Collections.emptyList()) ){
                if( outgoingFlight.dep >= currentFlight.arr){
                    queue.offer(outgoingFlight);
                }
            }
        }
        return false;
    }

    private boolean bfsImproved(Map<String, List<Flight>> flightMap, String src, String dest) {
        Queue<State> queue = new LinkedList<>();
        queue.offer(new State(src, 0));

        Map<String, Integer> earliestTime = new HashMap<>();
        earliestTime.put(src, 0);


        while ( !queue.isEmpty()){
            State cur = queue.poll();
            if ( cur.city.equals(dest)) return true;

            for ( Flight outgoingFlight: flightMap.getOrDefault(cur.city, Collections.emptyList())){
                if ( outgoingFlight.dep >= cur.time){
                    int bestTime = earliestTime.getOrDefault(outgoingFlight.dest, Integer.MAX_VALUE);
                    if ( bestTime > outgoingFlight.arr){
                        earliestTime.put(outgoingFlight.dest, outgoingFlight.arr);
                        queue.offer(new State(outgoingFlight.dest, outgoingFlight.arr));
                    }
                }
            }
        }
        return false;
    }

    // A -> B by 5 o clock and then B-> D is at 12
    // A -> B start at 9 and reach by 11 and then take flight at 12


    class State{
        String city;
        int time;

        public State(String city, int time, int totalWaitTime) {
            this.city = city;
            this.time = time;
            this.totalWaitTime = totalWaitTime;
        }

        int totalWaitTime;

        public State(String city, int time) {
            this.city = city;
            this.time = time;
        }
    }


    private boolean dfs(Map<String, List<Flight>> flightMap, String airport, int currentTime, String dest) {
        if ( airport.equals(dest)) return true;
        for ( Flight flight: flightMap.getOrDefault(airport, Collections.emptyList())){
            if ( currentTime <= flight.dep ){
                if (dfs(flightMap, flight.dest, flight.arr, dest)) return true;
            }
        }
        return false;
    }

    // A -> B reaching at 10,
    // A -> B reaching B at 4

    // A -> B , B -> A


    static class Flight{
        String src, dest;
        int dep, arr;

        public Flight(String src, String dest, int dep, int arr) {
            this.src = src;
            this.dest = dest;
            this.dep = dep;
            this.arr = arr;
        }
    }


    /*
    public static int[] dijkstra(List<List<Edge>> graph, int source, int totalVertices) {
        int[] distances = new int[totalVertices];
        Arrays.fill(distances, Integer.MAX_VALUE);
        distances[source] = 0;

        PriorityQueue<NodePair> pq = new PriorityQueue<>();
        pq.add(new NodePair(source, 0));

        while (!pq.isEmpty()) {
            NodePair current = pq.poll();
            int u = current.node;

            // Skip processing if we already found a shorter path to this node
            if (current.distance > distances[u]) {
                continue;
            }

            // Explore all neighbors of the current node
            for (Edge edge : graph.get(u)) {
                int v = edge.targetNode;
                int weight = edge.weight;

                // Relaxation step
                if ( distances[u] + weight < distances[v]) {
                    distances[v] = distances[u] + weight;
                    pq.add(new NodePair(v, distances[v]));
                }
            }
        }
        return distances;
    }
     */

    private int minWaitTime(Map<String, List<Flight>> flightMap, String src, String dest) {
        Map<String, Integer> bestWait = new HashMap<>();
        bestWait.put(src, 0);
        PriorityQueue<State> pq = new PriorityQueue<>(Comparator.comparingInt(s-> s.totalWaitTime));
        pq.offer(new State(src, 0, 0));

        while ( !pq.isEmpty()){
            State cur = pq.poll();

            if ( cur.city.equals(dest)) return cur.totalWaitTime;
            if ( cur.totalWaitTime > bestWait.getOrDefault(cur.city, Integer.MAX_VALUE)) continue;

            for(Flight nextFlight: flightMap.getOrDefault(cur.city, Collections.emptyList())){
                if ( nextFlight.dep < cur.time) continue;

                int newTotalWait ;
                int extraWait = ( cur.time == 0) ? 0: nextFlight.dep-cur.time;
                newTotalWait = cur.totalWaitTime+ extraWait;

                if ( newTotalWait < bestWait.getOrDefault(nextFlight.dest, Integer.MAX_VALUE)){
                    bestWait.put(nextFlight.dest, newTotalWait);
                    pq.offer(new State(nextFlight.dest, nextFlight.arr, newTotalWait));
                }
            }
        }
        return Integer.MAX_VALUE;
    }

    // O( E Log V )
}
