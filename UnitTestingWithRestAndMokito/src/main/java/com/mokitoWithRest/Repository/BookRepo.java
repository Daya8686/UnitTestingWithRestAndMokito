package com.mokitoWithRest.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mokitoWithRest.entity.Book;

@Repository
public interface BookRepo extends JpaRepository<Book, Long> {

}
