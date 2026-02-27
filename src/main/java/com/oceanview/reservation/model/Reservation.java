package com.oceanview.reservation.model;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "reservations")
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer reservationId;

    @Column(name = "user_id")
    private Integer userId;

    @NotBlank(message = "Guest name is required")
    @Column(name = "guest_name")
    private String guestName;

    @NotBlank(message = "Contact number is required")
    @Column(name = "contact_number")
    private String contactNumber;

    @NotBlank(message = "Address is required")
    private String address;

    // Optional: specific room assigned for this reservation
    @Column(name = "room_id")
    private Integer roomId;

    @NotNull(message = "Room type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "room_type")
    private RoomType roomType;

    @NotNull(message = "Check-in date is required")
    @Column(name = "check_in")
    @Temporal(TemporalType.DATE)
    private Date checkIn;

    @NotNull(message = "Check-out date is required")
    @Column(name = "check_out")
    @Temporal(TemporalType.DATE)
    private Date checkOut;

    @Column(name = "total_cost", precision = 10, scale = 2)
    private BigDecimal totalCost = BigDecimal.ZERO;

    @Column(name = "advance_payment", precision = 10, scale = 2)
    private BigDecimal advancePayment = BigDecimal.ZERO;

    // Optional: URL/path to offline payment proof uploaded by customer (image/PDF)
    @Column(name = "payment_proof_url", columnDefinition = "TEXT")
    private String paymentProofUrl;

    @Enumerated(EnumType.STRING)
    private ReservationStatus status = ReservationStatus.pending;

    public enum RoomType {
        Single, Double, Suite
    }

    public enum ReservationStatus {
        pending, confirmed, cancelled
    }

    // Constructors
    public Reservation() {}

    public Reservation(Integer userId, String guestName, String contactNumber, String address,
                       RoomType roomType, Date checkIn, Date checkOut) {
        this.userId = userId;
        this.guestName = guestName;
        this.contactNumber = contactNumber;
        this.address = address;
        this.roomType = roomType;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
    }

    // Getters and Setters
    public Integer getReservationId() {
        return reservationId;
    }

    public void setReservationId(Integer reservationId) {
        this.reservationId = reservationId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getGuestName() {
        return guestName;
    }

    public void setGuestName(String guestName) {
        this.guestName = guestName;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Integer getRoomId() {
        return roomId;
    }

    public void setRoomId(Integer roomId) {
        this.roomId = roomId;
    }

    public RoomType getRoomType() {
        return roomType;
    }

    public void setRoomType(RoomType roomType) {
        this.roomType = roomType;
    }

    public Date getCheckIn() {
        return checkIn;
    }

    public void setCheckIn(Date checkIn) {
        this.checkIn = checkIn;
    }

    public Date getCheckOut() {
        return checkOut;
    }

    public void setCheckOut(Date checkOut) {
        this.checkOut = checkOut;
    }

    public BigDecimal getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(BigDecimal totalCost) {
        this.totalCost = totalCost;
    }

    public BigDecimal getAdvancePayment() {
        return advancePayment;
    }

    public void setAdvancePayment(BigDecimal advancePayment) {
        this.advancePayment = advancePayment;
    }

    public String getPaymentProofUrl() {
        return paymentProofUrl;
    }

    public void setPaymentProofUrl(String paymentProofUrl) {
        this.paymentProofUrl = paymentProofUrl;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public void setStatus(ReservationStatus status) {
        this.status = status;
    }
}

