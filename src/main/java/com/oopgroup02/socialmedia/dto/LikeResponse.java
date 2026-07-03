package com.oopgroup02.socialmedia.dto;

/**
 * JSON response returned by the like/unlike REST endpoint.
 */
public class LikeResponse {

    private final boolean liked;
    private final long likeCount;

    public LikeResponse(boolean liked, long likeCount) {
        this.liked = liked;
        this.likeCount = likeCount;
    }

    public boolean isLiked() { return liked; }
    public long getLikeCount() { return likeCount; }
}
