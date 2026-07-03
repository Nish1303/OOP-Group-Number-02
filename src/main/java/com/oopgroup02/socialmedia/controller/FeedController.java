package com.oopgroup02.socialmedia.controller;

import com.oopgroup02.socialmedia.dto.PostForm;
import com.oopgroup02.socialmedia.model.User;
import com.oopgroup02.socialmedia.service.PostService;
import com.oopgroup02.socialmedia.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.security.Principal;

@Controller
public class FeedController {

    private final PostService postService;
    private final UserService userService;

    public FeedController(PostService postService, UserService userService) {
        this.postService = postService;
        this.userService = userService;
    }

    @GetMapping("/feed")
    public String feed(Model model, Principal principal) {
        User currentUser = userService.getByEmail(principal.getName());
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("posts", postService.getHomeFeed(currentUser));
        if (!model.containsAttribute("postForm")) {
            model.addAttribute("postForm", new PostForm());
        }
        return "feed";
    }

    @PostMapping("/posts")
    public String createPost(@Valid @ModelAttribute("postForm") PostForm form,
                             BindingResult bindingResult,
                             Model model,
                             Principal principal) {
        User currentUser = userService.getByEmail(principal.getName());
        if (bindingResult.hasErrors()) {
            model.addAttribute("currentUser", currentUser);
            model.addAttribute("posts", postService.getHomeFeed(currentUser));
            return "feed";
        }
        postService.createPost(form, currentUser);
        return "redirect:/feed";
    }
}
