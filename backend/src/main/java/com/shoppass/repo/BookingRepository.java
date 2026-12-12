package com.shoppass.repo;

import com.shoppass.model.Booking;
import com.shoppass.model.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByMemberIdOrderByStartAtDesc(Long memberId);

    @Query("""
        select b from Booking b
        join fetch b.bay
        join fetch b.member
        where b.member.id = :memberId
        order by b.startAt desc
        """)
    List<Booking> findDetailedByMember(@Param("memberId") Long memberId);

    @Query("""
        select b from Booking b
        where b.bay.id = :bayId
          and b.status = com.shoppass.model.BookingStatus.CONFIRMED
          and b.startAt < :endAt
          and b.endAt > :startAt
        """)
    List<Booking> findBayOverlaps(@Param("bayId") Long bayId,
                                  @Param("startAt") LocalDateTime startAt,
                                  @Param("endAt") LocalDateTime endAt);

    @Query("""
        select b from Booking b
        where b.member.id = :memberId
          and b.status = com.shoppass.model.BookingStatus.CONFIRMED
          and b.startAt < :endAt
          and b.endAt > :startAt
        """)
    List<Booking> findMemberOverlaps(@Param("memberId") Long memberId,
                                     @Param("startAt") LocalDateTime startAt,
                                     @Param("endAt") LocalDateTime endAt);

    @Query("""
        select b from Booking b
        join fetch b.bay bay
        left join fetch bay.tools
        join fetch b.member
        where b.status = com.shoppass.model.BookingStatus.CONFIRMED
          and b.startAt < :dayEnd
          and b.endAt > :dayStart
        order by b.startAt
        """)
    List<Booking> findFloorSchedule(@Param("dayStart") LocalDateTime dayStart,
                                    @Param("dayEnd") LocalDateTime dayEnd);

    List<Booking> findByBayIdAndStatusAndStartAtAfter(Long bayId, BookingStatus status, LocalDateTime after);

    List<Booking> findByMemberIdAndStatusAndStartAtAfter(Long memberId, BookingStatus status, LocalDateTime after);
}
