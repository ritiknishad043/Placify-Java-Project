package service;

import model.Job;
import model.Student;

/** Rule interface used to check whether a student can apply for a job. */
public interface JobEligibility {
    boolean isEligible(Job job, Student student);
}
