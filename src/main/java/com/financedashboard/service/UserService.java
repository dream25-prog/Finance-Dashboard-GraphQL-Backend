package com.financedashboard.service;

import com.financedashboard.graphql.model.output.UserView;
import com.financedashboard.repository.UserRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final AccessPolicy accessPolicy;

    public UserService(UserRepository userRepository, AccessPolicy accessPolicy) {
        this.userRepository = userRepository;
        this.accessPolicy = accessPolicy;
    }

    public List<UserView> listUsers() {
        accessPolicy.requireAdmin();
        return userRepository.findAll().stream().map(UserView::from).toList();
    }

    public UserView currentUser() {
        var current = accessPolicy.requireAuthenticated();
        return userRepository.findById(current.id()).map(UserView::from).orElseThrow();
    }
}
