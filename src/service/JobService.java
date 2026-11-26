package service;

import dao.JobDAO;

import exception.IneligibleException;
import exception.InvalidInputException;
import exception.JobClosedException;
import exception.JobNotFoundException;

import model.Job;
import model.RankedItem;
import model.Student;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Business logic for managing, searching, filtering, and sorting jobs. */
public class JobService {
    private JobRepository jobRepo;
    private JobEligibility eligibilityRule = new CgpaEligibilityRule();

    static class CgpaEligibilityRule implements JobEligibility {
        @Override
        public boolean isEligible(Job job, Student student) {
            return job.isOpen()
                    && job.isEligible(student.getCgpa())
                    && !job.hasApplicant(student.getId());
        }
    }

    public JobService(JobRepository jobRepo) {
        this.jobRepo = jobRepo;
    }

    public void displayAllJobs() {
        jobRepo.reload();
        List<Job> jobs = jobRepo.findAll();
        if (jobs.isEmpty()) {
            System.out.println("No jobs available!");
            return;
        }
        for (Job job : jobs) {
            job.displayDetails();
        }
    }

    public void displayRecruiterJobs(int recruiterId) {
        jobRepo.reload();
        boolean found = false;
        for (Job job : jobRepo.findAll()) {
            if (job.getRecruiterId() == recruiterId) {
                job.displayDetails();
                found = true;
            }
        }
        if (!found) {
            System.out.println("You have not posted any jobs yet.");
        }
    }

    public boolean createJob(
            int recruiterId,
            String title,
            String description,
            String location,
            String jobType,
            double stipend,
            int openings,
            double minCgpa,
            LocalDate deadline) {
        Job job =
                JobFactory.create(
                        recruiterId,
                        title,
                        description,
                        location,
                        jobType,
                        stipend,
                        openings,
                        minCgpa,
                        deadline);
        boolean saved = JobDAO.saveJob(job);
        if (saved) {
            jobRepo.reload();
        }
        return saved;
    }

    public boolean updateJob(
            int jobId,
            int recruiterId,
            String title,
            String description,
            String location,
            String jobType,
            double stipend,
            int openings,
            double minCgpa,
            LocalDate deadline)
            throws JobNotFoundException, InvalidInputException {
        jobRepo.reload();
        Job job = jobRepo.findById(jobId);
        if (job.getRecruiterId() != recruiterId) {
            return false;
        }
        if (job.getApplicantCount() > 0 && minCgpa > job.getMinCgpa()) {
            throw new InvalidInputException(
                    "Cannot raise the minimum CGPA: "
                            + job.getApplicantCount()
                            + " student(s) have already applied under the current requirement ("
                            + job.getMinCgpa()
                            + ").");
        }
        job.setTitle(title);
        job.setDescription(description);
        job.setLocation(location);
        job.setJobType(jobType);
        job.setStipend(stipend);
        job.setOpenings(openings);
        job.setMinCgpa(minCgpa);
        job.setDeadline(deadline);
        return jobRepo.update(job);
    }

    public int countApplicants(int jobId) throws JobNotFoundException {
        jobRepo.reload();
        return jobRepo.findById(jobId).getApplicantCount();
    }

    public boolean deleteJob(int jobId, int recruiterId) throws JobNotFoundException {
        jobRepo.reload();
        Job job = jobRepo.findById(jobId);
        if (job.getRecruiterId() != recruiterId) {
            return false;
        }
        return jobRepo.delete(jobId, recruiterId);
    }

    public void validateForApplication(int jobId, Student student)
            throws JobNotFoundException,
                    JobClosedException,
                    IneligibleException,
                    InvalidInputException {
        jobRepo.reload();
        Job job = jobRepo.findById(jobId);
        if (!job.isOpen()) {
            throw new JobClosedException(job.getTitle());
        }
        if (job.hasApplicant(student.getId())) {
            throw new InvalidInputException("You have already applied for this job!");
        }
        if (!eligibilityRule.isEligible(job, student)) {
            throw new IneligibleException(job.getMinCgpa());
        }
    }

    public void searchByKeyword(String keyword) {
        jobRepo.reload();
        String q = keyword.toLowerCase();
        boolean found = false;
        for (Job job : jobRepo.findAll()) {
            if (job.getTitle().toLowerCase().contains(q)
                    || job.getDescription().toLowerCase().contains(q)
                    || job.getLocation().toLowerCase().contains(q)
                    || job.getJobType().toLowerCase().contains(q)) {
                job.displayDetails();
                found = true;
            }
        }
        if (!found) {
            System.out.println("No jobs found matching: " + keyword);
        }
    }

    public void filterEligibleJobs(Student student) {
        jobRepo.reload();
        boolean found = false;
        for (Job job : jobRepo.findAll()) {
            if (eligibilityRule.isEligible(job, student)) {
                job.displayDetails();
                found = true;
            }
        }
        if (!found) {
            System.out.println("No open eligible jobs found for your CGPA.");
        }
    }

    public void sortById() {
        jobRepo.reload();
        List<Job> list = new ArrayList<>(jobRepo.findAll());
        Collections.sort(list);
        displayList(list, "JOBS SORTED BY ID");
    }

    public void sortByStipend() {
        jobRepo.reload();
        List<Job> list = new ArrayList<>(jobRepo.findAll());
        list.sort(new SortByStipend());
        displayList(list, "JOBS SORTED BY STIPEND (HIGHEST FIRST)");
    }

    public void sortByDeadline() {
        jobRepo.reload();
        List<Job> list = new ArrayList<>(jobRepo.findAll());
        list.sort(new SortByDeadline());
        displayList(list, "JOBS SORTED BY DEADLINE");
    }

    private void displayList(List<Job> list, String heading) {
        System.out.println("\n--- " + heading + " ---");
        if (list.isEmpty()) {
            System.out.println("No jobs available!");
            return;
        }
        for (Job job : list) {
            job.displayDetails();
        }
    }

    public void showTopAppliedJobs() {
        jobRepo.reload();
        List<RankedItem<Job, Integer>> ranked = new ArrayList<>();
        for (Job job : jobRepo.findAll()) {
            ranked.add(new RankedItem<>(job, job.getApplicantCount()));
        }
        ranked.sort(
                new Comparator<RankedItem<Job, Integer>>() {
                    @Override
                    public int compare(RankedItem<Job, Integer> a, RankedItem<Job, Integer> b) {
                        return Integer.compare(b.getMetric(), a.getMetric());
                    }
                });

        System.out.println("\n===== TOP APPLIED JOBS =====");
        if (ranked.isEmpty()) {
            System.out.println("No jobs available.");
            return;
        }
        int rank = 1;
        for (RankedItem<Job, Integer> entry : ranked) {
            System.out.printf(
                    "%d. [ID %d] %-28s - %d applicant(s)%n",
                    rank++, entry.getItem().getId(), entry.getItem().getTitle(), entry.getMetric());
        }
    }
}
