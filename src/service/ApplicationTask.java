package service;

import dao.ApplicationDAO;

/** Worker Runnable that consumes an application request and submits it to the database. */
public class ApplicationTask implements Runnable {
    private ApplicationQueue queue;
    private int studentId;
    private boolean success;

    public ApplicationTask(ApplicationQueue queue) {
        this.queue = queue;
    }

    public boolean isSuccess() {
        return success;
    }

    public int getStudentId() {
        return studentId;
    }

    @Override
    public void run() {
        String request = queue.consume();
        if (request == null) {
            return;
        }
        String[] parts = request.split("\\|");
        studentId = Integer.parseInt(parts[0]);
        int jobId = Integer.parseInt(parts[1]);

        System.out.println(
                Thread.currentThread().getName()
                        + " is processing application for Student ID: "
                        + studentId);
        success = ApplicationDAO.applyForJob(studentId, jobId);
    }
}
