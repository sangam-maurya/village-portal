package com.example.main.service.Interface;

import com.example.main.payload.CommentResponseDto;
import com.example.main.payload.CreateCommentDto;

import java.util.List;

public interface PostCommentService {

    CommentResponseDto createComment(
            Long postId, CreateCommentDto dto);

    List<CommentResponseDto> getComments(Long postId);

    CommentResponseDto updateComment(
            Long commentId, CreateCommentDto dto);

    void deleteComment(Long commentId);
}
