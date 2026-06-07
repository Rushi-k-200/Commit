package com.entangled.commit;

public class Commitment {

    public String title;
    public String reason;
    public String priority;
    public boolean completed;

    public Commitment(
            String title,
            String reason,
            String priority) {

        this.title = title;
        this.reason = reason;
        this.priority = priority;
        this.completed = false;
    }

    public String serialize() {

        return title.replace("|", "/")
                + "||"
                + reason.replace("|", "/")
                + "||"
                + priority
                + "||"
                + completed;
    }

    public static Commitment deserialize(
            String data) {

        String[] parts =
                data.split("\\|\\|");

        if (parts.length < 4) {
            return null;
        }

        Commitment c =
                new Commitment(
                        parts[0],
                        parts[1],
                        parts[2]);

        c.completed =
                Boolean.parseBoolean(
                        parts[3]);

        return c;
    }
}