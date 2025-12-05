package com.capgemini.classicmodelbusiness.service;

import com.capgemini.classicmodelbusiness.entity.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

public interface UserService {
    User register(User user);
    Optional<User> findByUsername(String username);

    UserDetails loadUserByUsername(String username) throws UsernameNotFoundException;
}
