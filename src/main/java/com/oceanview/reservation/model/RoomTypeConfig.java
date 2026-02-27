package com.oceanview.reservation.model;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "room_type_configs")
public class RoomTypeConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "type_name", unique = true, nullable = false)
    private String typeName;

    @Column(name = "rate_per_night", precision = 10, scale = 2, nullable = false)
    private BigDecimal ratePerNight;

    @Column(name = "max_occupancy", nullable = false)
    private Integer maxOccupancy;

    @Column(name = "description")
    private String description;

    public RoomTypeConfig() {}

    public RoomTypeConfig(String typeName, BigDecimal ratePerNight, Integer maxOccupancy, String description) {
        this.typeName = typeName;
        this.ratePerNight = ratePerNight;
        this.maxOccupancy = maxOccupancy;
        this.description = description;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getTypeName() { return typeName; }
    public void setTypeName(String typeName) { this.typeName = typeName; }

    public BigDecimal getRatePerNight() { return ratePerNight; }
    public void setRatePerNight(BigDecimal ratePerNight) { this.ratePerNight = ratePerNight; }

    public Integer getMaxOccupancy() { return maxOccupancy; }
    public void setMaxOccupancy(Integer maxOccupancy) { this.maxOccupancy = maxOccupancy; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}

