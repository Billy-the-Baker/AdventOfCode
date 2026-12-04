package com.baker.billy.years.year2026;

import com.baker.billy.core.Puzzle;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;

public class Puzzle4 extends Puzzle {
    public Puzzle4(int year, int day) {
        super(year, day);
    }

    @Override
    protected void task1() {
        //long ans = 0L;
        long ans = Arrays.stream(input)
                .mapToLong(this::getSequenceLength)
                .reduce(0L, Long::sum);
        //for(String s : input) {
        //    ans += getSequenceLength(s);
        //}
        System.out.println(ans);
    }

    @Override
    protected void task2() {
        System.out.println(getSequenceLength(String.join("", input)));
    }
    
    private long getSequenceLength(String s) {
        return IntStream.rangeClosed(1, s.length())
                .filter(d -> IntStream.range(0, d)
                        .allMatch(i -> IntStream.iterate(i, j -> j + d)
                                .limit((s.length() - i + d - 1) / d)
                                .mapToObj(s::charAt)
                                .filter(c -> c != '?')
                                .distinct()
                                .limit(2)
                                .count() <= 1
                        )
                )
                //.mapToLong(d -> d)
                .findFirst()
                .orElse(0);
    }
        /**int l = s.length();
        long res = 0L;
        
        for(int d = 1; d <= l; d++) {
            boolean ok = true;
            Map<Integer, Set<Character>> map = new HashMap<>();
            for(int i = 0; i < d; i++) {
                map.put(i, new HashSet<>());
            }
            for(int i = 0; i < l; i++) {
                map.get(i % d).add(s.charAt(i));
            }
            for(Set<Character> set : map.values()) {
                set.remove('?');
                if(set.size() > 1) {
                    ok = false;
                }
            }
            if(ok) {
                res += d;
                break;
            }
        }
        return res;
    }*/
}
