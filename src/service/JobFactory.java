package service;

import model.Job;

import java.time.LocalDate;

/** Factory for creating new Job instances. */
public class JobFactory {
    public static Job create(
            int recruiterId,
            String title,
            String description,
            String location,
            String jobType,
            double stipend,
            int openings,
            double minCgpa,
            LocalDate deadline) {
        return new Job(
                0,
                recruiterId,
                title,
                description,
                location,
                jobType,
                stipend,
                openings,
                minCgpa,
                deadline);
    }
}
