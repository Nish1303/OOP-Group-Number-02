package com.oopgroup02.socialmedia.service;

import com.oopgroup02.socialmedia.dto.LikeResponse;
import com.oopgroup02.socialmedia.model.Post;
import com.oopgroup02.socialmedia.model.PostLike;
import com.oopgroup02.socialmedia.model.User;
import com.oopgroup02.socialmedia.repository.PostLikeRepository;
import com.oopgroup02.socialmedia.repository.PostRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class LikeService {

    private final PostLikeRepository postLikeRepository;
    private final PostRepository postRepository;

    public LikeService(PostLikeRepository postLikeRepository, PostRepository postRepository) {
        this.postLikeRepository = postLikeRepository;
        this.postRepository = postRepository;
    }

    /**
     * Toggles the like state of the given post for the given user and
     * returns the new state together with the updated like count.
     */
    @Transactional
    public LikeResponse toggleLike(Long postId, User user) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("Post not found with id: " + postId));

        Optional<PostLike> existing = postLikeRepository.findByUserAndPost(user, post);
        boolean liked;
        if (existing.isPresent()) {
            postLikeRepository.delete(existing.get());
            liked = false;
        } else {
            postLikeRepository.save(new PostLike(user, post));
            liked = true;
        }
        return new LikeResponse(liked, postLikeRepository.countByPost(post));
    }
}
