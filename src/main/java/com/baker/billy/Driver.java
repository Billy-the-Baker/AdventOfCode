package com.baker.billy;

import com.baker.billy.core.PuzzleRunner;

import java.time.LocalDate;
import java.time.Month;
import java.util.Set;

/**
 * Runs the main program
 */
public class Driver {
    /**
     * Entry-point for the main program
     *
     * @param args the list of command line arguments passed to the program
     */
    public static void main(String[] args) {
        ParameterSet params = ParameterSet.getParameters(args);
        
        PuzzleRunner runner = new PuzzleRunner(params);
        
        runner.run();
    }
}
