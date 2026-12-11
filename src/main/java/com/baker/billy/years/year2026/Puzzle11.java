package com.baker.billy.years.year2026;

import com.baker.billy.core.Puzzle;

import java.util.Arrays;

public class Puzzle11 extends Puzzle {
    public Puzzle11(int year, int day) {
        super(year, day);
    }

    @Override
    protected void task1() {
        long accumulator = 2026L;
        for(String s : input) {
            String[] split = s.split("\\s+=\\s+");
            // Is there an if?
            split = split[1].split("\\s+if\\s+");
            
            if(split.length > 1) {
                
            }
        }
    }

    @Override
    protected void task2() {

    }
}
