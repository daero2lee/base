package com.dweax.search.controller;

import com.dweax.common.event.UserActivityEvent;
import com.dweax.common.response.ApiResponse;
import com.dweax.search.service.UserActivitySearchService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** REST API for searching indexed user activities. */
@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final UserActivitySearchService searchService;

    public SearchController(UserActivitySearchService searchService) {
        this.searchService = searchService;
    }

    /** Searches user activities with a match query; a blank {@code q} returns all activities. */
    @GetMapping("/activities")
    public ApiResponse<List<UserActivityEvent>> activities(
            @RequestParam(name = "q", required = false) String q) {
        return ApiResponse.ok(searchService.search(q));
    }
}
