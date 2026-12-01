package com.baker.billy.years.year2025;

import com.baker.billy.core.Puzzle;

import java.awt.Point;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.TreeSet;

public class Puzzle9 extends Puzzle {
    private List<Point> points;
    private Set<Integer> xs;
    private Set<Integer> ys;
    
    /**
     * Creates a new puzzle
     *
     * @param year The year
     */
    public Puzzle9(int year, int day) {
        super(year, day);
        points = new ArrayList<>();
        xs = new TreeSet<>();
        ys = new TreeSet<>();
    }

    @Override
    protected void task1() {
        for(String str : input) {
            String[] pts = str.split(",");
            Point p = new Point(
                    Integer.parseInt(pts[0]),
                    Integer.parseInt(pts[1])
            );
            points.add(p);
            xs.add(p.x);
            ys.add(p.y);
        }
        
        long max = Long.MIN_VALUE;
        for(int i = 0; i < points.size(); i++) {
            Point p1 = points.get(i);
            for(int j = i + 1; j < points.size(); j++) {
                Point p2 = points.get(j);
                long area = (long)(Math.abs(p1.x - p2.x) + 1) * (Math.abs(p1.y - p2.y) + 1);
                
                max = Math.max(max, area);
            }
        }
        System.out.printf("The maximum area you can attain is %d\n", max);
    }

    @Override
    protected void task2() {
        var xInd = xs.stream().toList();
        var yInd = ys.stream().toList();
        
        int rows = xs.size() * 2 - 1;
        int cols = ys.size() * 2 - 1;
        int[][] grid = new int[rows][cols];
        
        int n = points.size();
        for(int i = 0; i < n; i++) {
            Point p1 = points.get(i);
            Point p2 = points.get((i + 1) % n);
            
            int cx1 = xInd.indexOf(p1.x) * 2;
            int cx2 = xInd.indexOf(p2.x) * 2;
            int cy1 = yInd.indexOf(p1.y) * 2;
            int cy2 = yInd.indexOf(p2.y) * 2;
            
            int minCx = Math.min(cx1, cx2);
            int maxCx = Math.max(cx1, cx2);
            int minCy = Math.min(cy1, cy2);
            int maxCy = Math.max(cy1, cy2);
            
            for(int cx = minCx; cx <= maxCx; cx++) {
                for(int cy = minCy; cy <= maxCy; cy++) {
                    grid[cx][cy] = 1;
                }
            }
        }
        
        Set<Point> outside = new HashSet<>();
        Point p = new Point(-1, -1);
        Queue<Point> q = new ArrayDeque<>();
        q.offer(p);
        outside.add(p);
        
        while(!q.isEmpty()) {
            p = q.poll();
            Point[] neighbors = {new Point(p.x - 1, p.y), 
                    new Point(p.x + 1, p.y), 
                    new Point(p.x, p.y - 1), 
                    new Point(p.x, p.y + 1)};
            for(Point nei : neighbors) {
                if(nei.x < -1 || nei.y < -1 || nei.x > grid.length || nei.y > grid[0].length) {
                    continue;
                }
                if(nei.x >= 0 && nei.x < grid.length && nei.y >= 0 && nei.y < grid[0].length && grid[nei.x][nei.y] == 1) {
                    continue;
                }
                if(outside.contains(nei)) {
                    continue;
                }
                outside.add(nei);
                q.offer(nei);
            }
        }
        
        for(int x = 0; x < grid.length; x++) {
            for(int y = 0; y < grid[0].length; y++) {
                if(!outside.contains(new Point(x, y))) {
                    grid[x][y] = 1;
                }
            }
        }
        
        int[][] psa = new int[grid.length][grid[0].length];
        
        for(int x = 0; x < psa.length; x++) {
            for(int y = 0; y < psa[0].length; y++) {
                int left = x > 0 ? psa[x - 1][y] : 0;
                int top = y > 0 ? psa[x][y - 1] : 0;
                int topLeft = (x > 0 && y > 0) ? psa[x - 1][y - 1] : 0;
                psa[x][y] = left + top - topLeft + grid[x][y];
            }
        }
        
        List<Long> areas = new ArrayList<>();
        for(int i = 0; i < points.size(); i++) {
            Point p1 = points.get(i);
            for(int j = 0; j < points.size(); j++) {
                Point p2 = points.get(j);
                if(valid(psa, p1.x, p1.y, p2.x, p2.y, xInd, yInd)) {
                    long area = (long)(Math.abs(p1.x - p2.x) + 1) * (Math.abs(p1.y - p2.y) + 1);
                    areas.add(area);
                }
            }
        }
        System.out.printf("The max area is %d\n", areas.stream().max(Long::compare).orElse(-1L));
    }
    
    private boolean valid(int[][] psa, int x1, int y1, int x2, int y2, List<Integer> xs, List<Integer> ys) {
        int cx1 = xs.indexOf(x1) * 2;
        int cy1 = ys.indexOf(y1) * 2;
        int cx2 = xs.indexOf(x2) * 2;
        int cy2 = ys.indexOf(y2) * 2;
        int left = cx1 > 0 ? psa[cx1 - 1][cy2] : 0;
        int top = cy1 > 0 ? psa[cx2][cy1 - 1] : 0;
        int topLeft = (cx1 > 0 && cy1 > 0) ? psa[cx1 - 1][cy1 - 1] : 0;
        int count = psa[cx2][cy2] - left - top + topLeft;
        return count == (cx2 - cx1 + 1) * (cy2 - cy1 + 1);
    }
    
    private void printGrid(int[][] grid) {
        for(int row = 0; row < grid.length; row++) {
            for(int col = 0; col < grid[row].length; col++) {
                System.out.print(grid[row][col] + "\t");
            }
            System.out.println();
        }
        System.out.println();
    }
}
