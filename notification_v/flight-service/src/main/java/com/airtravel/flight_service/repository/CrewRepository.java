package com.airtravel.flight_service.repository;

import com.airtravel.flight_service.entity.Crew;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CrewRepository extends JpaRepository<Crew, Long> {

    Optional<Crew> findByCrewCode(String crewCode);
    boolean existsByCrewCode(String crewCode);
    List<Crew> findByStatus(Crew.Status status);

    @Query("SELECT c FROM Crew c WHERE c.status = 'AVAILABLE'")
    List<Crew> findAvailableCrew();

    List<Crew> findByPosition(Crew.Position position);

    @Query("SELECT c FROM Crew c WHERE c.position = :position AND c.status = 'AVAILABLE'")
    List<Crew> findAvailableCrewByPosition(@Param("position") Crew.Position position);

    long countByStatus(Crew.Status status);
    long countByPosition(Crew.Position position);
}
