package com.oopgroup02.socialmedia.repository;

import com.oopgroup02.socialmedia.model.FriendRequest;
import com.oopgroup02.socialmedia.model.RequestStatus;
import com.oopgroup02.socialmedia.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FriendRequestRepository extends JpaRepository<FriendRequest, Long> {

    Optional<FriendRequest> findBySenderAndReceiver(User sender, User receiver);

    List<FriendRequest> findByReceiverAndStatus(User receiver, RequestStatus status);

    List<FriendRequest> findBySenderAndStatus(User sender, RequestStatus status);

    @Query("SELECT fr FROM FriendRequest fr " +
           "WHERE (fr.sender = :user OR fr.receiver = :user) AND fr.status = :status")
    List<FriendRequest> findAllInvolvingUserWithStatus(@Param("user") User user,
                                                       @Param("status") RequestStatus status);

    @Query("SELECT fr FROM FriendRequest fr " +
           "WHERE ((fr.sender = :a AND fr.receiver = :b) OR (fr.sender = :b AND fr.receiver = :a)) " +
           "AND fr.status IN (com.oopgroup02.socialmedia.model.RequestStatus.PENDING, " +
           "com.oopgroup02.socialmedia.model.RequestStatus.ACCEPTED)")
    Optional<FriendRequest> findActiveBetween(@Param("a") User a, @Param("b") User b);
}
