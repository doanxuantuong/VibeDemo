API base URL: http://localhost:8080/api

Authentication:
1) POST /auth/register {"name":"Test User","email":"test@example.com","password":"password123"}
2) POST /auth/login {"email":"test@example.com","password":"password123"}
3) Copy `token` from response and send `Authorization: Bearer <token>` on protected endpoints.

Create order example:
POST /orders
{
  "items": [{"bookId": 1, "quantity": 1}],
  "recipientName": "Test User",
  "phone": "0900000000",
  "address": "Ho Chi Minh City",
  "email": "test@example.com",
  "paymentMethod": "COD"
}

Admin book create example (ADMIN token):
POST /admin/books
{
  "title": "Clean Architecture",
  "author": "Robert C. Martin",
  "category": "Công nghệ",
  "price": 250000,
  "oldPrice": 290000,
  "description": "Software architecture book",
  "cover": "https://example.com/book.jpg",
  "stock": 15
}
