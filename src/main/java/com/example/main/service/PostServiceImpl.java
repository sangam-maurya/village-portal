
package com.example.main.service;

import com.example.main.entity.Post;
import com.example.main.entity.PostImage;
import com.example.main.entity.VillageUserSignup;
import com.example.main.payload.CreatePostDto;
import com.example.main.payload.PostResponseDto;
import com.example.main.reposetry.PostRepository;
import com.example.main.reposetry.VillageUserSignupRepository;
import org.springframework.transaction.annotation.Transactional;
import com.example.main.service.Interface.PostService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;

@Service
public class PostServiceImpl implements PostService {

    private final PostRepository postRepository;
    private final VillageUserSignupRepository userRepository;

    public PostServiceImpl(
            PostRepository postRepository,
            VillageUserSignupRepository userRepository) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }

    private VillageUserSignup getLoggedInUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication.getPrincipal().equals("anonymousUser")) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Please login first");
        }

        String username = authentication.getName();

        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));
    }

    @Override
    @Transactional
    public PostResponseDto createPost(
            CreatePostDto dto,
            List<MultipartFile> images) {

        if ((dto.getContent() == null || dto.getContent().isBlank())
                && (images == null || images.isEmpty())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Post must contain text or at least one image");
        }

        if (images != null && images.size() > 5) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Maximum 5 images allowed");
        }

        Post post = new Post();
        post.setContent(dto.getContent());
        post.setUser(getLoggedInUser());

        if (images != null) {
            for (MultipartFile file : images) {

                if (file.isEmpty()) {
                    continue;
                }

                if (file.getSize() > 5 * 1024 * 1024) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Each image must be below 5 MB");
                }

                String contentType = file.getContentType();

                if (contentType == null ||
                        !List.of("image/jpeg", "image/png", "image/webp")
                                .contains(contentType)) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Only JPG, PNG and WEBP images are allowed");
                }

                try {
                    PostImage image = new PostImage();
                    image.setFileName(file.getOriginalFilename());
                    image.setContentType(contentType);
                    image.setImageData(file.getBytes());

                    post.addImage(image);

                } catch (IOException e) {
                    throw new ResponseStatusException(
                            HttpStatus.INTERNAL_SERVER_ERROR,
                            "Unable to process image");
                }
            }
        }

        Post savedPost = postRepository.save(post);

        return convertToDto(savedPost);
    }

    @Override
    @Transactional
    public List<PostResponseDto> getAllPosts() {

        return postRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    @Override
    @Transactional
    public PostResponseDto updatePost(
            Long postId,
            CreatePostDto dto) {

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Post not found"));

        VillageUserSignup currentUser = getLoggedInUser();

        if (!post.getUser().getId().equals(currentUser.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only edit your own post");
        }

        if (dto.getContent() == null || dto.getContent().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Post content cannot be empty");
        }

        post.setContent(dto.getContent());

        return convertToDto(postRepository.save(post));
    }

    @Override
    @Transactional
    public void deletePost(Long postId) {

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Post not found"));

        VillageUserSignup currentUser = getLoggedInUser();

        if (!post.getUser().getId().equals(currentUser.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only delete your own post");
        }

        postRepository.delete(post);
    }

    private PostResponseDto convertToDto(Post post) {

        PostResponseDto dto = new PostResponseDto();

        dto.setId(post.getId());
        dto.setContent(post.getContent());

        dto.setUserId(post.getUser().getId());
        dto.setFullName(post.getUser().getFullName());
        dto.setUsername(post.getUser().getUsername());

        if (post.getUser().getProfileImage() != null) {
            dto.setProfileImageUrl(
                    "/api/v1/community/users/" +
                    post.getUser().getId() + "/profile-image");
        }

        dto.setImageUrls(
                post.getImages().stream()
                        .map(image -> "/api/v1/community/posts/" +
                                post.getId() + "/images/" + image.getId())
                        .toList()
        );

        dto.setCreatedAt(post.getCreatedAt());
        dto.setUpdatedAt(post.getUpdatedAt());

        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PostResponseDto> getMyPosts() {

        VillageUserSignup user = getLoggedInUser();

        return postRepository
                .findAllByUser_IdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::convertToDto)
                .toList();
    }

}
