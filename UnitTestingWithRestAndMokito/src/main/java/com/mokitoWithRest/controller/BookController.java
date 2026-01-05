package com.mokitoWithRest.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mokitoWithRest.Repository.BookRepo;
import com.mokitoWithRest.entity.Book;
import com.mokitoWithRest.exception.BookServiceExceptionHandler;

@RestController
@RequestMapping("/book")
public class BookController {
	
	
	@Autowired
	private BookRepo bookRepo;
	
	@GetMapping
	public List<Book> getAllBooksAvaialable(){
		 List<Book> books = bookRepo.findAll();
		 if(books==null) {
			 throw new BookServiceExceptionHandler("Books are not available.", HttpStatus.NOT_FOUND);
		 }
		 return books;
	}
	
	@GetMapping("/{bookId}")
	public Book getABookById(@PathVariable Long bookId) {
		 Optional<Book> book = bookRepo.findById(bookId);
		 if(book.isEmpty()) {
			 throw new BookServiceExceptionHandler("Book Id is wrong",HttpStatus.BAD_REQUEST);
		 }
		 return book.get();
	}
	
	@PostMapping
	public Book addBook(@RequestBody Book book) {
		return bookRepo.save(book);
	}
	
	@PutMapping
	public Book updateBook(@RequestBody (required = false) Book book) {
		if(book==null ||book.getBookId()==null) {
			throw new BookServiceExceptionHandler("Book Id or Book is not Empty",HttpStatus.BAD_REQUEST);
		}
		Optional<Book> bookById = bookRepo.findById(book.getBookId());
		if(bookById.isEmpty()) {
			throw new BookServiceExceptionHandler("Book with provided Id is not found",HttpStatus.NOT_FOUND);
		}
		
		return bookRepo.save(book);
	}
	
	@DeleteMapping("/{bookId}")
	public ResponseEntity<?> deleteBookById(@PathVariable Long bookId){
		Optional<Book> book = bookRepo.findById(bookId);
		if(book.isEmpty()) {
			throw new BookServiceExceptionHandler("Book Id is wrong", HttpStatus.BAD_REQUEST);
		}
		bookRepo.deleteById(book.get().getBookId());
		return ResponseEntity.status(HttpStatus.OK).body("Success");
	}

}
