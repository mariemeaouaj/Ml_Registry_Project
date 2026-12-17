package com.example.mlregistry.repository;

import com.example.mlregistry.model.MlModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.UUID;

public interface MlModelRepository extends JpaRepository<MlModel, UUID> {
    Page<MlModel> findByOwnerId(UUID ownerId, Pageable pageable);
    Page<MlModel> findByTagsContaining(String tag, Pageable pageable);
    void deleteByOwnerId(UUID ownerId);

    @Query("select distinct t from MlModel m join m.tags t order by t")
    List<String> findAllTags();
}
