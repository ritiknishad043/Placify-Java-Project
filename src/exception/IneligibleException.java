package exception;

/** Checked exception used in Placify job and input validation flows. */
public class IneligibleException extends Exception {
    private static final long serialVersionUID = 1L;

    public IneligibleException(double minCgpa) {
        super("You are not eligible (minimum CGPA required: " + minCgpa + ").");
    }
}
