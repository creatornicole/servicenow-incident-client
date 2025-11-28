package com.itsm.itsmbeleg.service;

import com.itsm.itsmbeleg.client.JsonPlaceholderClient;
import com.itsm.itsmbeleg.dto.PostDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PostService {

    private final JsonPlaceholderClient client;

    public PostService(JsonPlaceholderClient client) {
        this.client = client;
    }

    public List<PostDto> getAllPosts() {
        return client.getAllPosts();
    }

    public PostDto getPostById(int id) {
        return client.getPostById(id);
    }
}
