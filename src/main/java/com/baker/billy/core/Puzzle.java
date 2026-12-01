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
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Optional;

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
        
        File file = retrieveDailyPuzzleInput(path);
        
        generateInputFromFile(file);
    }

    /**
     * Returns the path to the directory for this year, or creates the directory if it doesn't exist
     * 
     * @return the directory to this year
     */
    private Path getPathToYear() {
        String root = "src/main/resources/year/" + year;
        Path rootDirectory = Paths.get(root);

        if(!Files.exists(rootDirectory)) { // Technically this isn't accurate, the program may not have access to the directory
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
                return createInputFile(inputPath, result.body());
            } catch(IOException | InterruptedException | URISyntaxException e) {
                JOptionPane.showMessageDialog(null, "Could not create the input file:\n" + e.getMessage(), 
                        "Error Creating Input File", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        }
        return inputPath.toFile();
    }

    /**
     * Creates the puzzle input file if it doesn't exist, otherwise return the existing file
     * 
     * @param pathToFile the path to the input file
     * @param content the content the file will contain
     * @return the puzzle input file
     * @throws IOException If an I/O error occurs
     */
    private File createInputFile(Path pathToFile, String content) throws IOException {
        if(!Files.exists(pathToFile)) {
            Files.createFile(pathToFile);
            BufferedWriter writer = new BufferedWriter(new FileWriter(pathToFile.toString()));
            writer.write((content.replaceFirst("[\\r\\n]+$", "")));
            writer.flush();
            return pathToFile.toFile();
        }
        return pathToFile.toFile();
    }

    /**
     * Generates the puzzle input from the retrieved file
     * 
     * @param file the puzzle input file
     */
    private void generateInputFromFile(File file) {
        try(BufferedReader rdr = new BufferedReader(new FileReader(file))) {
            ArrayList<String> rawInput = new ArrayList<>();
            String line;

            // Read all input into the initial container
            while((line = rdr.readLine()) != null) {
                rawInput.add(line);
            }

            input = rawInput.toArray(new String[0]);
        } catch(FileNotFoundException e) {
            JOptionPane.showMessageDialog(null, "Could not find the specified file: " + file.getName(),
                    "File Not Found", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        catch (IOException e) {
            JOptionPane.showMessageDialog(null, "There was an error conducting IO operations:\n" + e.getMessage(), "IOException", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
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
        System.out.printf("Total task runtime was %fms\n", elapsed / 1000.0 / 1000.0);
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
