package com.academic.erp.security;

import com.academic.erp.entity.Employee;
import com.academic.erp.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CustomOidcUserService
        implements OAuth2UserService<OidcUserRequest, OidcUser> {

    private final EmployeeRepository employeeRepository;

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) {

        // 1. Retrieve authenticated Google user
        OidcUserService delegate = new OidcUserService();

        OidcUser googleUser = delegate.loadUser(userRequest);

        // 2. Retrieve and verify email
        String email = googleUser.getEmail();

        if (email == null ||
                !Boolean.TRUE.equals(googleUser.getEmailVerified())) {

            throw new OAuth2AuthenticationException(
                    new OAuth2Error("unverified_email"),
                    "Email is not verified"
            );
        }

        // 3. Find employee in database
        Employee employee = employeeRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new OAuth2AuthenticationException(
                                new OAuth2Error("employee_not_found"),
                                "Employee is not registered"
                        )
                );

        // 4. Determine role
        String department = employee.getDepartment().getName();

        String role;

        if ("Admin".equalsIgnoreCase(department)) {
            role = "ROLE_ADMIN";
        } else {
            role = "ROLE_USER";
        }

        // 5. Assign authorities
        Set<GrantedAuthority> authorities =
                new HashSet<>(googleUser.getAuthorities());

        authorities.add(new SimpleGrantedAuthority(role));

        // 6. Return authenticated user
        if (googleUser.getUserInfo() == null) {
            return new DefaultOidcUser(
                    authorities,
                    googleUser.getIdToken()
            );
        }

        return new DefaultOidcUser(
                authorities,
                googleUser.getIdToken(),
                googleUser.getUserInfo()
        );
    }
}
