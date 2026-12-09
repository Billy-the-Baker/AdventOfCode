package com.baker.billy.years.year2026;

import com.baker.billy.core.Puzzle;

import java.util.Set;

public class Puzzle9 extends Puzzle {
    char[][] grid;

    private static final Set<Character> RIGHT = Set.of('-', '7', 'J', '.');
    private static final Set<Character> TOP = Set.of('|', '7', 'F', '.');
    private static final Set<Character> LEFT = Set.of('-', 'F', 'L', '.');
    private static final Set<Character> BOTTOM = Set.of('|', 'L', 'J', '.');

    public Puzzle9(int year, int day) {
        super(year, day);
    }

    @Override
    protected void task1() {
        grid = new char[input.length][input[0].length()];

        for(int y = 0; y < grid.length; y++){
            for(int x = 0; x < grid[y].length; x++){
                grid[y][x] = input[y].charAt(x);
            }
        }

        int changes = 0;
        int prev = 0;

        for(int y = 0; y < grid.length; y++){
            for(int x = 0; x < grid[y].length; x++){
                if(grid[y][x] != '.') {
                    continue;
                }
                // If 2 neighbors are blocked then apply the appropriate character
                char[] neighbors = {
                        (inRange(x + 1, y) && RIGHT.contains(grid[y][x + 1])) ? grid[y][x + 1] : 0,
                        (inRange(x, y - 1) && TOP.contains(grid[y - 1][x])) ? grid[y - 1][x] : 0,
                        (inRange(x - 1, y) && LEFT.contains(grid[y][x - 1])) ? grid[y][x - 1] : 0,
                        (inRange(x, y + 1) && BOTTOM.contains(grid[y + 1][x])) ? grid[y + 1][x] : 0
                };

                int count = 0;
                for(char c : neighbors){
                    if(c == 0) {
                        count++;
                    }
                }
                if(count == 2) {
                    // There must be two connections for this trace
                }
                // See if there exists two characters that demand a specific connecting character and apply it
            }
        }
    }

    @Override
    protected void task2() {
    }

    private boolean isForced(int x, int y) {
        // a cell is forced when two of its neighbors are blocked or when two of its neighbors demand a specific connector

        // Case 1, two neighbors are blocked. Blocked means out-of-bounds or a connecting piece that does not allow a connection on this side
        char[] neighbors = {
                (inRange(x + 1, y) && RIGHT.contains(grid[y][x + 1])) ? grid[y][x + 1] : 0,
                (inRange(x, y - 1) && TOP.contains(grid[y - 1][x])) ? grid[y - 1][x] : 0,
                (inRange(x - 1, y) && LEFT.contains(grid[y][x - 1])) ? grid[y][x - 1] : 0,
                (inRange(x, y + 1) && BOTTOM.contains(grid[y + 1][x])) ? grid[y + 1][x] : 0
        };

        int count = 0;
        for(char c : neighbors){
            if(c == 0) {
                count++;
            }
        }
        if(count == 2) {
            return true;
        }

        // Case 2, two neighbors demand a specific connection

        return false;
    }

    private boolean inRange(int x, int y) {
        return 0 <= y && y <= grid.length && 0 <= x && x <= grid[y].length;
    }
}