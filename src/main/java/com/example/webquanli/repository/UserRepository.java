package com.example.webquanli.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.webquanli.model.User;

public interface UserRepository extends JpaRepository<User, Integer> {
    User findByUsername(String username);

    // ⭐ Thêm dòng này
    List<User> findByRole(String role);
    long countByRole(String role);

}
