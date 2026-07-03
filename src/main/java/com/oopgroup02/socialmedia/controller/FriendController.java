package com.oopgroup02.socialmedia.controller;

import com.oopgroup02.socialmedia.exception.FriendRequestException;
import com.oopgroup02.socialmedia.model.User;
import com.oopgroup02.socialmedia.service.FriendService;
import com.oopgroup02.socialmedia.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class FriendController {

    private static final int PAGE_SIZE = 10;

    private final FriendService friendService;
    private final UserService userService;

    public FriendController(FriendService friendService, UserService userService) {
        this.friendService = friendService;
        this.userService = userService;
    }

    @GetMapping("/users")
    public String userDirectory(@RequestParam(defaultValue = "0") int page,
                                Model model,
                                Principal principal) {
        User currentUser = userService.getByEmail(principal.getName());
        Page<User> users = userService.getDirectory(currentUser, Math.max(page, 0), PAGE_SIZE);

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("usersPage", users);
        model.addAttribute("connectedIds", friendService.getConnectedUserIds(currentUser));
        return "users";
    }

    @PostMapping("/friends/request/{userId}")
    public String sendRequest(@PathVariable Long userId,
                              @RequestParam(defaultValue = "0") int page,
                              Principal principal,
                              RedirectAttributes redirectAttributes) {
        User currentUser = userService.getByEmail(principal.getName());
        try {
            User receiver = userService.getById(userId);
            friendService.sendRequest(currentUser, receiver);
            redirectAttributes.addFlashAttribute("success", "Friend request sent");
        } catch (FriendRequestException | IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/users?page=" + page;
    }

    @GetMapping("/friends/requests")
    public String requests(Model model, Principal principal) {
        User currentUser = userService.getByEmail(principal.getName());
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("incoming", friendService.getIncomingRequests(currentUser));
        model.addAttribute("outgoing", friendService.getOutgoingRequests(currentUser));
        return "requests";
    }

    @PostMapping("/friends/accept/{requestId}")
    public String accept(@PathVariable Long requestId,
                         Principal principal,
                         RedirectAttributes redirectAttributes) {
        User currentUser = userService.getByEmail(principal.getName());
        try {
            friendService.acceptRequest(requestId, currentUser);
            redirectAttributes.addFlashAttribute("success", "Friend request accepted");
        } catch (FriendRequestException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/friends/requests";
    }

    @PostMapping("/friends/decline/{requestId}")
    public String decline(@PathVariable Long requestId,
                          Principal principal,
                          RedirectAttributes redirectAttributes) {
        User currentUser = userService.getByEmail(principal.getName());
        try {
            friendService.declineRequest(requestId, currentUser);
            redirectAttributes.addFlashAttribute("success", "Friend request declined");
        } catch (FriendRequestException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/friends/requests";
    }

    @GetMapping("/friends")
    public String friends(Model model, Principal principal) {
        User currentUser = userService.getByEmail(principal.getName());
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("friends", friendService.getFriends(currentUser));
        return "friends";
    }
}
