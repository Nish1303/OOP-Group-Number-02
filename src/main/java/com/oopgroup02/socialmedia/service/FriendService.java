package com.oopgroup02.socialmedia.service;

import com.oopgroup02.socialmedia.exception.FriendRequestException;
import com.oopgroup02.socialmedia.model.FriendRequest;
import com.oopgroup02.socialmedia.model.RequestStatus;
import com.oopgroup02.socialmedia.model.User;
import com.oopgroup02.socialmedia.repository.FriendRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class FriendService {

    private final FriendRequestRepository friendRequestRepository;

    public FriendService(FriendRequestRepository friendRequestRepository) {
        this.friendRequestRepository = friendRequestRepository;
    }

    @Transactional
    public void sendRequest(User sender, User receiver) {
        if (Objects.equals(sender.getId(), receiver.getId())) {
            throw new FriendRequestException("You cannot send a friend request to yourself");
        }
        friendRequestRepository.findActiveBetween(sender, receiver).ifPresent(existing -> {
            if (existing.getStatus() == RequestStatus.ACCEPTED) {
                throw new FriendRequestException("You are already friends with this user");
            }
            throw new FriendRequestException("A friend request between you and this user is already pending");
        });
        friendRequestRepository.save(new FriendRequest(sender, receiver));
    }

    @Transactional
    public void acceptRequest(Long requestId, User currentUser) {
        FriendRequest request = getPendingRequestForReceiver(requestId, currentUser);
        request.setStatus(RequestStatus.ACCEPTED);
        friendRequestRepository.save(request);
    }

    @Transactional
    public void declineRequest(Long requestId, User currentUser) {
        FriendRequest request = getPendingRequestForReceiver(requestId, currentUser);
        request.setStatus(RequestStatus.DECLINED);
        friendRequestRepository.save(request);
    }

    private FriendRequest getPendingRequestForReceiver(Long requestId, User currentUser) {
        FriendRequest request = friendRequestRepository.findById(requestId)
                .orElseThrow(() -> new FriendRequestException("Friend request not found"));
        if (!Objects.equals(request.getReceiver().getId(), currentUser.getId())) {
            throw new FriendRequestException("You can only respond to requests sent to you");
        }
        if (request.getStatus() != RequestStatus.PENDING) {
            throw new FriendRequestException("This request has already been handled");
        }
        return request;
    }

    @Transactional(readOnly = true)
    public List<FriendRequest> getIncomingRequests(User user) {
        return friendRequestRepository.findByReceiverAndStatus(user, RequestStatus.PENDING);
    }

    @Transactional(readOnly = true)
    public List<FriendRequest> getOutgoingRequests(User user) {
        return friendRequestRepository.findBySenderAndStatus(user, RequestStatus.PENDING);
    }

    @Transactional(readOnly = true)
    public List<User> getFriends(User user) {
        return friendRequestRepository
                .findAllInvolvingUserWithStatus(user, RequestStatus.ACCEPTED)
                .stream()
                .map(fr -> Objects.equals(fr.getSender().getId(), user.getId())
                        ? fr.getReceiver()
                        : fr.getSender())
                .collect(Collectors.toList());
    }

    /**
     * Returns the ids of every user with whom the given user has a pending
     * or accepted request (in either direction). Used by the user directory
     * to decide whether the "Add Friend" button should be shown.
     */
    @Transactional(readOnly = true)
    public Set<Long> getConnectedUserIds(User user) {
        Set<Long> ids = friendRequestRepository
                .findAllInvolvingUserWithStatus(user, RequestStatus.ACCEPTED)
                .stream()
                .map(fr -> Objects.equals(fr.getSender().getId(), user.getId())
                        ? fr.getReceiver().getId()
                        : fr.getSender().getId())
                .collect(Collectors.toSet());

        friendRequestRepository.findBySenderAndStatus(user, RequestStatus.PENDING)
                .forEach(fr -> ids.add(fr.getReceiver().getId()));
        friendRequestRepository.findByReceiverAndStatus(user, RequestStatus.PENDING)
                .forEach(fr -> ids.add(fr.getSender().getId()));

        return ids;
    }
}
