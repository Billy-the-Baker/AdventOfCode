package com.baker.billy.years.year2026;

import com.baker.billy.core.Puzzle;

public class Puzzle9 extends Puzzle {
    public Puzzle9(int year, int day) {
        super(year, day);
    }

    @Override
    protected void task1() {
        Grid grid = new Grid(input);
        /**for(int y = 0; y < input.length; y++) {
            for(int x = 0; x < input[y].length(); x++) {
                grid.setByNeighborCount(x, y);
            }
        }*/
        int prev = 0;
        do {
            prev = grid.remainingTraces;
            grid = grid.generate();
        } while(grid.remainingTraces != prev);
        System.out.println(grid);
        System.out.println(grid.timing);
    }

    @Override
    protected void task2() {

    }
    
    private class Grid {
        char[][] grid;
        long timing;
        int remainingTraces;
        
        public Grid(String[] in) {
            grid = new char[in.length][];
            timing = 0L;
            remainingTraces = 0;
            
            for(int y = 0; y < in.length; y++) {
                grid[y] = new char[in[y].length()];
                for(int x = 0; x < in[y].length(); x++) {
                    grid[y][x] = in[y].charAt(x);
                }
            }
        }
        
        public Grid(Grid copy) {
            timing = 0L;
            remainingTraces = 0;
            grid = new char[copy.grid.length][copy.grid[0].length];
            for(int y = 0; y < grid.length; y++) {
                for(int x = 0; x < grid[y].length; x++) {
                    grid[y][x] = copy.grid[y][x];
                }
            }
        }
        
        public char getChar(int x, int y) {
            if(inRange(x, y)) {
                return grid[y][x];
            }
            return 0;
        }
        
        public int getNumNeighborsOfType(int x, int y, char c) {
            if(!inRange(x, y)) {
                return 0;
            }
            
            int count = 0;
            // Checking order right = 1, top = 2, left = 4, bottom = 8
            if(inRange(x + 1, y) && getChar(x + 1, y) != '#') count += 1;
            if(inRange(x, y - 1) && getChar(x, y - 1) != '#') count += 2;
            if(inRange(x - 1, y) && getChar(x - 1, y) != '#') count += 4;
            if(inRange(x, y + 1) && getChar(x, y + 1) != '#') count += 8;
            return count;
        }
        
        public void setByNeighborCount(int x, int y) {
            if(inRange(x, y)) {
                if(getChar(x, y) == '#') {
                    return;
                }
                
                // Get neighboring chars (right, top, left, bottom)
                
                
                
                
                int neighbors = getNumNeighborsOfType(x, y, '.');
                switch(neighbors) {
                    case 3  -> {grid[y][x] = 'L'; timing += 11 * positionFactor(x, y);} // L
                    case 5  -> {grid[y][x] = '-';  timing += 11 * positionFactor(x, y);} // -
                    case 6  -> {grid[y][x] = 'J'; timing += 11 * positionFactor(x, y);} // J
                    case 9  -> {grid[y][x] = 'F'; timing += 11 * positionFactor(x, y);} // F
                    case 10 -> {grid[y][x] = '|'; timing += 11 * positionFactor(x, y);} // |
                    case 12 -> {grid[y][x] = '7'; timing += 11 * positionFactor(x, y);} // 7
                }
            }
        }
        
        public Grid generate() {
            Grid newGrid = new Grid(this);
            /*
                loop through each character
                If there are exactly two eligible neighbors, apply the appropriate link
                An eligible neighbor means it can connect to the piece next to it
                
                F can connect to - or 7 or J on the right and | or L or J on the bottom
                - can connect to F or - or L on the left and 7 or J or - on the right
                J can connect  to F or L or - on the left and F or | or 7 on top
                L can connect  to | or F or 7 on top and - or J or 7 on the right
                | can connect  to | of F or 7 on top and | or L or J on the bottom
                7 can connect  to - or F or L on the left and | or L or J on the bottom
                
                For . connections:
                    right: -, J, 7
                    top: F, |, 7
                    left: -, F, L
                    bottom: J, L, |
                
             */
            return null;
        }
        
        public long positionFactor(int x, int y) {
            return 1 + y + (1000L * x);
        }
        
        public boolean inRange(int x, int y) {
            return 0 <= y && y < grid.length && 0 <= x && x < grid[y].length;
        }
        
        public String toString() {
            StringBuilder sb = new StringBuilder();
            for (char[] chars : grid) {
                for (char character : chars) {
                    sb.append(character).append(' ');
                }
                sb.append("\n");
            }
            return sb.toString();
        }
    }
}
