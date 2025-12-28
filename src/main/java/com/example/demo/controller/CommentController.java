package com.example.demo.controller;

import com.example.demo.model.Comment;
import com.example.demo.repository.BookRepo;
import com.example.demo.repository.CommentRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@CrossOrigin
public class CommentController {
    @Autowired
    private CommentRepo commentRepo;

    @Autowired
    private BookRepo bookRepo;

    @PostMapping("/comment")
    Comment newComment(@RequestBody Comment comment) throws ResponseStatusException {
        if(!bookRepo.existsById(comment.getBookId())){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    String.format("Book with id %d not found", comment.getBookId())
            );
        }
        return commentRepo.save(comment);
    }

    @GetMapping("/comment/{bookId}")
    List<Comment> getAllComments(@PathVariable Long bookId) throws ResponseStatusException{
        if(!bookRepo.existsById(bookId)){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    String.format("Book with id %d not found", bookId)
            );
        }
        return commentRepo.findByBookId(bookId);
    }

    @PutMapping("/comment/{id}")
    Comment updateComment(@RequestBody Comment newComment, @PathVariable Long id) throws ResponseStatusException{
        if(!bookRepo.existsById(newComment.getBookId())){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    String.format("Book with id %d not found", newComment.getBookId())
            );
        }
        return commentRepo.findById(id).map(comment -> {
            comment.setBody(newComment.getBody());
            comment.setEdited(newComment.getEdited());
            comment.setBookId(newComment.getBookId());
            comment.setPublish(newComment.getPublish());
            comment.setRating(newComment.getRating());
            comment.setUser(newComment.getUser());
            return commentRepo.save(comment);
        }).orElseThrow(()->new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                String.format("Comment with id %d not found", id)
        ));
    }

    @DeleteMapping("/comment/{id}")
    String deleteComment(@PathVariable Long id) throws ResponseStatusException{
//        if(!bookRepo.existsById(id)){
//            throw new ResponseStatusException(
//                    HttpStatus.NOT_FOUND,
//                    String.format("Book with id %d not found", id)
//            );
//        }
        if(!commentRepo.existsById(id)){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    String.format("Comment with id %d not found", id)
            );
        }
        commentRepo.deleteById(id);
        return "Deleted comment " + id;
    }
}
