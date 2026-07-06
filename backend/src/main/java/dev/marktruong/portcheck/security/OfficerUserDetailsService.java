package dev.marktruong.portcheck.security;

import dev.marktruong.portcheck.domain.Officer;
import dev.marktruong.portcheck.repository.OfficerRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OfficerUserDetailsService implements UserDetailsService {

    private final OfficerRepository officerRepository;

    public OfficerUserDetailsService(OfficerRepository officerRepository) {
        this.officerRepository = officerRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        Officer officer = officerRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("No officer found with username " + username));
        return new User(officer.getUsername(), officer.getPasswordHash(),
                List.of(new SimpleGrantedAuthority("ROLE_" + officer.getRole())));
    }
}
