//package com.data.security;
//
//import com.data.entity.User;
//import com.data.repository.UserRepository;
//import java.util.stream.Collectors;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.core.authority.SimpleGrantedAuthority;
//import org.springframework.security.core.userdetails.*;
//import org.springframework.stereotype.Service;
//
//@Service
//public class UserDetailsServiceImpl implements UserDetailsService {
//
//	private final UserRepository userRepo;
//
//	public UserDetailsServiceImpl(UserRepository userRepo) {
//		this.userRepo = userRepo;
//	}
//
//	@Override
//	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
//		User user = userRepo.findByEmail(email)
//				.orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));
//		var authorities = user.getRoles().stream().map(r -> new SimpleGrantedAuthority(r.name()))
//				.collect(Collectors.toSet());
//		return new org.springframework.security.core.userdetails.User(user.getEmail(), user.getPassword(), authorities);
//	}
//} 
package com.data.security;

import com.data.entity.User;
import com.data.repository.UserRepository;
import java.util.stream.Collectors;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepo;

    public UserDetailsServiceImpl(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepo.findByEmail(email)
                            .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

        var authorities = user.getRoles().stream()
                              .map(r -> new SimpleGrantedAuthority(r.getName())) // use getName()
                              .collect(Collectors.toSet());

        return new org.springframework.security.core.userdetails.User(user.getEmail(), user.getPassword(), authorities);
    }
}

