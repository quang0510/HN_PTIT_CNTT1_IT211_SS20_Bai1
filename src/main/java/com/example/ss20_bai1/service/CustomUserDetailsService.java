package com.example.ss20_bai1.service;

import lombok.RequiredArgsConstructor;
import com.example.ss20_bai1.entity.Employee;
import com.example.ss20_bai1.repository.EmployeeRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService
        implements UserDetailsService {

    private final EmployeeRepository employeeRepository;

    @Override
    public UserDetails loadUserByUsername(
            String username
    ) throws UsernameNotFoundException {

        Employee employee =
                employeeRepository.findByUsername(username)
                        .orElseThrow(
                                () -> new UsernameNotFoundException("User not found")
                        );

        List<GrantedAuthority> authorities =
                employee.getRoles()
                        .stream()
                        .map(role ->
                                new SimpleGrantedAuthority(role.getName()))
                        .toList();

        return new User(
                employee.getUsername(),
                employee.getPassword(),
                authorities
        );
    }
}