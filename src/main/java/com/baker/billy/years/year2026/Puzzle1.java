package com.baker.billy.years.year2026;

import com.baker.billy.core.Puzzle;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Puzzle1 extends Puzzle {
    List<Integer> list;
    
    public Puzzle1(int year, int day) {
        super(year, day);
    }
    
    @Override
    protected void task1() {
        Map<Integer, Long> map = Arrays.stream(input)
                .map(Integer::parseInt)
                .collect(Collectors.groupingBy(Function.identity(), (Collectors.counting())));
        
        list = map.entrySet().stream()
                .sorted(Comparator.comparingLong(Map.Entry::getValue))
                .map(Map.Entry::getKey)
                .toList();
        long result = list.stream()
                .skip(list.size() - 3)
                .reduce(1, (v1, v2) -> v1 * v2);
        System.out.println(result);
    }

    @Override
    protected void task2() {
        long result = list.stream()
                .limit(3)
                .reduce(1, (v1, v2) -> v1 * v2);
        System.out.println(result);
    }
}
