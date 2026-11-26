package exception;


/** Checked exception used in Placify job and input validation flows. */
public class JobClosedException extends Exception {
    private static final long serialVersionUID = 1L;
    

    public JobClosedException(String title) {
        super("Job is closed: " + title);
    }
}
