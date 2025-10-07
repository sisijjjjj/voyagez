package com.example.voyagez.Entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "bookings")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "booking_id")
    private Long id;

    @Column(name = "destination_id")
    @JsonProperty("destinationId")
    private Long destinationId;

    @Column(name = "destination_title", nullable = false, length = 255)
    @JsonProperty("destinationTitle")
    private String destinationTitle;

    @Column(name = "travelers")
    private Integer travelers = 1;

    @Column(name = "rooms")
    private Integer rooms = 1;

    @Column(name = "guests")
    private Integer guests = 1;

    @Column(name = "start_date", nullable = false)
    @JsonProperty("startDate")
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    @JsonProperty("endDate")
    private LocalDate endDate;

    @Column(name = "total_price")
    @JsonProperty("totalPrice")
    private Double totalPrice;

    @Column(name = "status", length = 50)
    private String status = "CONFIRMED";

    @Column(name = "booking_date")
    private LocalDate bookingDate;

    @Column(name = "special_requests", length = 1000)
    @JsonProperty("specialRequests")
    private String specialRequests;

    @Column(name = "customer_name", nullable = false, length = 100)
    @JsonProperty("customerName")
    private String customerName;

    @Column(name = "customer_email", nullable = false, length = 100)
    @JsonProperty("customerEmail")
    private String customerEmail;

    @Column(name = "customer_phone", length = 20)
    @JsonProperty("customerPhone")
    private String customerPhone;

    @Column(name = "customer_address", length = 255)
    @JsonProperty("customerAddress")
    private String customerAddress;

    @Column(name = "customer_city", length = 50)
    @JsonProperty("customerCity")
    private String customerCity;

    @Column(name = "customer_country", length = 50)
    @JsonProperty("customerCountry")
    private String customerCountry;

    // SIMPLE USER ID SANS RELATION COMPLEXE
    @Column(name = "user_id")
    private Long userId;

    // Constructeur par défaut
    public Booking() {
        this.bookingDate = LocalDate.now();
    }

    // Constructeur sans User (pour tests)
    public Booking(Long destinationId, String destinationTitle, Integer travelers,
                   Integer rooms, Integer guests, LocalDate startDate, LocalDate endDate,
                   Double totalPrice, String status, String customerName, String customerEmail) {
        this();
        this.destinationId = destinationId;
        this.destinationTitle = destinationTitle;
        this.travelers = travelers;
        this.rooms = rooms;
        this.guests = guests;
        this.startDate = startDate;
        this.endDate = endDate;
        this.totalPrice = totalPrice;
        this.status = status;
        this.customerName = customerName;
        this.customerEmail = customerEmail;
    }

    // Constructeur avec userId
    public Booking(Long destinationId, String destinationTitle, Integer travelers,
                   Integer rooms, Integer guests, LocalDate startDate, LocalDate endDate,
                   Double totalPrice, String status, String customerName, String customerEmail, Long userId) {
        this();
        this.destinationId = destinationId;
        this.destinationTitle = destinationTitle;
        this.travelers = travelers;
        this.rooms = rooms;
        this.guests = guests;
        this.startDate = startDate;
        this.endDate = endDate;
        this.totalPrice = totalPrice;
        this.status = status;
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.userId = userId;
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getDestinationId() { return destinationId; }
    public void setDestinationId(Long destinationId) { this.destinationId = destinationId; }

    public String getDestinationTitle() { return destinationTitle; }
    public void setDestinationTitle(String destinationTitle) { this.destinationTitle = destinationTitle; }

    public Integer getTravelers() { return travelers; }
    public void setTravelers(Integer travelers) { this.travelers = travelers; }

    public Integer getRooms() { return rooms; }
    public void setRooms(Integer rooms) { this.rooms = rooms; }

    public Integer getGuests() { return guests; }
    public void setGuests(Integer guests) { this.guests = guests; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public Double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(Double totalPrice) { this.totalPrice = totalPrice; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDate getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDate bookingDate) { this.bookingDate = bookingDate; }

    public String getSpecialRequests() { return specialRequests; }
    public void setSpecialRequests(String specialRequests) { this.specialRequests = specialRequests; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }

    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }

    public String getCustomerAddress() { return customerAddress; }
    public void setCustomerAddress(String customerAddress) { this.customerAddress = customerAddress; }

    public String getCustomerCity() { return customerCity; }
    public void setCustomerCity(String customerCity) { this.customerCity = customerCity; }

    public String getCustomerCountry() { return customerCountry; }
    public void setCustomerCountry(String customerCountry) { this.customerCountry = customerCountry; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    // Méthodes utilitaires
    public int getNights() {
        if (startDate != null && endDate != null && endDate.isAfter(startDate)) {
            return (int) java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate);
        }
        return 1;
    }

    public boolean isActive() {
        return "CONFIRMED".equals(status) || "PENDING".equals(status);
    }

    @Override
    public String toString() {
        return "Booking{" +
                "id=" + id +
                ", destinationTitle='" + destinationTitle + '\'' +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", customerName='" + customerName + '\'' +
                ", customerEmail='" + customerEmail + '\'' +
                ", status='" + status + '\'' +
                ", userId=" + userId +
                '}';
    }


}