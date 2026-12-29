
package com.example.main.controller;

import com.example.main.payload.PostLikeResponseDto;


import com.example.main.service.Interface.PostLikeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/community/posts")
public class PostLikeController {

    private final PostLikeService postLikeService;

    public PostLikeController(PostLikeService postLikeService) {
        this.postLikeService = postLikeService;
    }

    @PostMapping("/{postId}/like")
    public ResponseEntity<PostLikeResponseDto> likePost(
            @PathVariable Long postId) {

        return ResponseEntity.ok(
                postLikeService.likePost(postId));
    }

    @DeleteMapping("/{postId}/like")
    public ResponseEntity<PostLikeResponseDto> unlikePost(
            @PathVariable Long postId) {

        return ResponseEntity.ok(
                postLikeService.unlikePost(postId));
    }

    @GetMapping("/{postId}/likes")
    public ResponseEntity<PostLikeResponseDto> getLikeStatus(
            @PathVariable Long postId) {

        return ResponseEntity.ok(
                postLikeService.getLikeStatus(postId));
    }
}
