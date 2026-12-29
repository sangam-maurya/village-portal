package com.example.main.controller;

import com.example.main.entity.Post;
import com.example.main.entity.PostImage;
import com.example.main.payload.CreatePostDto;
import com.example.main.payload.PostResponseDto;
import com.example.main.reposetry.PostRepository;

import com.example.main.service.Interface.PostService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/community/posts")
public class PostController {

    private final PostService postService;
    private final PostRepository postRepository;
    private final ObjectMapper objectMapper;



    public PostController(
            PostService postService,
            PostRepository postRepository, ObjectMapper objectMapper) {
        this.postService = postService;
        this.postRepository = postRepository;
        this.objectMapper = objectMapper;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PostResponseDto> createPost(
            @RequestPart("post") String postJson,
            @RequestPart(value = "images", required = false)
            List<MultipartFile> images) throws Exception {

        CreatePostDto dto =
                objectMapper.readValue(postJson, CreatePostDto.class);

        return ResponseEntity.status(201)
                .body(postService.createPost(dto, images));
    }

    @GetMapping
    public ResponseEntity<List<PostResponseDto>> getAllPosts() {
        return ResponseEntity.ok(postService.getAllPosts());
    }

    @PutMapping("/{postId}")
    public ResponseEntity<PostResponseDto> updatePost(
            @PathVariable Long postId,
            @Valid @RequestBody CreatePostDto dto) {

        return ResponseEntity.ok(
                postService.updatePost(postId, dto));
    }

    @DeleteMapping("/{postId}")
    public ResponseEntity<Void> deletePost(
            @PathVariable Long postId) {

        postService.deletePost(postId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{postId}/images/{imageId}")
    public ResponseEntity<byte[]> getPostImage(
            @PathVariable Long postId,
            @PathVariable Long imageId) {

        Post post = postRepository.findById(postId)
                .orElseThrow(() ->
                        new org.springframework.web.server.ResponseStatusException(
                                org.springframework.http.HttpStatus.NOT_FOUND));

        PostImage image = post.getImages().stream()
                .filter(img -> img.getId().equals(imageId))
                .findFirst()
                .orElseThrow(() ->
                        new org.springframework.web.server.ResponseStatusException(
                                org.springframework.http.HttpStatus.NOT_FOUND));

        MediaType mediaType = MediaType.parseMediaType(image.getContentType());

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CACHE_CONTROL, "public, max-age=3600")
                .body(image.getImageData());
    }

    @GetMapping("/my-posts")
    public ResponseEntity<List<PostResponseDto>> getMyPosts() {

        return ResponseEntity.ok(postService.getMyPosts());
    }

}