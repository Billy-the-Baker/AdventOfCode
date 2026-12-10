package com.baker.billy.years.year2026;

import com.baker.billy.core.Puzzle;

import java.util.Map;
import java.util.Set;

public class Puzzle9 extends Puzzle {
    char[][] grid;

    private static final Set<Character> RIGHT = Set.of('-', '7', 'J');
    private static final Set<Character> TOP = Set.of('|', '7', 'F');
    private static final Set<Character> LEFT = Set.of('-', 'F', 'L');
    private static final Set<Character> BOTTOM = Set.of('|', 'L', 'J');
    
    private static final Map<Integer, Character> SYMBOLS = Map.of(
            3, 'L', 5, '-', 6, 'J', 9, 'F', 10, '|', 12, '7'
    );
    
    private static final Map<Character, Long> WEIGHTS = Map.of(
            '|', 2L, '-', 3L, 'F', 5L, '7', 7L, 'L', 11L, 'J', 13L
    );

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
        int prev = -1;
        long totalTime = 0L;

        while(changes != prev) {
            prev = changes;
            changes = 0;
            for (int y = 0; y < grid.length; y++) {
                for (int x = 0; x < grid[y].length; x++) {
                    if (grid[y][x] != '.') {
                        continue;
                    }
                    // If 2 neighbors are blocked then apply the appropriate character
                    char[] neighbors = {
                            inRange(x + 1, y) &&
                                    (RIGHT.contains(grid[y][x + 1]) ||
                                    grid[y][x + 1] == '.') ? grid[y][x + 1] : 0,
                            inRange(x, y - 1) &&
                                    (TOP.contains(grid[y - 1][x]) ||
                                    grid[y - 1][x] == '.') ? grid[y - 1][x] : 0,
                            inRange(x - 1, y) &&
                                    (LEFT.contains(grid[y][x - 1]) ||
                                    grid[y][x - 1] == '.') ? grid[y][x - 1] : 0,
                            inRange(x, y + 1) &&
                                    (BOTTOM.contains(grid[y + 1][x]) ||
                                    grid[y + 1][x] == '.') ? grid[y + 1][x] : 0
                    };

                    // Count the number of closed spaces or good connectors
                    int[] counts = {0, 0, 0};
                    // Right
                    if (neighbors[0] == 0) {
                        counts[0]++;
                    } else if (RIGHT.contains(neighbors[0])) {
                        counts[1] += 1;
                    } else if(neighbors[0] == '.') {
                        counts[2] += 1;
                    }
                    // Top
                    if (neighbors[1] == 0) {
                        counts[0]++;
                    } else if (TOP.contains(neighbors[1])) {
                        counts[1] += 2;
                    }  else if(neighbors[1] == '.') {
                        counts[2] += 2;
                    }
                    // Left
                    if (neighbors[2] == 0) {
                        counts[0]++;
                    } else if (LEFT.contains(neighbors[2])) {
                        counts[1] += 4;
                    } else if(neighbors[2] == '.') {
                        counts[2] += 4;
                    }
                    // Bottom
                    if (neighbors[3] == 0) {
                        counts[0]++;
                    } else if (BOTTOM.contains(neighbors[3])) {
                        counts[1] += 8;
                    } else if(neighbors[3] == '.') {
                        counts[2] += 8;
                    }

                    // If 2 closed spaces, assign the character using the code in counts[1]
                    // Otherwise do nothing
                    if (counts[0] == 2 || SYMBOLS.containsKey(counts[1]) || SYMBOLS.containsKey(counts[1] + counts[2])) {
                        changes++;
                        if(SYMBOLS.containsKey(counts[1])) {
                            grid[y][x] = SYMBOLS.get(counts[1]);
                        } else if(SYMBOLS.containsKey(counts[1] + counts[2])) {
                            grid[y][x] = SYMBOLS.get(counts[1] + counts[2]);
                        } else if(SYMBOLS.containsKey(counts[2])) {
                            grid[y][x] = SYMBOLS.get(counts[2]);
                        }
                    }
                }
            }
        }
        
        for(int y = 0; y < grid.length; y++) {
            for(int x = 0; x < grid[y].length; x++) {
                if(WEIGHTS.containsKey(grid[y][x])) {
                    totalTime += getPositionFactor(
                            WEIGHTS.get(grid[y][x]),
                            x, y
                    );
                }
            }
        }
        
        System.out.println(totalTime);
    }

    @Override
    protected void task2() {
    }

    private boolean inRange(int x, int y) {
        return 0 <= y && y < grid.length && 0 <= x && x < grid[y].length;
    }
    
    private long getPositionFactor(long base, long x, long y) {
        return base * (1 + y + (1000 * x));
    }
}