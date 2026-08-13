package com.helpdesk.helpdesk_backend.controller;

import com.helpdesk.helpdesk_backend.entity.Comment;
import com.helpdesk.helpdesk_backend.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets/{ticketId}/comments")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @PostMapping
    public Comment addComment(@PathVariable Long ticketId, @RequestBody Comment comment) {
        return commentService.addComment(comment);
    }

    @GetMapping
    public List<Comment> getCommentsByTicketId(@PathVariable Long ticketId) {
        return commentService.getCommentsByTicketId(ticketId);
    }
}