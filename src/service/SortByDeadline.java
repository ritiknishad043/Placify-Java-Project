package service;

import model.Job;

import java.util.Comparator;

/** Orders jobs by deadline, earliest first (jobs without a deadline last). */
public class SortByDeadline implements Comparator<Job> {
    @Override
    public int compare(Job a, Job b) {
        if (a.getDeadline() == null && b.getDeadline() == null) return 0;
        if (a.getDeadline() == null) return 1;
        if (b.getDeadline() == null) return -1;
        return a.getDeadline().compareTo(b.getDeadline());
    }
}
