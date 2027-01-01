package com.example.loginRegistration.security;

import java.io.IOException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import com.example.loginRegistration.service.FarmerService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.*;
import jakarta.servlet.http.*;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {
	private final JwtService jwt;
	private final FarmerService farmers;

	public JwtAuthFilter(JwtService jwt, FarmerService farmers) {
		this.jwt = jwt;
		this.farmers = farmers;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
			throws ServletException, IOException {
		String h = req.getHeader("Authorization");
		if (h != null && h.startsWith("Bearer ")) {
			try {
				String subject = jwt.subject(h.substring(7));
				UserDetails u = farmers.loadUserByUsername(subject);
				if (u.isEnabled())
					SecurityContextHolder.getContext()
							.setAuthentication(new UsernamePasswordAuthenticationToken(u, null, u.getAuthorities()));
			} catch (JwtException | IllegalArgumentException | UsernameNotFoundException ex) {
				res.sendError(401, "Invalid or expired access token");
				return;
			}
		}
		chain.doFilter(req, res);
	}
}
