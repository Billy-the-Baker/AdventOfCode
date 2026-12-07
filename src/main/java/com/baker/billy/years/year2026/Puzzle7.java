package com.baker.billy.years.year2026;

import com.baker.billy.core.Puzzle;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public class Puzzle7 extends Puzzle {
    //private Map<String, Point> map;
    //private Map<String, String> instr;
    private Map<String, Integer> index;
    private int variables;
    private double[][] matrix;
    private int[] pivotRow;
    
    private static final double EPS = 1e-9;
    
    public Puzzle7(int year, int day) {
        super(year, day);
        //map = new HashMap<>();
        //instr = new HashMap<>();
        index =  new HashMap<>();
    }

    @Override
    protected void task1() {
        /** My original solution
        Arrays.stream(input)
                .map(s -> s.split("\\s+"))
                .forEach(s -> {
                    if("at".equals(s[2])) {
                        var pxy = s[3].split(",");
                        Point p = new Point(
                                Integer.parseInt(pxy[0]), Integer.parseInt(pxy[1])
                        );
                        map.put(s[0], p);
                    }
                    if("between".equals(s[2])) {
                        String ins = String.join(",", s[3], s[5]);
                        instr.put(s[0], ins);
                    }
                    if("from".equals(s[3])) {
                        String ins = String.join(",", s[2], s[4]);
                        instr.put(s[0], ins);
                    }
                });*/

        List<String> lines = Arrays.stream(input).toList();

        // Collect every location name.
        Set<String> names = new TreeSet<>();

        for (String line : lines) {
            String[] p = line.split("\\s+");

            names.add(p[0]);

            if (p[2].equals("between")) {
                names.add(p[3]);
                names.add(p[5]);
            } else if (!p[2].equals("at")) {
                names.add(p[4]);
            }
        }

        List<String> locations = new ArrayList<>(names);

        for (int i = 0; i < locations.size(); i++) {
            index.put(locations.get(i), i);
        }

        variables = locations.size();

        // Last two columns hold the X and Y coordinates.
        matrix = new double[lines.size()][variables + 2];

        // Convert each instruction into an equation.
        for (int r = 0; r < lines.size(); r++) {

            String[] p = lines.get(r).split("\\s+");

            int target = index.get(p[0]);

            if (p[2].equals("at")) {

                // A is at x,y
                var num = p[3].split(",");
                matrix[r][target] = 1;
                matrix[r][variables] = Double.parseDouble(num[0]);
                matrix[r][variables + 1] = Double.parseDouble(num[1]);

            } else if (p[2].equals("between")) {

                // A is between B and C
                // 2A - B - C = 0

                matrix[r][target] += 2;
                matrix[r][index.get(p[3])] -= 1;
                matrix[r][index.get(p[5])] -= 1;

            } else {

                // A is dx,dy from B
                // A - B = dx,dy

                matrix[r][target] += 1;
                matrix[r][index.get(p[4])] -= 1;

                var num = p[2].split(",");
                matrix[r][variables] = Double.parseDouble(num[0]);
                matrix[r][variables + 1] = Double.parseDouble(num[1]);
            }
        }

        // Gaussian elimination (reduced row echelon form).
        pivotRow = new int[variables];
        Arrays.fill(pivotRow, -1);

        int row = 0;
        double epsilon = 1e-9;

        for (int col = 0; col < variables && row < matrix.length; col++) {

            // Find the best pivot.
            int best = row;

            for (int r = row + 1; r < matrix.length; r++) {
                if (Math.abs(matrix[r][col]) >
                        Math.abs(matrix[best][col])) {
                    best = r;
                }
            }

            if (Math.abs(matrix[best][col]) < epsilon) {
                continue;
            }

            // Swap rows.
            double[] temp = matrix[row];
            matrix[row] = matrix[best];
            matrix[best] = temp;

            // Make pivot equal to 1.
            double divisor = matrix[row][col];

            for (int c = col; c < variables + 2; c++) {
                matrix[row][c] /= divisor;
            }

            // Eliminate this variable from every other row.
            for (int r = 0; r < matrix.length; r++) {

                if (r == row) continue;

                double factor = matrix[r][col];

                if (Math.abs(factor) < epsilon) continue;

                for (int c = col; c < variables + 2; c++) {
                    matrix[r][c] -= factor * matrix[row][c];
                }
            }

            pivotRow[col] = row;
            row++;
        }

        // Check for contradictory equations.
        for (int r = 0; r < matrix.length; r++) {

            boolean empty = true;

            for (int c = 0; c < variables; c++) {
                if (Math.abs(matrix[r][c]) > epsilon) {
                    empty = false;
                    break;
                }
            }

            if (empty &&
                    (Math.abs(matrix[r][variables]) > epsilon ||
                            Math.abs(matrix[r][variables + 1]) > epsilon)) {
                throw new IllegalStateException("Contradictory instructions!");
            }
        }
        
        System.out.println("SHOVEL: " + getLocation("SHOVEL"));
        //System.out.println(findLocation("SHOVEL"));
    }

    @Override
    protected void task2() {
        System.out.println("X: " + getLocation("X"));
    }
    
    private Point getLocation(String target) {
        int xIndex = index.get(target);
        int xRow = pivotRow[xIndex];

        if (xRow == -1) {
            throw new IllegalStateException("X cannot be uniquely determined.");
        }

        // Make sure X does not depend on any free variables.
        for (int c = 0; c < variables; c++) {

            if (pivotRow[c] == -1 &&
                    Math.abs(matrix[xRow][c]) > EPS) {
                throw new IllegalStateException("X is not uniquely determined.");
            }
        }

        int x = (int)matrix[xRow][variables];
        int y = (int)matrix[xRow][variables + 1];
        
        return new Point(x, y);
    }
    
    /** My original method for solving part 1
     * 
    private Point findLocation(String target) {
        if (map.containsKey(target)) {
            return map.get(target);
        }

        String do = instr.remove(target);
        String[] type = do.split(",");
        if (type.length == 3) {
            // This is a from instruction
            int dx = Integer.parseInt(type[0]);
            int dy = Integer.parseInt(type[1]);

            Point p = findLocation(type[2]);
            map.put(target, new Point(p.x + dx, p.y + dy));
            return map.get(target);
        } else {
            // It's a between instruction (halfway between)
            Point a = findLocation(type[0]);
            Point b = findLocation(type[1]);

            // Should this be a double?
            int cx = (a.x + b.x) / 2;
            int cy = (a.y + b.y) / 2;
            map.put(target, new Point(cx, cy));
            return map.get(target);
        }
    }*/
}
