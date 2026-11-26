package model;

/** Represents a hiring company registered in Placify. */
public class Company {
    private int id;
    private String name;
    private String location;
    private String description;

    public Company(int id, String name, String location, String description) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.description = description;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    public String getDescription() {
        return description;
    }

    public void displayDetails() {
        System.out.println("\n----- Company Details -----");
        System.out.println("Company ID   : " + id);
        System.out.println("Company Name : " + name);
        System.out.println("Location     : " + location);
        System.out.println("Description  : " + description);
    }

    @Override
    public String toString() {
        return name + " - " + location;
    }
}
