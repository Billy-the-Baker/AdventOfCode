package com.baker.billy.years.year2026;

import com.baker.billy.core.Puzzle;

public class Puzzle8 extends Puzzle {
    public Puzzle8(int year, int day) {
        super(year, day);
    }

    @Override
    protected void task1() {
        String seed = input[0].split(":\\s+")[1];
        int start = Integer.parseInt(
                input[1].split(":\\s+")[1]
        );
        int length = Integer.parseInt(
                input[2].split(":\\s+")[1]
        );
        
        for(int i = 1; seed.length() < start + length; i++) {
            seed = expandPassword(seed, i);
        }
        
        seed = seed.chars()
                .skip(start - 1)
                .limit(length)
                .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
                .toString();
        
        System.out.println(seed);
    }

    @Override
    protected void task2() {
        String seed = input[0].split(":\\s+")[1];
        long start = Integer.parseInt(
                input[1].split(":\\s+")[1]
        );
        start += 100_000_000_000_000L;
        int length = Integer.parseInt(
                input[2].split(":\\s+")[1]
        );
        
        StringBuilder password = new StringBuilder();
        for(long l = start - 1; l < start + length - 1; l++) {
            password.append(getChar(seed, l));
        }

        System.out.println(password);
                
    }
    
    private char getChar(String seed, long l) {
        while(l >= seed.length()) {
            long x = l - seed.length();
            long n = (long)((Math.sqrt(8 * x + 1) + 1) / 2);
            long offset = x - n * (n - 1) / 2;
            l = 2 * n - 2 - offset;
        }
        return seed.charAt((int)l);
    }
    
    private String expandPassword(String seed, long step) {
        String add = seed.chars()
                .skip(step - 1)
                .limit(step)
                .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
                .reverse().toString();
        return seed + add;
    }
}
