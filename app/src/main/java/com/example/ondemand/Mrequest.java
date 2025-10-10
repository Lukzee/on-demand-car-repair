package com.example.ondemand;

public class Mrequest {
    private int id;
    private String driverName, problem, status;

    public Mrequest(int id, String driverName, String problem, String status) {
        this.id = id;
        this.driverName = driverName;
        this.problem = problem;
        this.status = status;
    }

    public int getId() { return id; }
    public String getDriverName() { return driverName; }
    public String getProblem() { return problem; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
