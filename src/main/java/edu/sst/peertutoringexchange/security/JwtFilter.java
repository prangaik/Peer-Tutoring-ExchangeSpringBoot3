package edu.sst.peertutoringexchange.security;

import edu.sst.peertutoringexchange.repository.AccountRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;

@Component
public class JwtFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final AccountRepository accounts;
    public JwtFilter(JwtService jwtService,AccountRepository accounts){this.jwtService=jwtService;this.accounts=accounts;}

    @Override
    protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain) throws ServletException,IOException {
        String header=request.getHeader("Authorization");
        if(header!=null && header.startsWith("Bearer ")) {
            try {
                var claims=jwtService.parse(header.substring(7));
                var account=accounts.findByEmailIgnoreCase(claims.getSubject()).orElse(null);
                if(account!=null) {
                    var auth=new UsernamePasswordAuthenticationToken(account.getEmail(),null,
                            List.of(new SimpleGrantedAuthority("ROLE_"+account.getRole().name())));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                    request.setAttribute("accountId",account.getId());
                }
            } catch(Exception ignored) {}
        }
        chain.doFilter(request,response);
    }
}
