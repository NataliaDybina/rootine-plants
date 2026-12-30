package de.rootine.backend.repository;

import de.rootine.backend.model.Plant;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlantRepo extends MongoRepository<Plant, String> {
    List<Plant> findAllByUserId(String userId);

    Optional<Plant> findByIdAndUserId(String id, String userId);
}
