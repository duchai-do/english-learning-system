package com.englishlearning.backend.repository;

import com.englishlearning.backend.entity.Answer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnswerRepository
        extends JpaRepository<Answer, Long> {

    List<Answer>
    findByQuestion_IdInOrderBySortOrderAscIdAsc(
            List<Long> questionIds
    );
}