package model;

/** Represents a recruiter user linked to a company. */
public class Recruiter extends User {
    private int companyId;
    private String designation;

    public Recruiter(
            int id, String name, String email, String password, int companyId, String designation) {
        super(id, name, email, password, "RECRUITER");
        this.companyId = companyId;
        this.designation = designation;
    }

    @Override
    public String getDashboardTitle() {
        return "RECRUITER DASHBOARD";
    }

    public int getCompanyId() {
        return companyId;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    @Override
    public void displayDetails() {
        super.displayDetails();
        System.out.println("Company ID  : " + companyId);
        System.out.println("Designation : " + designation);
    }
}
