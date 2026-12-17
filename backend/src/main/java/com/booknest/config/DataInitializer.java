package com.booknest.config;

import com.booknest.entity.*;
import com.booknest.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.math.BigDecimal;

@Configuration
public class DataInitializer {
    @Value("${ADMIN_EMAIL:}")
    private String adminEmail;
    @Value("${ADMIN_PASSWORD:}")
    private String adminPassword;

    @Bean
    CommandLineRunner seed(UserRepository users, BookRepository books, PasswordEncoder encoder) {
        return args -> {
            java.util.Set<String> seeded = new java.util.HashSet<>();
            if (adminEmail != null && !adminEmail.isBlank() && adminPassword != null && !adminPassword.isBlank()
                    && !users.existsByEmailIgnoreCase(adminEmail)) {
                AppUser a = new AppUser();
                a.setName("BookNest Administrator");
                a.setEmail(adminEmail.toLowerCase());
                a.setPassword(encoder.encode(adminPassword));
                a.setRole(Role.ADMIN);
                users.save(a);
            }
            if (books.count() == 0) {
                String[][] data = {
                        { "Nhà Giả Kim", "Paulo Coelho", "Văn học", "89000", "120000",
                                "Một câu chuyện về hành trình theo đuổi ước mơ.",
                                "https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=600" },
                        { "Đắc Nhân Tâm", "Dale Carnegie", "Kỹ năng sống", "76000", "99000",
                                "Những nguyên tắc giao tiếp và xây dựng mối quan hệ.",
                                "https://images.unsplash.com/photo-1512820790803-83ca734da794?w=600" },
                        { "Tư Duy Nhanh Và Chậm", "Daniel Kahneman", "Tâm lý", "145000", "179000",
                                "Khám phá hai hệ thống tư duy của con người.",
                                "https://images.unsplash.com/photo-1519682337058-a94d519337bc?w=600" },
                        { "Tuổi Trẻ Đáng Giá Bao Nhiêu", "Rosie Nguyễn", "Kỹ năng sống", "82000", "105000",
                                "Gợi mở cách học hỏi, trải nghiệm và sống chủ động.",
                                "https://images.unsplash.com/photo-1516979187457-6378468e9a4e?w=600" },
                        { "Clean Code", "Robert C. Martin", "Công nghệ", "289000", "330000",
                                "Nguyên tắc viết mã nguồn rõ ràng và dễ bảo trì.",
                                "https://images.unsplash.com/photo-1532012197267-da84d127e765?w=600" },
                        { "Đi Tìm Lẽ Sống", "Viktor E. Frankl", "Tâm lý", "99000", "125000",
                                "Suy ngẫm về ý nghĩa và nghị lực sống.",
                                "https://images.unsplash.com/photo-1543002588-bfa74002ed7e?w=600" },
                        { "The Design of Everyday Things", "Don Norman", "Thiết kế", "235000", "275000",
                                "Thiết kế tốt giúp sản phẩm dễ hiểu và dễ sử dụng.",
                                "https://images.unsplash.com/photo-1517842645767-c639042777db?w=600" },
                        { "Sapiens: Lược Sử Loài Người", "Yuval Noah Harari", "Lịch sử", "189000", "220000",
                                "Lịch sử nhân loại qua những bước ngoặt quan trọng.",
                                "https://images.unsplash.com/photo-1476275466078-4007374efp?w=600" },
                        { "Cây Cam Ngọt Của Tôi", "José Mauro de Vasconcelos", "Văn học", "94000", "115000",
                                "Câu chuyện về tuổi thơ và tình yêu thương.",
                                "https://images.unsplash.com/photo-1513001900722-370f803f498d?w=600" },
                        { "Atomic Habits", "James Clear", "Kỹ năng sống", "159000", "195000",
                                "Phương pháp xây dựng thói quen tích cực.",
                                "https://images.unsplash.com/photo-1495446815901-a7297e633e8d?w=600" },
                        { "Dám Bị Ghét", "Kishimi Ichiro, Koga Fumitake", "Tâm lý", "109000", "139000",
                                "Đối thoại về tự do và trách nhiệm cá nhân.",
                                "https://images.unsplash.com/photo-1519682337058-a94d519337bc?w=600" },
                        { "Designing Data-Intensive Applications", "Martin Kleppmann", "Công nghệ", "359000", "399000",
                                "Kiến thức nền tảng về hệ thống dữ liệu hiện đại.",
                                "https://images.unsplash.com/photo-1532012197267-da84d127e765?w=600" }
                };
                for (String[] d : data) {
                    Book b = new Book();
                    b.setTitle(d[0]);
                    b.setAuthor(d[1]);
                    b.setCategory(d[2]);
                    b.setPrice(new BigDecimal(d[3]));
                    b.setOldPrice(new BigDecimal(d[4]));
                    b.setDescription(d[5]);
                    b.setCover(d[6]);
                    b.setRating(4.8);
                    b.setReviews(0);
                    b.setStock(30);
                    b.setActive(true);
                    books.save(b);
                }
            }
            books.findAll().forEach(x -> seeded.add(x.getTitle()));
            try (var in = getClass().getResourceAsStream("/extra-books.tsv")) {
                for (String line : new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).split("\\R")) {
                    String[] d = line.split("\t");
                    if (seeded.contains(d[0])) continue;
                    Book b = new Book();
                    b.setTitle(d[0]);
                    b.setAuthor(d[1]);
                    b.setCategory(d[2]);
                    b.setPrice(new BigDecimal(d[3]));
                    b.setOldPrice(new BigDecimal(d[4]));
                    b.setDescription(d[0] + " - " + d[1]);
                    b.setCover("");
                    b.setRating(4.5);
                    b.setReviews(0);
                    b.setStock(30);
                    b.setActive(true);
                    books.save(b);
                }
            }
        };
    }
}
