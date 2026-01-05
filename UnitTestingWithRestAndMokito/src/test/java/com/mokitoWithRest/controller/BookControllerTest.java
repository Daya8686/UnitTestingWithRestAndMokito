package com.mokitoWithRest.controller;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.mokitoWithRest.Repository.BookRepo;
import com.mokitoWithRest.entity.Book;
import com.mokitoWithRest.exception.BookServiceExceptionHandler;
import com.mokitoWithRest.exception.GlobalExceptionHandler;



@ExtendWith(MockitoExtension.class)
class BookControllerTest {
	
	private MockMvc mockMvc;
	
	ObjectMapper objectMapper = new ObjectMapper();
	ObjectWriter objectWriter= objectMapper.writer();
	
	@Mock
	private BookRepo bookRepo;
	
	@InjectMocks
	private BookController bookController;
	
	
	@BeforeEach
	void setUp() {
		mockMvc=MockMvcBuilders.standaloneSetup(bookController)
				.setControllerAdvice(new GlobalExceptionHandler()).build();
		
	}
	
	Book book_1 = new Book(1L,"Amazing river ganga","Beauty of ganga river",4);
	Book book_2 = new Book(2L,"A Tree a Life","Plant trees for life",3);
	Book book_3 = new Book(3L,"Polution and population","Issues faced with P&P",2);

	@Test
	void getAllBooksAvailable_success() throws Exception {
		List<Book> booksList=new ArrayList<>(Arrays.asList(book_1,book_2,book_3));
		
		when(bookController.getAllBooksAvaialable()).thenReturn(booksList);
		
		mockMvc.perform(get("/book"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].bookId").value(1L))
				.andExpect(jsonPath("$[0].bookName").value("Amazing river ganga"))
				.andExpect(jsonPath("$[1].bookId").value(2L))
				.andExpect(jsonPath("$[1].bookName").value("A Tree a Life"));
	}
	
	@Test
	void getBooksAvailable_failed_notFound() throws Exception {
		
		when(bookRepo.findAll()).thenReturn(null);
		
		mockMvc.perform(get("/book")
				.accept(MediaType.APPLICATION_JSON))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.error").value("Books are not available."));
			   
	}
	
	
	@Test
	void getABookById_success() throws Exception {
		
		when(bookRepo.findById(2L)).thenReturn(Optional.of(book_2));
		
		mockMvc.perform(get("/book/2"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.bookName").value("A Tree a Life"));
	}
	

	@Test
	void getABookById_Fail() throws Exception {
		
		when(bookRepo.findById(4L)).thenReturn(Optional.empty());
		
		mockMvc.perform(get("/book/4")
				.accept(MediaType.APPLICATION_JSON))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("Book Id is wrong"));
		
	}
	
	@Test
	void addBook_success() throws Exception{
		Book book = Book.builder().bookId(4L)
								.bookName("A Little life")
								.description("Life is all about life")
								.rating(4).build();
		when(bookRepo.save(book)).thenReturn(book);
		String bookJson = objectWriter.writeValueAsString(book);
		
		mockMvc.perform(post("/book").contentType(MediaType.APPLICATION_JSON)
				.accept(MediaType.APPLICATION_JSON)
				.content(bookJson))
		
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.bookId").value("4"))
				.andExpect(jsonPath("$.bookName").value("A Little life"));
				
				
	}
	@Test
	void updateBook_NullAsInput_fail() throws Exception{
		Book book = null;		
		String bookJson = "null";
		
		mockMvc.perform(put("/book")
				.contentType(MediaType.APPLICATION_JSON)
				.accept(MediaType.APPLICATION_JSON)
				.content(bookJson))
		.andExpect(status().isBadRequest())
		.andExpect(jsonPath("$.error").value("Book Id or Book is not Empty"));
	}
	
	@Test
	void updateBook_BookIdAsNull_fail() throws Exception{
		Book book=Book.builder().bookName("Little Bird").description("Flying bird").rating(5).build();
		
		String bookJson = objectWriter.writeValueAsString(book);
		mockMvc.perform(put("/book")
				.contentType(MediaType.APPLICATION_JSON)
				.accept(MediaType.APPLICATION_JSON)
				.content(bookJson))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.error").value("Book Id or Book is not Empty"));
	}
	@Test
	void updateBook_BookIdWithWrongId_fail() throws Exception{
		Book book = Book.builder().bookId(8L).bookName("Little Bird").description("Flying bird").rating(5).build();
		
		String bookJson = objectWriter.writeValueAsString(book);
		mockMvc.perform(put("/book")
				.contentType(MediaType.APPLICATION_JSON)
				.accept(MediaType.APPLICATION_JSON)
				.content(bookJson))
		.andExpect(status().isNotFound())
		.andExpect(jsonPath("$.error").value("Book with provided Id is not found"));
		
	}
	
	@Test
	void updateBook_ValidInput_success() throws Exception{
		Book book = Book.builder().bookId(1L).bookName("Little Bird").description("Flying bird").rating(5).build();
		
		
		when(bookRepo.findById(1L)).thenReturn(Optional.of(book));
		when(bookRepo.save(book)).thenReturn(book);
		
		String bookJson = objectWriter.writeValueAsString(book);
		mockMvc.perform(put("/book")
				.contentType(MediaType.APPLICATION_JSON)
				.accept(MediaType.APPLICATION_JSON)
				.content(bookJson))
		.andExpect(status().isOk())
		.andExpect(jsonPath("$.bookId").value("1"))
		.andExpect(jsonPath("$.bookName").value("Little Bird"));
	}
	
	@Test
	void deleteBook_success()throws Exception{
		when(bookRepo.findById(1L)).thenReturn(Optional.of(book_1));
		
		String bookJson = objectWriter.writeValueAsString(book_1);
		doNothing().when(bookRepo).deleteById(1L);
		mockMvc.perform(delete("/book/1")
				.contentType(MediaType.APPLICATION_JSON)
				.accept(MediaType.APPLICATION_JSON)
				.content(bookJson))
		.andExpect(status().isOk())
		.andExpect(content().string("Success"));
		
	}
}
