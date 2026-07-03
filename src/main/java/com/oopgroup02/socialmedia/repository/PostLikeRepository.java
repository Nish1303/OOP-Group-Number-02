package com.oopgroup02.socialmedia.repository;

import com.oopgroup02.socialmedia.model.Post;
import com.oopgroup02.socialmedia.model.PostLike;
import com.oopgroup02.socialmedia.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PostLikeRepository extends JpaRepository<PostLike, Long> {

    Optional<PostLike> findByUserAndPost(User user, Post post);

    boolean existsByUserAndPost(User user, Post post);

    long countByPost(Post post);

    List<PostLike> findByUser(User user);
}
