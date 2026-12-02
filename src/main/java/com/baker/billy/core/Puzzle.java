package com.baker.billy.core;

import com.baker.billy.ParameterSet;

import javax.swing.JOptionPane;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public abstract class Puzzle {
    public enum Part {
        ONE,
        TWO,
        ALL
    }
    
    protected String[] input;
    protected int year;
    protected int day;

    /**
     * Creates a new puzzle
     *
     * @param year The year
     */
    public Puzzle(int year, int day) {
        this.day = day;
        this.year = year;
        setup();
    }

    /**
     * Polls the initial data from the specified input file
     */
    private void setup() {
        Path path = getPathToYear();
        
        //File file = retrieveDailyPuzzleInput(path);
        path = getPuzzleInput(path);
        
        //generateInputFromFile(file);
        generateProgramInput(path);
    }

    /**
     * Returns the path to the directory for this year, or creates the directory if it doesn't exist
     * 
     * @return the directory to this year
     */
    private Path getPathToYear() {
        String root = "src/main/resources/year/" + year;
        Path rootDirectory = Paths.get(root);

        // program may not have access to the directory, but it exists. Think of something else?
        if(!Files.exists(rootDirectory)) {
            try {
                return Files.createDirectory(rootDirectory);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "There was an error conducting IO operations:\n" + e.getMessage(), "IOException", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        }
        return rootDirectory;
    }

    /**
     * Retrieves the daily input puzzle input file from storage, or over network
     * 
     * @param path The path to the expected file location
     * @return the puzzle input file
     */
    private File retrieveDailyPuzzleInput(Path path) {
        Path inputPath = Paths.get(path.toString() + "/day" + day + ".puz");
        
        if(!Files.exists(inputPath)) {
            System.out.println("Retrieve input file from web");
            try {
                var result = SimpleRequest.sendRequest("https://adventofcode.com/" + year + "/day/" + day + "/input");
                return createInputFile(inputPath, result.body()).toFile();
            } catch(IOException | InterruptedException | URISyntaxException e) {
                JOptionPane.showMessageDialog(null, "Could not create the input file:\n" + e.getMessage(), 
                        "Error Creating Input File", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        }
        return inputPath.toFile();
    }

    /**
     * Returns the path to the puzzle input file
     * 
     * @param path the path the input file should be stored in
     * @return the path to the puzzle input file
     */
    private Path getPuzzleInput(Path path) {
        Path filePath = Paths.get(path.toString() + "/day" + day + ".puz");
        
        if(!Files.exists(filePath)) {
            System.out.println("Retrieve input file from web");
            try {
                var result = SimpleRequest.sendRequest("https://adventofcode.com/" + year + "/day/" + day + "/input");
                return createInputFile(filePath, result.body().trim());
            } catch(IOException | InterruptedException | URISyntaxException e) {
                JOptionPane.showMessageDialog(null, "Could not create the input file:\n" + e.getMessage(),
                        "Error Creating Input File", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        }
        return filePath;
    }

    /**
     * Creates the puzzle input file if it doesn't exist, otherwise return the existing file
     * 
     * @param path the path to the input file
     * @param content the content the file will contain
     * @return the path to the puzzle input
     * @throws IOException If an I/O error occurs
     */
    private Path createInputFile(Path path, String content) throws IOException {
        if(!Files.exists(path)) {
            Files.createFile(path);
            Files.write(path, List.of(content), StandardCharsets.UTF_8);
            return path;
        }
        return path;
    }

    /**
     * Generates the program input from the provided path to the puzzle input
     * 
     * @param path the path to the puzzle input
     */
    private void generateProgramInput(Path path) {
        if(Files.exists(path)) {
            try (var lines = Files.lines(path)){
                input = lines.toArray(String[]::new);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "There was an error conducting IO operations:\n" + e.getMessage(), "IOException", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        }
    }

    /**
     * Does both tasks for the day
     */
    public long doTasks(Part part) {
        System.out.printf("======================== DAY %d ========================\n", day);
        long start = System.nanoTime();
        
        if(part == Part.ONE || part == Part.ALL) {
            System.out.println("---- Task 1 ----");
            task1();
        }
        
        if(part == Part.TWO || part == Part.ALL) {
            System.out.println("\n---- Task 2 ----");
            task2();
        }
        
        long elapsed = System.nanoTime() - start;
        System.out.println();
        System.out.printf("Total task runtime was %fms\n", elapsed / 1_000_000.0);
        return elapsed;
    }

    /**
     * Accomplishes the first task for the day
     */
    protected abstract void task1();

    /**
     * Accomplishes the second task for the day
     */
    protected abstract void task2();

    /**
     * Dynamically gets a new puzzle
     * 
     * @param year the year this puzzle belongs to
     * @param day the day of the puzzle
     * @param className the name of the class to instantiate
     * @return A new puzzle
     */
    public static Puzzle getPuzzle(int year, int day, String className) {
        if(className == null) {
            throw new IllegalArgumentException("Path to input file or class name is null");
        }
        try {
            Class clazz = Class.forName(className);
            Constructor<Puzzle> con = clazz.getConstructor(int.class, int.class);
            return con.newInstance(year, day);
        } catch(ClassNotFoundException e) {
            System.out.println("[WARNING]: Puzzle.java : getPuzzle() : Could not find a puzzle for the specified day " +
                    "and year");
        } catch (NoSuchMethodException | InstantiationException | IllegalAccessException |
                 InvocationTargetException e) {
            System.out.println("[WARNING]: Puzzle.java : getPuzzle() : There was an issue loading the requested puzzle");
        }
        return null;
    }
}
