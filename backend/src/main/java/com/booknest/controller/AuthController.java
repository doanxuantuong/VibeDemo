package com.booknest.controller;

import com.booknest.dto.AuthDtos.*;
import com.booknest.entity.*;
import com.booknest.repository.UserRepository;
import com.booknest.security.JwtService;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
 private final UserRepository users;
 private final PasswordEncoder encoder;
 private final JwtService jwt;
 @Value("${app.google.client-id:}") private String googleClientId;
 public AuthController(UserRepository u, PasswordEncoder e, JwtService j) { users=u; encoder=e; jwt=j; }

 @PostMapping("/register")
 public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest r) {
  String email=r.email().trim().toLowerCase(Locale.ROOT);
  if(users.existsByEmailIgnoreCase(email)) return ResponseEntity.badRequest().body(Map.of("message","Email đã được sử dụng"));
  AppUser u=new AppUser(); u.setName(r.name().trim()); u.setEmail(email); u.setPassword(encoder.encode(r.password())); u.setRole(Role.CUSTOMER); users.save(u);
  return ResponseEntity.status(201).body(response(u));
 }

 @PostMapping("/login")
 public ResponseEntity<?> login(@Valid @RequestBody LoginRequest r) {
  var u=users.findByEmailIgnoreCase(r.email()).orElse(null);
  if(u==null || !encoder.matches(r.password(),u.getPassword())) return ResponseEntity.status(401).body(Map.of("message","Email hoặc mật khẩu không đúng"));
  return ResponseEntity.ok(response(u));
 }

 @PostMapping("/google")
 public ResponseEntity<?> google(@Valid @RequestBody GoogleLoginRequest request) {
  try {
   if(googleClientId==null || googleClientId.isBlank()) return ResponseEntity.status(503).body(Map.of("message","Google Login chưa được cấu hình trên máy chủ"));
   GoogleIdTokenVerifier verifier=new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), GsonFactory.getDefaultInstance()).setAudience(Collections.singletonList(googleClientId)).build();
   GoogleIdToken idToken=verifier.verify(request.credential());
   if(idToken==null) return ResponseEntity.status(401).body(Map.of("message","Google credential không hợp lệ hoặc đã hết hạn"));
   GoogleIdToken.Payload payload=idToken.getPayload();
   String email=payload.getEmail();
   boolean verified=Boolean.TRUE.equals(payload.getEmailVerified());
   String subject=payload.getSubject();
   if(email==null || !verified || subject==null) return ResponseEntity.status(401).body(Map.of("message","Google cần xác minh địa chỉ email trước khi đăng nhập"));
   AppUser user=users.findByEmailIgnoreCase(email).orElseGet(AppUser::new);
   if(user.getId()!=null && user.getGoogleSubject()!=null && !user.getGoogleSubject().equals(subject)) return ResponseEntity.status(409).body(Map.of("message","Tài khoản Google không khớp với tài khoản đã liên kết"));
   if(user.getId()==null) { user.setEmail(email.toLowerCase(Locale.ROOT)); user.setRole(Role.CUSTOMER); user.setPassword(encoder.encode(UUID.randomUUID().toString())); }
   Object name=payload.get("name");
   if(user.getName()==null || user.getName().isBlank()) user.setName(name==null?email.substring(0,email.indexOf('@')):name.toString());
   user.setGoogleSubject(subject);
   users.save(user);
   return ResponseEntity.ok(response(user));
  } catch(Exception ex) {
   return ResponseEntity.status(401).body(Map.of("message","Không thể xác thực Google. Vui lòng thử lại."));
  }
 }
 private AuthResponse response(AppUser u) { return new AuthResponse(jwt.generate(u.getEmail()),u.getId(),u.getName(),u.getEmail(),u.getRole().name()); }
}
