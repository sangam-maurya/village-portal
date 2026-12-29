
package com.example.main.service;

import com.example.main.entity.Post;
import com.example.main.entity.PostComment;
import com.example.main.entity.VillageUserSignup;
import com.example.main.payload.CommentResponseDto;
import com.example.main.payload.CreateCommentDto;
import com.example.main.reposetry.PostCommentRepository;
import com.example.main.reposetry.PostRepository;
import com.example.main.reposetry.VillageUserSignupRepository;

import com.example.main.service.Interface.NotificationService;
import com.example.main.service.Interface.PostCommentService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PostCommentServiceImpl implements PostCommentService {

    private final PostCommentRepository commentRepository;
    private final PostRepository postRepository;
    private final VillageUserSignupRepository userRepository;
    private final NotificationService notificationService;

    public PostCommentServiceImpl(
            PostCommentRepository commentRepository,
            PostRepository postRepository,
            VillageUserSignupRepository userRepository, NotificationService notificationService) {

        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    private VillageUserSignup getLoggedInUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getPrincipal())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "User is not authenticated");
        }

        String username = authentication.getName();

        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Logged-in user not found"));
    }

    @Override
    @Transactional
    public CommentResponseDto createComment(
            Long postId, CreateCommentDto dto) {

        VillageUserSignup user = getLoggedInUser();

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Post not found"));

        PostComment comment = new PostComment();

        comment.setPost(post);
        comment.setUser(user);
        comment.setContent(dto.getContent().trim());

        PostComment savedComment =
                commentRepository.save(comment);
        // Notify post owner
        if (!post.getUser().getId().equals(user.getId())) {

            notificationService.createNotification(
                    post.getUser(),
                    "New Comment",
                    user.getFullName() + " commented on your post."
            );
        }
        return convertToDto(savedComment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommentResponseDto> getComments(Long postId) {

        postRepository.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Post not found"));

        return commentRepository
                .findAllByPost_IdOrderByCreatedAtDesc(postId)
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    @Override
    @Transactional
    public CommentResponseDto updateComment(
            Long commentId, CreateCommentDto dto) {

        VillageUserSignup user = getLoggedInUser();

        PostComment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Comment not found"));

        if (!comment.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only update your own comment");
        }

        comment.setContent(dto.getContent().trim());

        return convertToDto(comment);
    }

    @Override
    @Transactional
    public void deleteComment(Long commentId) {

        VillageUserSignup user = getLoggedInUser();

        PostComment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Comment not found"));

        if (!comment.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only delete your own comment");
        }

        commentRepository.delete(comment);
    }

    private CommentResponseDto convertToDto(PostComment comment) {

        CommentResponseDto dto = new CommentResponseDto();

        dto.setId(comment.getId());
        dto.setPostId(comment.getPost().getId());
        dto.setUserId(comment.getUser().getId());
        dto.setFullName(comment.getUser().getFullName());
        dto.setUsername(comment.getUser().getUsername());
        dto.setContent(comment.getContent());
        dto.setCreatedAt(comment.getCreatedAt());
        dto.setUpdatedAt(comment.getUpdatedAt());

        return dto;
    }
}
