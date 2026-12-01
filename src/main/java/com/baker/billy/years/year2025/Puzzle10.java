package com.baker.billy.years.year2025;

import com.baker.billy.core.Puzzle;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Puzzle10 extends Puzzle {
    /**
     * Creates a new puzzle
     *
     * @param year The year
     */
    public Puzzle10(int year, int day) {
        super(year, day);
    }

    @Override
    protected void task1() {
        long total = 0L;
        String regex = "^\\[([.#]+)\\] ([()\\d, ]+) \\{([\\d,]+)\\}$";
        Pattern pattern = Pattern.compile(regex);
        for(String str : input) {
            Matcher matches = pattern.matcher(str);
            if(!matches.matches()) {
                continue;
            }
            BitSet goal = new BitSet(matches.group(1).length());
            for(int i = 0; i < matches.group(1).length(); i++) {
                if(matches.group(1).charAt(i) == '#') {
                    goal.set(i);
                }
            }
            var options = getButtonOptions(matches.group(2), goal.length());
            BitSet state = new BitSet(goal.length());
            
            
            System.out.println();
        }
        System.out.printf("The fewest button presses required is %d\n", total);
    }

    @Override
    protected void task2() {

    }
    
    public List<BitSet> getButtonOptions(String buttons, int goalLength) {
        List<BitSet> sets = new ArrayList<>();
        
        String regex = "\\(([^)]*)\\)";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(buttons);
        while(matcher.find()) {
            String[] groups = matcher.group(1).split(",");
            BitSet set = new BitSet(goalLength);
            for(String str : groups) {
                set.set(Integer.parseInt(str));
            }
            sets.add(set);
        }
        
        return sets;
    }
}
