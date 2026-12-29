
package com.example.main.service;

import com.example.main.entity.Post;
import com.example.main.entity.PostLike;
import com.example.main.entity.VillageUserSignup;
import com.example.main.payload.PostLikeResponseDto;
import com.example.main.reposetry.PostLikeRepository;
import com.example.main.reposetry.PostRepository;
import com.example.main.reposetry.VillageUserSignupRepository;

import com.example.main.service.Interface.NotificationService;
import com.example.main.service.Interface.PostLikeService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostLikeServiceImpl implements PostLikeService {

    private final PostLikeRepository postLikeRepository;
    private final PostRepository postRepository;
    private final VillageUserSignupRepository userRepository;
    private final NotificationService notificationService;

    public PostLikeServiceImpl(
            PostLikeRepository postLikeRepository,
            PostRepository postRepository,
            VillageUserSignupRepository userRepository, NotificationService notificationService) {

        this.postLikeRepository = postLikeRepository;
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

            throw new RuntimeException("User is not authenticated");
        }

        String username = authentication.getName();

        return userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException("Logged-in user not found"));
    }

    @Override
    @Transactional
    public PostLikeResponseDto likePost(Long postId) {

        VillageUserSignup user = getLoggedInUser();

        Post post = postRepository.findById(postId)
                .orElseThrow(() ->
                        new RuntimeException("Post not found"));

        boolean alreadyLiked =
                postLikeRepository.existsByPost_IdAndUser_Id(
                        postId, user.getId());

        if (!alreadyLiked) {

            PostLike postLike = new PostLike();

            postLike.setPost(post);
            postLike.setUser(user);

            postLikeRepository.save(postLike);

            if (!post.getUser().getId().equals(user.getId())) {

                notificationService.createNotification(
                        post.getUser(),
                        "New Like",
                        user.getFullName() + " liked your post."
                );
            }
        }

            return buildResponse(postId, user.getId());
    }

    @Override
    @Transactional
    public PostLikeResponseDto unlikePost(Long postId) {

        VillageUserSignup user = getLoggedInUser();

        Post post = postRepository.findById(postId)
                .orElseThrow(() ->
                        new RuntimeException("Post not found"));

        postLikeRepository
                .findByPost_IdAndUser_Id(postId, user.getId())
                .ifPresent(postLikeRepository::delete);

        return buildResponse(postId, user.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public PostLikeResponseDto getLikeStatus(Long postId) {

        VillageUserSignup user = getLoggedInUser();

        postRepository.findById(postId)
                .orElseThrow(() ->
                        new RuntimeException("Post not found"));

        return buildResponse(postId, user.getId());
    }

    private PostLikeResponseDto buildResponse(
            Long postId, Long userId) {

        PostLikeResponseDto response = new PostLikeResponseDto();

        response.setPostId(postId);

        response.setLikeCount(
                postLikeRepository.countByPost_Id(postId));

        response.setLikedByCurrentUser(
                postLikeRepository.existsByPost_IdAndUser_Id(
                        postId, userId));

        return response;
    }
}
