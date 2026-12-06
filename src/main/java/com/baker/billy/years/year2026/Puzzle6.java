package com.baker.billy.years.year2026;

import com.baker.billy.core.Puzzle;

import java.awt.Point;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Puzzle6 extends Puzzle {
    private Map<Integer, Set<Integer>> map;
    
    public Puzzle6(int year, int day) {
        super(year, day);
        map = new HashMap<>();
    }

    @Override
    protected void task1() {        
        for(String str : input) {
            String[] split = str.split("-");
            int id = Integer.parseInt(split[0]);
            map.putIfAbsent(id, new HashSet<>());
            Arrays.stream(split[1].split(","))
                    .mapToInt(Integer::parseInt)
                    .boxed()
                    .forEach(i -> {
                        map.putIfAbsent(i, new HashSet<>());
                        map.get(i).add(id);
                        map.get(id).add(i);
                    });
        }

        Map<Integer, Set<Integer>> search = new HashMap<>();
        map.keySet().stream()
                .map(i -> i)
                .forEach(i -> {
                    search.put(i, new HashSet<Integer>(map.get(i)));
                });
        
        while(search.size() > 1) {
            List<Integer> remove = search.keySet().stream()
                    .filter(i -> search.get(i).size() < 4)
                    .toList();
            
            remove.forEach(i -> {
                search.get(i).forEach(k -> search.get(k).remove(i));
            });

            remove.forEach(search::remove);
        }

        search.forEach((k,v) -> System.out.println(k));
    }

    @Override
    protected void task2() {
        // Final Reference Points
        Point p1 = new Point(47, 30);
        Point p2 = new Point(29, 59);
        Point p3 = new Point(56, 35);
        
        // Find the corners
        List<Integer> corners = map.entrySet().stream()
                .filter(e -> e.getValue().size() == 2)
                .map(Map.Entry::getKey)
                .toList();
        
        // Get manhattan distances from 2 corners that are adjacent to each other
        var d1 = bfs(map, corners.get(0));
        var d2 = bfs(map, corners.get(1));
        
        
        Map<Integer, Point> coords = new HashMap<>();
        map.keySet().forEach(k -> {
            int x = (d1.get(k) - d2.get(k) + 40) / 2;
            int y = (d1.get(k) + d2.get(k) - 40) / 2;
            
            coords.put(k, new Point(x, y));
        });

        List.of(1, 2, 3, 2026).forEach(id ->
                System.out.println(id + ": " + coords.get(id))
        );
        
        // This formula is based on the chosen adjacent node to the "origin". It would change if a different one was 
        // picked
        int xDiff = p1.x + coords.get(1).x;
        int yDiff = p1.y + coords.get(1).y;
        
        Point p = coords.get(2026);
        System.out.println((xDiff - p.x) + "," + (yDiff - p.y));
    }
    
    private Map<Integer, Integer> bfs(Map<Integer, Set<Integer>> grid, int source) {
        Map<Integer, Integer> distances = new HashMap<>();
        distances.putIfAbsent(source, 0);
        Queue<Integer> q = new ArrayDeque<>();
        q.offer(source);
        
        while (!q.isEmpty()) {
            int current = q.poll();

            map.get(current).stream()
                    .filter(i -> !distances.containsKey(i))
                    .forEach(i -> {
                        int alt = distances.get(current) + 1;
                        distances.put(i, alt);
                        q.offer(i);
                    });
        }
        return distances;
    }
        
}
