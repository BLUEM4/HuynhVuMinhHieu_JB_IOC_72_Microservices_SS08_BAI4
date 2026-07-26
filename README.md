# Bài 4 - Giới hạn tần suất (Rate Limiter)

Repo này độc lập, chỉ gồm **một mình `doctor-service`** — không liên quan đến
Appointment-Service hay các bài Circuit Breaker/Retry trước đó. API "tìm kiếm
bác sĩ" bị giới hạn tần suất ngay tại chính service này.

## Cấu trúc
```
bai4-ratelimiter/
└── doctor-service/    (port 8085 - có Rate Limiter trên API search)
```

## Cách chạy & test
1. Chạy `doctor-service`:
```bash
mvn spring-boot:run
```
2. Gọi liên tục:
```
GET http://localhost:8085/api/v1/doctors/search?name=huong
```
3. Trong vòng 10 giây (`limit-refresh-period=10s`), **5 request đầu** trả về
   `200 OK` kèm danh sách bác sĩ khớp tên "huong".
4. Từ **request thứ 6 trở đi trong cùng 10 giây**, API trả về:
```json
{
  "data": "Ban da gui qua 5 request moi 10 giay",
  "message": "Error",
  "status": 429
}
```
với HTTP status **429 Too Many Requests**.
5. Đợi qua 10 giây, giới hạn được reset, có thể gọi lại bình thường.

## Ghi chú kỹ thuật
- `DoctorController.search()` đánh dấu `@RateLimiter(name = "searchDoctorLimit", fallbackMethod = "searchDoctorFallback")`.
- Dùng `resilience4j-spring-boot3` (không phải `-boot2`) vì project chạy trên Spring Boot 3.x.
- Port mặc định là **8085** để khớp với ảnh minh họa của đề bài; có thể đổi
  tùy ý trong `application.properties`.
