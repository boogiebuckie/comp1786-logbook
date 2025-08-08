package com.example.comp1768_logbook;
import java.io.Serializable;
import java.util.Date;
public class Task implements Serializable {
    public int id ;
    public String name;
    public Date deadline;
    public int duration;
    public String descriptions;

    public Task(int id,String n, Date dl, int d, String des){
        this.id = id;
        this.name = n;
        this.deadline = dl;
        this.duration = d;
        this.descriptions = des;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public Date getDeadline() { return deadline; }
    public int getDuration() { return duration; }
    public String getDescriptions() { return descriptions; }
}
