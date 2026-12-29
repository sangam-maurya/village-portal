package com.example.main.service.Interface;

import com.example.main.payload.CreatePostDto;
import com.example.main.payload.PostResponseDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface PostService {

    PostResponseDto createPost(
        CreatePostDto dto,
        List<MultipartFile> images
    );

    List<PostResponseDto> getAllPosts();

    PostResponseDto updatePost(Long postId, CreatePostDto dto);

    void deletePost(Long postId);

    List<PostResponseDto> getMyPosts();

}