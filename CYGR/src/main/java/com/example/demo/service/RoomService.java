package com.example.demo.service;

import org.springframework.stereotype.Service;
import com.example.demo.entity.Room;
import com.example.demo.entity.Screening;
import com.example.demo.exception.BusinessRuleException;
import com.example.demo.repository.ReservationRepository;
import com.example.demo.repository.RoomRepository;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class RoomService {

    private final RoomRepository roomRepository;
    private final ReservationRepository reservationRepository;

    public RoomService(RoomRepository roomRepository, ReservationRepository reservationRepository){
        this.roomRepository = roomRepository;
        this.reservationRepository = reservationRepository;
    }

    public List<Room> findAll(){
        return roomRepository.findAll();
    }

    public Optional<Room> findById(Long id){
        return roomRepository.findById(id);
    }

    public Room save(Room room){
        if (room.getId() != null) {
            Room existingRoom = roomRepository.findById(room.getId())
                .orElseThrow(() -> new BusinessRuleException("Salle introuvable"));

            for (Screening screening : existingRoom.getScreenings()) {
                if (screening.getStartDateTime().isBefore(LocalDateTime.now())) {
                    continue;
                }
                Long reservedSeats = reservationRepository.totalSeats(screening.getId());
                if (reservedSeats > room.getCapacity()) {
                    throw new BusinessRuleException("Impossible de passer la capacité à " + room.getCapacity()
                            + " places : la séance de " + screening.getFilm().getTitle() + " du "
                            + screening.getStartDateTime().format(DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm"))
                            + " a déjà " + reservedSeats + " places réservées");
                }
            }
        }

        return roomRepository.save(room);
    }

    public void delete(Long id){
        Room room = roomRepository.findById(id)
            .orElseThrow(() -> new BusinessRuleException("Salle introuvable"));

        if (!room.getScreenings().isEmpty()) {
            throw new BusinessRuleException("Impossible de supprimer " + room.getName()
                    + " : cette salle a " + room.getScreenings().size() + " séance(s) programmée(s)");
        }

        roomRepository.delete(room);
    }
}
