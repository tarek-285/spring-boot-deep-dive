package com.tarek.spring_boot_deep_drive.repository;

import com.tarek.spring_boot_deep_drive.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User,Long> {
}
