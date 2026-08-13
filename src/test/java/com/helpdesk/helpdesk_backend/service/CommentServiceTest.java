package com.helpdesk.helpdesk_backend.service;

import com.helpdesk.helpdesk_backend.entity.Comment;
import com.helpdesk.helpdesk_backend.entity.Ticket;
import com.helpdesk.helpdesk_backend.entity.User;
import com.helpdesk.helpdesk_backend.repository.CommentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

    @Mock
    private CommentRepository commentRepository;

    @InjectMocks
    private CommentService commentService;

    private Comment sampleComment;
    private Ticket sampleTicket;
    private User sampleUser;

    @BeforeEach
    void setUp() {
        sampleTicket = new Ticket();
        sampleTicket.setId(1L);

        sampleUser = new User();
        sampleUser.setId(1L);

        sampleComment = new Comment();
        sampleComment.setId(1L);
        sampleComment.setMessage("Looking into this now.");
        sampleComment.setTicket(sampleTicket);
        sampleComment.setUser(sampleUser);
    }

    @Test
    void addComment_savesAndReturnsComment() {
        when(commentRepository.save(any(Comment.class))).thenReturn(sampleComment);

        Comment result = commentService.addComment(sampleComment);

        assertThat(result.getMessage()).isEqualTo("Looking into this now.");
        verify(commentRepository, times(1)).save(sampleComment);
    }

    @Test
    void getCommentsByTicketId_returnsOnlyMatchingComments() {
        Comment otherComment = new Comment();
        otherComment.setId(2L);
        otherComment.setMessage("Different ticket's comment");
        Ticket otherTicket = new Ticket();
        otherTicket.setId(2L);
        otherComment.setTicket(otherTicket);

        when(commentRepository.findAll()).thenReturn(List.of(sampleComment, otherComment));

        List<Comment> result = commentService.getCommentsByTicketId(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getMessage()).isEqualTo("Looking into this now.");
    }
}