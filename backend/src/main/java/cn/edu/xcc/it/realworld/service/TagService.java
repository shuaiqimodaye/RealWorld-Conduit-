package cn.edu.xcc.it.realworld.service;

import cn.edu.xcc.it.realworld.dto.TagsResponse;
import cn.edu.xcc.it.realworld.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TagService {

    private final TagRepository tagRepository;

    public TagsResponse getAllTags() {
        java.util.List<String> tags = tagRepository.findAll().stream()
                .map(tag -> tag.getName())
                .collect(Collectors.toList());

        return TagsResponse.builder().tags(tags).build();
    }
}
