package com.tourmanagement.controller;

import com.tourmanagement.model.User;
import com.tourmanagement.service.AdminService;
import org.springframework.http.ResponseEntity;
//import org.springframework.security.access.preAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/users")
    public ResponseEntity<List<User>> getUsers(@RequestParam(required = false) String search,
                                               @RequestParam(defaultValue = "1") int page,
                                               @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(adminService.getUsers(search, page, size));
    }

    @PostMapping("/users")
    public ResponseEntity<Void> createUser(@RequestBody User user) {
        adminService.createUser(user);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<Void> updateUser(@PathVariable int id, @RequestBody User user) {
        adminService.updateUser(id, user);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable int id) {
        adminService.deleteUser(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/backup")
    public ResponseEntity<String> backupDatabase() {
        return ResponseEntity.ok(adminService.backupDatabase());
    }

    @PostMapping("/restore")
    public ResponseEntity<Void> restoreDatabase(@RequestBody String sqlContent) {
        adminService.restoreDatabase(sqlContent);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/logs/{component}")
    public ResponseEntity<String> getLogFile(@PathVariable String component) throws Exception {
        return ResponseEntity.ok(adminService.getLogFile(component));
    }
}