package com.itsm.itsmbeleg.client;

import com.itsm.itsmbeleg.dto.PostDto;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Component
public class JsonPlaceholderClient {

    private final RestTemplate restTemplate;

    public JsonPlaceholderClient() {
        this.restTemplate = new RestTemplate();
    }

    public List<PostDto> getAllPosts() {
        PostDto[] posts = restTemplate.getForObject(
                "https://jsonplaceholder.typicode.com/posts",
                PostDto[].class);
        return Arrays.asList(posts);
    }

    public PostDto getPostById(int id) {
        return restTemplate.getForObject(
                "https://jsonplaceholder.typicode.com/posts/{id}",
                PostDto.class, id);
    }
}
