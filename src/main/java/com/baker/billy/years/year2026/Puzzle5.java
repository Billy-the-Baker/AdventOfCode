package com.baker.billy.years.year2026;

import com.baker.billy.core.Puzzle;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Puzzle5 extends Puzzle {
    Set<String> buttons;
    List<Node> nodes;
    
    public Puzzle5(int year, int day) {
        super(year, day);
        buttons = new HashSet<>();
        nodes = new ArrayList<>();
    }

    @Override
    protected void task1() {
        Pattern pattern = Pattern.compile("\\[((([/*])\\d)|(\\d)|\\d|[a-z]+|(\\d->\\d))]");
        Matcher matcher = pattern.matcher(input[0]);
        
        matcher.results()
                .map(MatchResult::group)
                .map(s -> s.replace("[", "").replace("]", ""))
                .forEach(s -> {
                        buttons.add(s);
                        nodes.add(new Node(0L, s));
                });
        
        buttons.forEach(second -> 
                nodes.forEach(n ->
                        n.addNeighbor(new Node(n.value, second))
                )
        );
        
        buttons.forEach(third ->
                nodes.forEach(n1 -> 
                        n1.neighbors.forEach(n2 -> 
                                n2.addNeighbor(new Node(n2.value, third))
                        )
                )
        );
        
        Set<Long> found = new HashSet<>();
        Queue<Node> q = new ArrayDeque<>(nodes);
        
        while(!q.isEmpty()) {
            Node n = q.poll();
            long val = execute(n.value, n.operator);
            found.add(val);
            n.neighbors.forEach(neighbor -> {
                    neighbor.value = val;
                    q.offer(neighbor);
                    }
            );
        }
        
        System.out.println(found.stream()
                .mapToLong(l -> l)
                .sum());
    }

    @Override
    protected void task2() {
        nodes = buttons.stream()
                .map(b -> new Node(0L, b))
                .toList();

        Set<Long> found = new HashSet<>();
        Queue<Node> q = new ArrayDeque<>(nodes);

        while(!q.isEmpty()) {
            Node n = q.poll();
            long val = execute(n.value, n.operator);
            if(val < 10_000 && found.add(val)) {
                buttons.forEach(b -> q.offer(new Node(val, b)));
            }
        }

        System.out.println(found.stream()
                .mapToLong(l -> l)
                .sum());
    }
    
    private long execute(long value, String button) {
        // Division
        if(button.startsWith("/")) {
            return value / (button.charAt(1) - 48);
        }
        // Multiplication
        if(button.startsWith("*")) {
            return value * (button.charAt(1) - 48);
        }
        // Delete
        if("bksp".equals(button)) {
            if((value / 10)  == 0) {
                return 0L;
            }
            return value / 10;
        }
        // Octal
        if("oct".equals(button)) {
            long result = 0L;
            long offset = 1L;
            long quotient = value;
            while(quotient != 0) {
                long rem = quotient % 8;
                quotient = quotient / 8;
                result += (offset * rem);
                offset *= 10L;
            }
            return result;
        }
        //Replace
        if(button.contains("->")) {
            long find = button.charAt(0) - 48;
            long rep = button.charAt(3) - 48;
            return Long.parseLong(
                    String.valueOf(value).replace(String.valueOf(find), String.valueOf(rep))
            );
        }
        // Append
        return (10 * value) + Long.parseLong(button);
    }
    
    private class Node {
        long value;
        String operator;
        List<Node> neighbors;
        
        public Node(long value, String operator) {
            this.value = value;
            this.operator = operator;
            neighbors = new ArrayList<>();
        }
        
        public void addNeighbor(Node node) {
            neighbors.add(node);
        }
    }
}
