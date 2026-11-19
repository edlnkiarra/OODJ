package model;

public class Payment {
    private String paymentId;
    private String bookingId;
    private String id; // ID Student
    private double amount;
    private String paymentDate; // Format: yyyy-MM-dd
    private String method;

    public Payment(String paymentId, String bookingId, String id,
                   double amount, String paymentDate, String method) {
        this.paymentId = paymentId;
        this.bookingId = bookingId;
        this.id = id;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.method = method;
    }

    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }

    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getPaymentDate() { return paymentDate; }
    public void setPaymentDate(String paymentDate) { this.paymentDate = paymentDate; }

    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }

    public String toFileString() {
        return paymentId + "|" + bookingId + "|" + id + "|" + amount + "|" + paymentDate + "|" + method;
    }
}
