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
        
        int side = (int)Math.sqrt(map.size()) - 1;
        
        // Find the corners
        List<Integer> corners = map.entrySet().stream()
                .filter(e -> e.getValue().size() == 2)
                .map(Map.Entry::getKey)
                .toList();
        
        // Get manhattan distances from 2 corners that are adjacent to each other
        var d1 = bfs(map, corners.getFirst());
        int arbitraryAdjacent = corners.stream()
                .filter(i -> d1.get(i) == side)
                .mapToInt(i -> i)
                .limit(2)
                .findAny()
                .orElse(-1);
        var d2 = bfs(map, arbitraryAdjacent);
        
        
        Map<Integer, Point> coords = new HashMap<>();
        map.keySet().forEach(k -> {
            int x = (d1.get(k) - d2.get(k) + side) / 2;
            int y = (d1.get(k) + d2.get(k) - side) / 2;
            
            coords.put(k, new Point(x, y));
        });

        List.of(1, 2, 3, 2026).forEach(id ->
                System.out.println(id + ": " + coords.get(id))
        );
        
        Point p = coords.get(2026);
        System.out.println(
                transform(p, coords.get(1), coords.get(2), coords.get(3), p1, p2, p3)
        );
    }
    
    private Point transform(Point p, Point a, Point b, Point c, Point targetA, Point targetB, Point targetC) {
        double ux = b.x - a.x;
        double uy = b.y - a.y;
        double vx = c.x - a.x;
        double vy = c.y - a.y;
        
        double uX = targetB.x - targetA.x;
        double uY = targetB.y - targetA.y;
        double vX = targetC.x - targetA.x;
        double vY = targetC.y - targetA.y;
        
        double det = ux * vy - vx * uy;
        
        double px = p.x - a.x;
        double py = p.y - a.y;
        
        double alpha = (px * vy - vx * py) / det;
        double beta = (ux * py - px * uy) / det;
        
        int x = (int)Math.round(
                targetA.x + alpha * uX + beta * vX
        );
        
        int y = (int)Math.round(
                targetA.y + alpha * uY + beta * vY
        );
        
        return new Point(x, y);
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
