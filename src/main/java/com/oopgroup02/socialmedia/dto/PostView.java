package com.oopgroup02.socialmedia.dto;

import java.time.LocalDateTime;

/**
 * Read-only view model combining a post with its like information
 * for rendering in the feed.
 */
public class PostView {

    private final Long id;
    private final String authorName;
    private final String content;
    private final LocalDateTime createdAt;
    private final long likeCount;
    private final boolean likedByCurrentUser;

    public PostView(Long id, String authorName, String content,
                    LocalDateTime createdAt, long likeCount, boolean likedByCurrentUser) {
        this.id = id;
        this.authorName = authorName;
        this.content = content;
        this.createdAt = createdAt;
        this.likeCount = likeCount;
        this.likedByCurrentUser = likedByCurrentUser;
    }

    public Long getId() { return id; }
    public String getAuthorName() { return authorName; }
    public String getContent() { return content; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public long getLikeCount() { return likeCount; }
    public boolean isLikedByCurrentUser() { return likedByCurrentUser; }
}
