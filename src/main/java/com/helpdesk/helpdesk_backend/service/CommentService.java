package com.helpdesk.helpdesk_backend.service;

import com.helpdesk.helpdesk_backend.entity.Comment;
import com.helpdesk.helpdesk_backend.repository.CommentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentService {

    @Autowired
    private CommentRepository commentRepository;

    public Comment addComment(Comment comment) {
        return commentRepository.save(comment);
    }

    public List<Comment> getCommentsByTicketId(Long ticketId) {
        return commentRepository.findAll().stream()
                .filter(c -> c.getTicket().getId().equals(ticketId))
                .toList();
    }
}