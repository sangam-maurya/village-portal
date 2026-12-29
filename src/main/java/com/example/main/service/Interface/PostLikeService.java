package com.example.main.service.Interface;

import com.example.main.payload.PostLikeResponseDto;

public interface PostLikeService {

    PostLikeResponseDto likePost(Long postId);

    PostLikeResponseDto unlikePost(Long postId);

    PostLikeResponseDto getLikeStatus(Long postId);
}
