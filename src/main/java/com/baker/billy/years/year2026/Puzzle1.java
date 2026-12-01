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
        Map<Integer, Integer> map = Arrays.stream(input)
                .map(Integer::parseInt)
                .collect(Collectors.groupingBy(Function.identity(),
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)));
        
        list = map.entrySet().stream()
                .sorted(Comparator.comparingLong(Map.Entry::getValue))
                .map(Map.Entry::getKey)
                .toList();
        int index = list.size() - 1;
        long result =
                (long) list.get(index) * list.get(index - 1) * list.get(index - 2);
        System.out.println(result);
    }

    @Override
    protected void task2() {
        long result =
                (long) (list.get(0)) * (list.get(1)) * (list.get(2));
        System.out.println(result);
    }
}
