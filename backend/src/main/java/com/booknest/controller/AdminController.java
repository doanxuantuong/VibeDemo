package com.booknest.controller;
import com.booknest.repository.UserRepository;import org.springframework.web.bind.annotation.*;import java.util.*;
@RestController @RequestMapping("/api/admin")
public class AdminController {
 private final UserRepository users;public AdminController(UserRepository u){users=u;}
 @GetMapping("/customers") public List<Map<String,Object>> customers(){return users.findAll().stream().map(u->Map.<String,Object>of("id",u.getId(),"name",u.getName(),"email",u.getEmail(),"role",u.getRole().name(),"createdAt",u.getCreatedAt())).toList();}
 @GetMapping("/dashboard") public Map<String,Object> dashboard(){return Map.of("customers",users.count());}
}
