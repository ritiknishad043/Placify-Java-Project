package service;

import dao.JobDAO;

import exception.JobNotFoundException;

import model.Job;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Repository managing Job records in memory and syncing with JobDAO. */
public class JobRepository {
    private Map<Integer, Job> jobs = new HashMap<>();

    public void reload() {
        jobs.clear();
        for (Job job : JobDAO.loadJobs()) {
            jobs.put(job.getId(), job);
        }
    }

    public Job findById(int jobId) throws JobNotFoundException {
        Job job = jobs.get(jobId);
        if (job == null) {
            throw new JobNotFoundException(jobId);
        }
        return job;
    }

    public List<Job> findAll() {
        return new ArrayList<>(jobs.values());
    }

    public boolean update(Job job) {
        if (!jobs.containsKey(job.getId())) {
            return false;
        }
        if (JobDAO.updateJob(job)) {
            jobs.put(job.getId(), job);
            return true;
        }
        return false;
    }

    public boolean delete(int jobId, int recruiterId) {
        if (JobDAO.deleteJob(jobId, recruiterId)) {
            jobs.remove(jobId);
            return true;
        }
        return false;
    }
}
