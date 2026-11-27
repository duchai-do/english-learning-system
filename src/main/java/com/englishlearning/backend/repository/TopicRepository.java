package com.englishlearning.backend.repository;

import com.englishlearning.backend.entity.Topic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TopicRepository extends JpaRepository<Topic, Long> {

    List<Topic> findByStatusTrueOrderBySortOrderAscIdAsc();

    boolean existsByName(String name);

}