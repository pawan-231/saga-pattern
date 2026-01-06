package org.inventoryservice.repository;

import org.inventoryservice.entiry.SeatInventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InventoryRepository extends JpaRepository<SeatInventory,Integer> {

    List<SeatInventory> findByShowIdAndSeatNumberIn(String showId, List<String> seatNumbers);

    List<SeatInventory> findByCurrentBookingId(String bookingId);
}
