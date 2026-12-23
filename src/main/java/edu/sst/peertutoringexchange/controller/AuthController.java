package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.dto.finalproject.AuthDtos.*;
import edu.sst.peertutoringexchange.entity.Account;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.repository.AccountRepository;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.ArrayList;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AccountRepository accounts;
    private final TutorProfileRepository profiles;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    public AuthController(AccountRepository accounts,TutorProfileRepository profiles,PasswordEncoder encoder,JwtService jwt){this.accounts=accounts;this.profiles=profiles;this.encoder=encoder;this.jwt=jwt;}

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        if(request.email()==null || request.password()==null || request.role()==null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"email, password and role are required");
        if(accounts.existsByEmailIgnoreCase(request.email())) throw new ResponseStatusException(HttpStatus.CONFLICT,"email exists");
        Account.Role role;
        try { role=Account.Role.valueOf(request.role().toUpperCase()); } catch(Exception e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"role must be TUTOR or LEARNER");}
        Account account=accounts.save(new Account(request.email(),encoder.encode(request.password()),role));
        if(role==Account.Role.TUTOR) {
            TutorProfile profile=new TutorProfile();
            profile.setName(request.name()==null?request.email():request.name());
            profile.setEmail(request.email()); profile.setBio(request.bio()==null?"":request.bio()); profile.setSubjectTags(new ArrayList<>());
            profile.setAccount(account); profiles.save(profile);
        }
        return new AuthResponse(jwt.generate(account),account.getEmail(),role.name());
    }
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        Account account=accounts.findByEmailIgnoreCase(request.email()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"invalid credentials"));
        if(!encoder.matches(request.password(),account.getPasswordHash())) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"invalid credentials");
        return new AuthResponse(jwt.generate(account),account.getEmail(),account.getRole().name());
    }
}
