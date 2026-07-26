package com.rikkei.doctorservice.controller;

import com.rikkei.doctorservice.model.Doctor;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/doctors")
public class DoctorController {

    private static final List<Doctor> DOCTORS = List.of(
            new Doctor(1L, "BS. Nguyen Van Huong", "Noi khoa", true),
            new Doctor(2L, "BS. Tran Thi Lan", "Ngoai khoa", true),
            new Doctor(3L, "BS. Le Thi Huong", "Nhi khoa", false)
    );

    
    @GetMapping("/search")
    @RateLimiter(name = "searchDoctorLimit", fallbackMethod = "searchDoctorFallback")
    public ResponseEntity<List<Doctor>> search(@RequestParam String name) {
        List<Doctor> result = DOCTORS.stream()
                .filter(d -> d.getName().toLowerCase().contains(name.toLowerCase()))
                .toList();
        return ResponseEntity.ok(result);
    }
    public ResponseEntity<Map<String, Object>> searchDoctorFallback(String name, Throwable t) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("data", "Ban da gui qua 5 request moi 10 giay");
        body.put("message", "Error");
        body.put("status", 429);
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(body);
    }
}
