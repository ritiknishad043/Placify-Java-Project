package service;

import java.util.Comparator;

import model.Job;

/** Orders jobs by stipend, highest first. */
public class SortByStipend implements Comparator<Job> {
    @Override
    public int compare(Job a, Job b) {
        return Double.compare(b.getStipend(), a.getStipend());
    }
}
