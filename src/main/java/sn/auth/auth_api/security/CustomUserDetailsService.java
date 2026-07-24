package sn.auth.auth_api.security;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Override
    public UserDetails loadUserByUsername(String telephone) throws UsernameNotFoundException {
        if (telephone == null || telephone.isBlank()) {
            throw new UsernameNotFoundException("Téléphone introuvable : " + telephone);
        }
        return User.builder()
                .username(telephone)
                .password("")
                .authorities(Collections.emptyList())
                .build();
    }
}
