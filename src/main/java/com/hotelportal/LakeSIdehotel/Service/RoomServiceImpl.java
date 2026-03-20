package com.hotelportal.LakeSIdehotel.Service;

import com.hotelportal.LakeSIdehotel.Model.Room;
import com.hotelportal.LakeSIdehotel.Repository.RoomRepository;

import com.hotelportal.LakeSIdehotel.exception.InternalServerException;
import com.hotelportal.LakeSIdehotel.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.config.ConfigDataResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.sql.Blob;
import javax.sql.rowset.serial.SerialBlob;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RoomServiceImpl implements IRoomService{
    private final RoomRepository roomRepository;
    @Override
    public Room addNewRoom(MultipartFile file, String roomType, BigDecimal roomPrice) throws IOException, SQLException {
        
        Room room= new Room();
        room.setRoomType(roomType);
        room.setRoomPrice(roomPrice);
        
        if(!file.isEmpty()){
            byte[] photoBytes= file.getBytes();
            Blob photoBlob = new SerialBlob(photoBytes);

            room.setPhoto(photoBlob);

            
        }
        return roomRepository.save(room);
    }
    public List<String> getAllRoomTypes(){
        return roomRepository.findDistinctRoomTypes();
    }

    public List<Room> getAllRooms(){

        return roomRepository.findAll();
    }

    @Override
    public byte[] getRoomPhotoByRoomId(Long roomID) throws SQLException {
        Optional<Room> theRoom= roomRepository.findById(roomID);
        if(theRoom.isEmpty()){
            throw new ResourceNotFoundException("sorry, Room not found!");
        }
        Blob photoBlob = theRoom.get().getPhoto();
        if(photoBlob != null ){
            return photoBlob.getBytes(1,(int) photoBlob.length());
        }
        return null;
    }

    @Override
    public void deleteRoom(Long roomId) {
        Optional<Room> theRoom = roomRepository.findById(roomId);
        if(theRoom.isPresent()){
            roomRepository.deleteById(roomId);
        }
    }

    @Override
    public Room updateRoom(Long roomId, String roomType, BigDecimal roomPrice, byte[] photoBytes) {

        Room room=roomRepository.findById(roomId).orElseThrow(() -> new ResourceNotFoundException("Room not found"));
        if(roomType != null)
            room.setRoomType(roomType);
        if(roomPrice != null)
            room.setRoomPrice(roomPrice);
        if(photoBytes != null && photoBytes.length>0){
            try{
                room.setPhoto(new SerialBlob(photoBytes));

            }catch(SQLException ex){
                throw new InternalServerException("Error updating room");

            }
        }

        return roomRepository.save(room);
    }

    @Override
    public Optional<Room> getRoomById(Long roomId) {
        return Optional.of(roomRepository.findById(roomId).get());

    }
}
