package com.englishlearning.backend.controller;

import com.englishlearning.backend.dto.TopicResponse;
import com.englishlearning.backend.service.TopicService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/topics")
public class TopicController {

    private final TopicService topicService;

    public TopicController(TopicService topicService) {
        this.topicService = topicService;
    }

    @GetMapping
    public List<TopicResponse> getAllTopics() {
        return topicService.getAllTopics();
    }

    @GetMapping("/test")
    public String test() {
        return "Topic Controller is working!";
    }
}