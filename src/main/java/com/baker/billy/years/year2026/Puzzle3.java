package com.baker.billy.years.year2026;

import com.baker.billy.core.Puzzle;

import java.awt.Point;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Puzzle3 extends Puzzle {
    Set<Point> set;
    
    public Puzzle3(int year, int day) {
        super(year, day);
    }

    @Override
    protected void task1() {
        set = IntStream.range(0, input.length)
                .boxed()
                .flatMap(y -> IntStream.range(0, input[y].length())
                        .filter(x -> input[y].charAt(x) == '#')
                        .mapToObj(x -> new Point(x, y)))
                .collect(Collectors.toSet());
        
        long sqr = set.stream()
                .flatMap(p -> IntStream.range(1, input.length)
                        .mapToObj(d -> new Point[] {
                                new Point(p.x + d, p.y),
                                new Point(p.x, p.y + d),
                                new Point(p.x + d, p.y + d)
                        }))
                .filter(points ->
                        set.contains(points[0]) &&
                        set.contains(points[1]) &&
                        set.contains(points[2]))
                .count();
        
        System.out.println(sqr);
    }

    @Override
    protected void task2() {
        long sqr = set.stream()
                .flatMap(p1 -> set.stream()
                        .map(p2 -> new Point[] {p1, p2}))
                .filter(pair -> {
                    Point p1 = pair[0];
                    Point p2 = pair[1];
                    
                    int dx = p2.x - p1.x;
                    int dy = p2.y - p1.y;
                    
                    if(dx < 0 || dy <= 0) {
                        return false;
                    }
                    
                    Point p3 = new Point(p1.x + dy, p1.y - dx);
                    Point p4 = new Point(p2.x + dy, p2.y - dx);
                    
                    return set.contains(p3) && set.contains(p4);
                })
                .count();

        System.out.println(sqr);
    }
}
