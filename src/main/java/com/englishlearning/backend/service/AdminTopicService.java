package com.englishlearning.backend.service;

import com.englishlearning.backend.dto.*;
import com.englishlearning.backend.entity.Topic;
import com.englishlearning.backend.repository.TopicRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AdminTopicService {

    private final TopicRepository topicRepository;
    private final AdminAccessService adminAccessService;

    public AdminTopicService(
            TopicRepository topicRepository,
            AdminAccessService adminAccessService
    ) {
        this.topicRepository = topicRepository;
        this.adminAccessService = adminAccessService;
    }

    // Lay tat ca chu de
    @Transactional(readOnly = true)
    public List<AdminTopicResponse> getAllTopics(
            String username
    ) {

        adminAccessService.validateAdmin(username);

        return topicRepository
                .findAll(
                        Sort.by(
                                Sort.Direction.ASC,
                                "sortOrder", "id"
                        )
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Lay chi tiet chu de
    @Transactional(readOnly = true)
    public AdminTopicResponse getTopic(
            Long topicId,
            String username
    ) {

        adminAccessService.validateAdmin(username);

        return toResponse(findTopic(topicId));
    }

    // Tao chu de moi
    @Transactional
    public AdminTopicResponse createTopic(
            String username,
            AdminTopicRequest request
    ) {

        adminAccessService.validateAdmin(username);

        Topic topic = new Topic();

        applyRequest(topic, request);

        return saveTopic(topic);
    }

    // Cap nhat chu de
    @Transactional
    public AdminTopicResponse updateTopic(
            Long topicId,
            String username,
            AdminTopicRequest request
    ) {

        adminAccessService.validateAdmin(username);

        Topic topic = findTopic(topicId);

        applyRequest(topic, request);

        return saveTopic(topic);
    }

    // An hoac hien chu de
    @Transactional
    public AdminTopicResponse updateStatus(
            Long topicId,
            String username,
            AdminTopicStatusRequest request
    ) {

        adminAccessService.validateAdmin(username);

        Topic topic = findTopic(topicId);

        topic.setStatus(request.status());

        return saveTopic(topic);
    }

    // Tim chu de theo ID
    private Topic findTopic(Long topicId) {

        return topicRepository.findById(topicId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Topic not found"
                        )
                );
    }

    // Gan du lieu tu Request
    private void applyRequest(
            Topic topic,
            AdminTopicRequest request
    ) {

        topic.setName(request.name().trim());

        topic.setDescription(
                request.description()
        );

        topic.setImageUrl(
                request.imageUrl()
        );

        topic.setSortOrder(
                request.sortOrder()
        );

        topic.setStatus(
                request.status()
        );
    }

    // Luu chu de
    private AdminTopicResponse saveTopic(Topic topic) {

        try {

            Topic savedTopic =
                    topicRepository.saveAndFlush(topic);

            return toResponse(savedTopic);

        } catch (DataIntegrityViolationException ex) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Topic name already exists or data conflict"
            );
        }
    }

    // Chuyen Entity sang DTO
    private AdminTopicResponse toResponse(Topic topic) {

        return new AdminTopicResponse(

                topic.getId(),
                topic.getName(),
                topic.getDescription(),
                topic.getImageUrl(),
                topic.getSortOrder(),
                topic.getStatus(),
                topic.getCreatedAt()
        );
    }
}