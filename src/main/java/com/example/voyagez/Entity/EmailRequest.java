package com.example.voyagez.Entity;

public class EmailRequest {
    private String to;
    private String subject;
    private String text;
    private String bookingId;
    private String type;

    // Constructeurs
    public EmailRequest() {}

    public EmailRequest(String to, String subject, String text, String bookingId, String type) {
        this.to = to;
        this.subject = subject;
        this.text = text;
        this.bookingId = bookingId;
        this.type = type;
    }

    // Getters et Setters
    public String getTo() {
        return to;
    }

    public void setTo(String to) {
        this.to = to;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    @Override
    public String toString() {
        return "EmailRequest{" +
                "to='" + to + '\'' +
                ", subject='" + subject + '\'' +
                ", text='" + text + '\'' +
                ", bookingId='" + bookingId + '\'' +
                ", type='" + type + '\'' +
                '}';
    }
}
