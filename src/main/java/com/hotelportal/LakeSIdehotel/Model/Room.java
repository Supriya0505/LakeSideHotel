package com.hotelportal.LakeSIdehotel.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.util.Lazy;

import java.math.BigDecimal;
import java.sql.Blob;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.lang3.RandomStringUtils;

import java.util.Random;

@Entity
@Getter
@Setter
@AllArgsConstructor
public class Room {
@Id
@GeneratedValue( strategy = GenerationType.IDENTITY)
    private Long id;

    private String roomType;

    private BigDecimal roomPrice;

    private boolean isBooked=false;
    @Lob
    private Blob photo; // to add photos of the room

    @OneToMany(mappedBy="room", fetch = FetchType.LAZY, cascade=CascadeType.ALL)
    private List<BookedRoom> bookings;

    public Room(){
        this.bookings= new ArrayList<>();

    }

    public void addBookings(BookedRoom booking){
        if(bookings == null){
            bookings = new ArrayList<>();

        }
        bookings.add(booking);
        booking.setRoom(this);

        isBooked=true;
        String bookingCode= RandomStringUtils.randomNumeric(10);
        booking.setBookingConfirmationCode(bookingCode);

    }

    public void setRoomPrice(BigDecimal roomPrice) {
        this.roomPrice = roomPrice;
    }

    public void setRoomType(String roomType) {
        this.roomType = roomType;
    }


}
