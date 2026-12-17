package com.epam.jmp.task11.booking.dao;

import com.epam.jmp.task11.booking.domain.Ticket;
import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.hibernate.jpa.HibernateHints;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TicketDao extends JpaRepository<Ticket, Long> {
    @Override
    @QueryHints(@QueryHint(name = HibernateHints.HINT_CACHEABLE, value = "true"))
    Optional<Ticket> findById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select ticket from Ticket ticket where ticket.id = :id")
    Optional<Ticket> findByIdForUpdate(@Param("id") long id);

    @Query("select ticket from Ticket ticket where ticket.user.id = :userId order by ticket.id")
    @QueryHints(@QueryHint(name = HibernateHints.HINT_CACHEABLE, value = "true"))
    List<Ticket> findByUserId(@Param("userId") long userId);

    @Query("select ticket from Ticket ticket where ticket.event.id = :eventId order by ticket.id")
    @QueryHints(@QueryHint(name = HibernateHints.HINT_CACHEABLE, value = "true"))
    List<Ticket> findByEventId(@Param("eventId") long eventId);

    @Query("""
            select count(ticket) > 0
            from Ticket ticket
            where ticket.event.id = :eventId
              and ticket.place = :place
              and ticket.status = com.epam.jmp.task11.booking.domain.Ticket.Status.BOOKED
            """)
    @QueryHints(@QueryHint(name = HibernateHints.HINT_CACHEABLE, value = "true"))
    boolean isPlaceBooked(@Param("eventId") long eventId, @Param("place") int place);
}
