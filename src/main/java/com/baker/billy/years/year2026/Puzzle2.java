package com.baker.billy.years.year2026;

import com.baker.billy.core.Puzzle;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Puzzle2 extends Puzzle {
    private final Map<Character, Integer> d;
    private final String points = "roygbv";
    
    public Puzzle2(int year, int day) {
        super(year, day);
        d = new HashMap<>();
        d.put('r', 0);
        d.put('o', 1);
        d.put('y', 2);
        d.put('g', 3);
        d.put('b', 4);
        d.put('v', 5);
    }
    
    @Override
    protected void task1() {
        long total = 0L;
        String instr = "r" + input[0];
        total = IntStream.range(1, instr.length())
                .mapToLong( i -> {
                    int diff = d.get(instr.charAt(i)) - d.get(instr.charAt(i - 1));
                    return diff <= 0 ? Math.min(6 - diff, 6 + diff) : diff;
                })
                .sum();
        
        System.out.println(total);
    }

    @Override
    protected void task2() {
        Map<Integer, Long> freq = input[0].chars()
                .map(points::indexOf)
                .boxed()
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

        long total = freq.getOrDefault(0, 0L) * 6L;
        int prev = 0;
        
        for(int i = 5; i > 0; i--) {
            if(freq.containsKey(i)) {
                int dist = i - prev;
                if(dist < 0) {
                    dist += 6;
                }
                total += dist;
                total += (freq.get(i) - 1) * 6L;
                prev = i;
            }
        }
        System.out.println(total);
    }
}
