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
import java.util.stream.IntStream;

public class Puzzle7 extends Puzzle {
    private Map<String, Point> map;
    private Map<String, String> instr;
    
    public Puzzle7(int year, int day) {
        super(year, day);
        map = new HashMap<>();
        instr = new HashMap<>();
    }

    @Override
    protected void task1() {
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
                });
        
        System.out.println(findLocation("SHOVEL"));
    }

    @Override
    protected void task2() {
        
    }
    
    private Point findLocation(String target) {
        if (map.containsKey(target)) {
            return map.get(target);
        }

        String todo = instr.remove(target);
        String[] type = todo.split(",");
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
    }
}
