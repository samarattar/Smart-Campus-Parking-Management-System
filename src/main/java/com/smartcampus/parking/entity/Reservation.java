package com.smartcampus.parking.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "Reservations")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reservation_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "spot_id", nullable = false)
    private ParkingSpot spot;

    // filled automatically by the database (DEFAULT CURRENT_TIMESTAMP)
    @Column(name = "reservation_time", insertable = false, updatable = false)
    private LocalDateTime reservationTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ReservationStatus status;

    public Long getId() { return id; }
    public User getUser() { return user; }
    public ParkingSpot getSpot() { return spot; }
    public LocalDateTime getReservationTime() { return reservationTime; }
    public ReservationStatus getStatus() { return status; }
    public void setUser(User user) { this.user = user; }
    public void setSpot(ParkingSpot spot) { this.spot = spot; }
    public void setStatus(ReservationStatus status) { this.status = status; }
}
