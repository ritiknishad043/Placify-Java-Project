package exception;


/** Checked exception used in Placify job and input validation flows. */
public class JobNotFoundException extends Exception {
    private static final long serialVersionUID = 1L;

    public JobNotFoundException(int id) {
        super("Job " + id + " not found!");
    }
}
