package com.baker.billy;

import com.baker.billy.core.Puzzle;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.Year;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class ParameterSet {
    private LocalDate date;
    private Puzzle.Part part;

    /**
     * Creates a new parameter set
     */
    private ParameterSet() {}

    /**
     * Generates a parameter set based on key value pairs from command line arguments
     * 
     * @param args the command line arguments
     * @return the parameter set
     */
    public static ParameterSet getParameters(String[] args) {
        ParameterSet ps = new ParameterSet();
        
        // Default to today and all parts
        if(args.length < 2) {
            ps.date = LocalDate.now();
            ps.part = Puzzle.Part.ALL;
            return ps;
        }
        
        // Parameters should be key-value. Ignore any non-pairs
        int length = args.length % 2 == 0 ? args.length : args.length - 1;
        
        // Only accept these three parameters
        Map<String, String> raw = new ConcurrentHashMap<>();
        raw.put("-year", String.valueOf(LocalDate.now().getYear()));
        raw.put("-day", String.valueOf(LocalDate.now().getDayOfMonth()));
        raw.put("-part", "ALL");
        
        for(int i = 0; i < args.length; i += 2) {
            if(raw.containsKey(args[i])) {
                raw.put(args[i], args[i + 1]);
            }
        }
        
        Optional<LocalDate> optDate = getDateFromRaw(Integer.parseInt(raw.get("-year")),
                Integer.parseInt(raw.get("-day")));
        
        Optional<Puzzle.Part> optPart = getPartFromRaw(raw.get("-part"));
        
        ps.date = optDate.orElse(LocalDate.now());
        ps.part = optPart.orElse(Puzzle.Part.ALL);
        
        return ps;
    }

    /**
     * Returns the date parameter
     * 
     * @return the date parameter
     */
    public LocalDate getDate() {
        return date;
    }

    /**
     * Returns the part parameter
     * 
     * @return the part parameter
     */
    public Puzzle.Part getPart() {
        return part;
    }

    /**
     * Returns an optional container holding a parsed date from the specified year and day, or an empty optional instead
     * 
     * @param year the year
     * @param day the day
     * @return an optional containing a date, or empty
     */
    private static Optional<LocalDate> getDateFromRaw(int year, int day) {
        int beginJulianDay = (Year.isLeap(year) ? 335 : 334);
        try {
            return Optional.of(LocalDate.ofYearDay(year, beginJulianDay + day));
        } catch(DateTimeException e) {
            return Optional.empty();
        }
    }

    /**
     * Returns an optional containing a parsed part, or an empty optional instead
     * 
     * @param part the part
     * @return an optional containing a part, or empty
     */
    private static Optional<Puzzle.Part> getPartFromRaw(String part) {
        try {
            return Optional.of(Puzzle.Part.valueOf(part));
        } catch(IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
