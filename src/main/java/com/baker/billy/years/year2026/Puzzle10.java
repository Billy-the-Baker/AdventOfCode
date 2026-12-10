package com.baker.billy.years.year2026;

import com.baker.billy.core.Puzzle;

import java.awt.Point;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

public class Puzzle10 extends Puzzle {
    
    public Puzzle10(int year, int day) {
        super(year, day);
    }

    @Override
    protected void task1() {
        List<Region> regions = new ArrayList<>();
        int line = 0;
        while(line < input.length) {
            regions.add(
                    new Region(Arrays.stream(input)
                            .skip(line)
                            .takeWhile(s -> !s.isBlank())
                            .toArray(String[]::new))
                    );
            line += regions.getLast().grid.length + 1;
        }
        
        long total = 1L;
        for(Region r : regions) {
            RegionSearch search = new RegionSearch(r);
            long tot = search.search();
            total *= tot;
        }
        System.out.println(total);
    }

    @Override
    protected void task2() {

    }
    
    private class Region {
        List<Point> robots;
        List<Point> shelters;
        long[] scores;
        
        char[][] grid;
        
        public Region(String[] region) {
            grid = new char[region.length][region[0].length()];
            robots = new ArrayList<>();
            shelters = new ArrayList<>();
            
            
            for(int y = 0; y < grid.length; y++) {
                for(int x = 0; x < grid[y].length; x++) {
                    char c = region[y].charAt(x);
                    grid[y][x] = c;
                    // Robot
                    if(c == '@') {
                        robots.add(new Point(x, y));
                    }
                    // Shelter
                    if(c == 'S') {
                        shelters.add(new Point(x, y));
                    }
                }
            }
            scores = new long[robots.size()];
        }
        
        public boolean isWalkable(int x, int y) {
            return grid[y][x] != '#';
        }
        
        public boolean inRegion(int x, int y) {
            return 0 <= y && y < grid.length && 0 <= x && x < grid[y].length;
        }
        
        public String toString() {
            StringBuilder str = new StringBuilder();
            for(char[] chars : grid) {
                for(char c : chars) {
                    str.append(c).append(' ');
                }
                str.append("\n");
            }
            return str.toString();
        }
    }
    
    private class RegionSearch {
        Region r;
        
        Map<Point, Point> from;
        Map<Point, Long> cost;
        Map<Point, List<Point>> neighbors;
        
        public RegionSearch(Region r) {
            this.r = r;
            from = new HashMap<>();
            cost = new HashMap<>();
            neighbors = new HashMap<>();
        }
        
        public long search() {
            long total = 0L;
            for(Point p : r.robots) {
                dijkstra(p);
            }
            
            for(Point s : r.shelters) {
                total += cost.get(s);
            }
            return total;
        }
        
        public void dijkstra(Point p) {
            Queue<Point> q = new ArrayDeque<>();
            
            for(int y = 0; y < r.grid.length; y++) {
                for(int x = 0; x < r.grid[y].length; x++) {
                    if(r.isWalkable(x, y)) {
                        Point p1 = new Point(x, y);
                        cost.putIfAbsent(p1, Long.MAX_VALUE);
                        from.putIfAbsent(p1, null);
                        neighbors.put(p1, new ArrayList<>());
                        Point n = new Point(x, y - 1);
                        if(r.inRegion(n.x, n.y) && r.isWalkable(n.x, n.y)) {
                            neighbors.get(p1).add(n);
                        }
                        n = new Point(x, y + 1);
                        if(r.inRegion(n.x, n.y) && r.isWalkable(n.x, n.y)) {
                            neighbors.get(p1).add(n);
                        }
                        n = new Point(x + 1, y);
                        if(r.inRegion(n.x, n.y) && r.isWalkable(n.x, n.y)) {
                            neighbors.get(p1).add(n);
                        }
                        n = new Point(x - 1, y);
                        if(r.inRegion(n.x, n.y) && r.isWalkable(n.x, n.y)) {
                            neighbors.get(p1).add(n);
                        }
                    }
                }
            }

            cost.put(p, 0L);
            q.offer(p);
            
            while(!q.isEmpty()) {
                Point current = q.poll();
                
                for(Point n : neighbors.get(current)) {
                    long alt = cost.get(current) + 1;
                    if(alt < cost.get(n)) {
                        cost.put(n, alt);
                        from.put(n, current);
                        q.offer(n);
                    }
                }
            }
        }
    }
}
