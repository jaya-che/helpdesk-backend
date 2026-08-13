package com.helpdesk.helpdesk_backend.repository;

import com.helpdesk.helpdesk_backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
