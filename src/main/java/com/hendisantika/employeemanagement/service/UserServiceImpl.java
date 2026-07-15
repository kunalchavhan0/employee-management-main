package com.hendisantika.employeemanagement.service;

import com.hendisantika.employeemanagement.dto.UserRegistrationDto;
import com.hendisantika.employeemanagement.entity.Role;
import com.hendisantika.employeemanagement.entity.User;
import com.hendisantika.employeemanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Collection;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public User save(UserRegistrationDto registrationDto) {

        User user = new User(
                registrationDto.getFirstName(),
                registrationDto.getLastName(),
                registrationDto.getEmail(),
                passwordEncoder.encode(registrationDto.getPassword()),
                Arrays.asList(new Role("ROLE_USER"))
        );

        return userRepository.save(user);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        System.out.println("=================================");
        System.out.println("LOGIN EMAIL : " + username);

        User user = userRepository.findByEmail(username);

        if (user == null) {
            System.out.println("USER NOT FOUND");
            throw new UsernameNotFoundException("Invalid username or password.");
        }

        System.out.println("USER FOUND : " + user.getEmail());
        System.out.println("PASSWORD FROM DB : " + user.getPassword());
        System.out.println("ROLES : " + user.getRoles());
        System.out.println("=================================");

        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                mapRolesToAuthorities(user.getRoles())
        );
    }

    private Collection<? extends GrantedAuthority> mapRolesToAuthorities(Collection<Role> roles) {

        return roles.stream()
                .map(role -> new SimpleGrantedAuthority(role.getName()))
                .collect(Collectors.toList());
    }
}