package com.booknest.controller;
import com.booknest.entity.Book;import com.booknest.repository.BookRepository;import jakarta.validation.Valid;import jakarta.validation.constraints.*;import org.springframework.http.*;import org.springframework.web.bind.annotation.*;import java.math.BigDecimal;import java.util.*;
@RestController @RequestMapping("/api")
public class BookController {
 private final BookRepository books;public BookController(BookRepository b){books=b;}
 @GetMapping("/books") public List<Book> list(){return books.findByActiveTrueOrderByIdDesc();}
 @GetMapping("/books/{id}") public ResponseEntity<Book> detail(@PathVariable Long id){return books.findById(id).filter(b->Boolean.TRUE.equals(b.getActive())).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());}
 @GetMapping("/admin/books") public List<Book> adminList(){return books.findAll();}
 @PostMapping("/admin/books") public ResponseEntity<Book> create(@Valid @RequestBody BookRequest r){return ResponseEntity.status(201).body(books.save(r.toBook(new Book())));}
 @PutMapping("/admin/books/{id}") public ResponseEntity<Book> update(@PathVariable Long id,@Valid @RequestBody BookRequest r){return books.findById(id).map(b->ResponseEntity.ok(books.save(r.toBook(b)))).orElse(ResponseEntity.notFound().build());}
 @DeleteMapping("/admin/books/{id}") public ResponseEntity<Void> delete(@PathVariable Long id){return books.findById(id).map(b->{b.setActive(false);books.save(b);return ResponseEntity.noContent().<Void>build();}).orElse(ResponseEntity.notFound().build());}
 public record BookRequest(@NotBlank String title,@NotBlank String author,@NotBlank String category,@NotNull @DecimalMin("0") BigDecimal price,BigDecimal oldPrice,String description,String cover,Double rating,Integer reviews,@Min(0) Integer stock){Book toBook(Book b){b.setTitle(title);b.setAuthor(author);b.setCategory(category);b.setPrice(price);b.setOldPrice(oldPrice);b.setDescription(description);b.setCover(cover);b.setRating(rating==null?0:rating);b.setReviews(reviews==null?0:reviews);b.setStock(stock==null?0:stock);b.setActive(true);return b;}}
}
