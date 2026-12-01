package com.baker.billy.core;

import com.baker.billy.ParameterSet;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PuzzleRunner {
    public static final int ALL_DAYS = -1;
    private static final int MONTH = 12;

    private static final int MIN_YEAR = 2015;
    private static final int CURRENT_YEAR = LocalDate.now().getYear();
    private static final int PIVOT_YEAR = 2025;
    private static final int MIN_DAY = 1;
    private static final int MAX_DAY_NEW = 12;
    private static final int MAX_DAY_OLD = 25;

    private final int year;
    private final int day;
    private final Puzzle.Part part;

    /**
     * Creates a new puzzle runner using the specified parameters
     * 
     * @param set the parameters
     */
    public PuzzleRunner(ParameterSet set) {
        year = set.getDate().getYear();
        day = set.getDate().getDayOfMonth();
        part = set.getPart();
    }

    /**
     * Runs the selected puzzles
     */
    public void run() {
        List<Puzzle> puzzles = generatePuzzleList();
        puzzles.forEach(p -> p.doTasks(part));
    }

    /**
     * Generates the list of puzzles to run
     * 
     * @return the list of puzzles to run
     */
    private List<Puzzle> generatePuzzleList() {
        List<Puzzle> puzzles = new ArrayList<>();
        int daysToRun = 1;
        int startDay = day;
        // Run all days
        if(day == -1) {
            daysToRun = CURRENT_YEAR >= PIVOT_YEAR ? MAX_DAY_NEW : MAX_DAY_OLD;
            startDay = MIN_DAY;
        }
        for(int i = startDay; i < startDay + daysToRun; i++) {
            String className = "com.baker.billy.years.year" + year + ".Puzzle" + i;
            Puzzle puzz = Puzzle.getPuzzle(year, i, className);
            if(puzz != null) {
                puzzles.add(puzz);
            }
        }

        return puzzles;
    }
}
