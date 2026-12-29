
package com.example.main.reposetry;

import com.example.main.entity.PostComment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PostCommentRepository
        extends JpaRepository<PostComment, Long> {

    List<PostComment> findAllByPost_IdOrderByCreatedAtDesc(Long postId);

    long countByPost_Id(Long postId);
}
