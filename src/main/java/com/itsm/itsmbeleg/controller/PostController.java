package com.itsm.itsmbeleg.controller;

import com.itsm.itsmbeleg.dto.PostDto;
import com.itsm.itsmbeleg.service.PostService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/posts") // base path for all endpoints in this controller
public class PostController {

    private final PostService service;

    public PostController(PostService service){
        this.service = service;
    }

    @GetMapping
    public List<PostDto> getAllPosts() {
        return service.getAllPosts();
    }

    @GetMapping("/{id}")
    public PostDto getPostById(@PathVariable int id) {
        return service.getPostById(id);
    }


}
