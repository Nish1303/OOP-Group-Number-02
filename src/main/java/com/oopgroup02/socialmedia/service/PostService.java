package com.oopgroup02.socialmedia.service;

import com.oopgroup02.socialmedia.dto.PostForm;
import com.oopgroup02.socialmedia.dto.PostView;
import com.oopgroup02.socialmedia.model.Post;
import com.oopgroup02.socialmedia.model.User;
import com.oopgroup02.socialmedia.repository.PostLikeRepository;
import com.oopgroup02.socialmedia.repository.PostRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final PostLikeRepository postLikeRepository;
    private final FriendService friendService;

    public PostService(PostRepository postRepository,
                       PostLikeRepository postLikeRepository,
                       FriendService friendService) {
        this.postRepository = postRepository;
        this.postLikeRepository = postLikeRepository;
        this.friendService = friendService;
    }

    @Transactional
    public Post createPost(PostForm form, User author) {
        Post post = new Post(form.getContent().trim(), author);
        return postRepository.save(post);
    }

    /**
     * Builds the home feed: the current user's posts merged with their
     * friends' posts, sorted newest first, with like data attached.
     */
    @Transactional(readOnly = true)
    public List<PostView> getHomeFeed(User currentUser) {
        List<User> authors = new ArrayList<>(friendService.getFriends(currentUser));
        authors.add(currentUser);

        List<Post> posts = postRepository.findByAuthorInOrderByCreatedAtDesc(authors);

        Set<Long> likedPostIds = postLikeRepository.findByUser(currentUser)
                .stream()
                .map(like -> like.getPost().getId())
                .collect(Collectors.toSet());

        return posts.stream()
                .map(post -> new PostView(
                        post.getId(),
                        post.getAuthor().getFullName(),
                        post.getContent(),
                        post.getCreatedAt(),
                        postLikeRepository.countByPost(post),
                        likedPostIds.contains(post.getId())
                ))
                .collect(Collectors.toList());
    }
}
