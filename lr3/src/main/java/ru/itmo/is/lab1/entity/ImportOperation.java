package ru.itmo.is.lab1.entity;

public class ImportOperation {
    private long id;
    private Account owner;
    private String kind;
    private String status;
    private Integer added;

    public ImportOperation() {}

    public ImportOperation(Account owner, String kind) {
        this.owner = owner;
        this.kind = kind;
        this.status = "RUNNING";
    }

    public void succeed(int addedObjects) {
        status = "SUCCESS";
        added = addedObjects;
    }

    public void fail() {
        status = "FAILED";
        added = null;
    }

    public long getId() { return id; }
    public Account getOwner() { return owner; }
    public String getStatus() { return status; }
    public Integer getAdded() { return added; }
    public String getKind() { return kind; }
}
