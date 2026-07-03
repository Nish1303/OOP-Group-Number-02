package com.oopgroup02.socialmedia.repository;

import com.oopgroup02.socialmedia.model.Post;
import com.oopgroup02.socialmedia.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    List<Post> findByAuthorInOrderByCreatedAtDesc(Collection<User> authors);

    long countByAuthor(User author);
}
