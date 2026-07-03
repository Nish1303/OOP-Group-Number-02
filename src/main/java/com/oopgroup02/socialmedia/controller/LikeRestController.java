package com.oopgroup02.socialmedia.controller;

import com.oopgroup02.socialmedia.dto.LikeResponse;
import com.oopgroup02.socialmedia.model.User;
import com.oopgroup02.socialmedia.service.LikeService;
import com.oopgroup02.socialmedia.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

/**
 * REST endpoint consumed via fetch() from the feed page so the
 * like count updates without a full page reload (AJAX requirement).
 */
@RestController
@RequestMapping("/api/posts")
public class LikeRestController {

    private final LikeService likeService;
    private final UserService userService;

    public LikeRestController(LikeService likeService, UserService userService) {
        this.likeService = likeService;
        this.userService = userService;
    }

    @PostMapping("/{postId}/like")
    public ResponseEntity<LikeResponse> toggleLike(@PathVariable Long postId, Principal principal) {
        User currentUser = userService.getByEmail(principal.getName());
        return ResponseEntity.ok(likeService.toggleLike(postId, currentUser));
    }
}
