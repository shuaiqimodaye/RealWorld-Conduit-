package cn.edu.xcc.it.realworld.controller;

import cn.edu.xcc.it.realworld.dto.TagsResponse;
import cn.edu.xcc.it.realworld.service.TagService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    @GetMapping
    public ResponseEntity<TagsResponse> getTags() {
        TagsResponse response = tagService.getAllTags();
        return ResponseEntity.ok(response);
    }
}
