package com.example.ondemand;

public class Drequest {
    public int id;
    public String mechanicName, problem, status;

    public Drequest(int id, String mechanicName, String problem, String status) {
        this.id = id;
        this.mechanicName = mechanicName;
        this.problem = problem;
        this.status = status;
    }
}
