package upt.group5.studymatch.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import upt.group5.studymatch.security.JwtAuthenticationFilter;
import upt.group5.studymatch.security.StudentAuthorizationService;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final StudentAuthorizationService studentAuthorizationService;

    @Value("${app.security.enabled:false}")
    private boolean securityEnabled;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            StudentAuthorizationService studentAuthorizationService) {

        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.studentAuthorizationService = studentAuthorizationService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http.csrf(csrf -> csrf.disable());

        http.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        if (!securityEnabled) {
            http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        } else {

            // configure unauthorized and forbidden responses
            http.exceptionHandling(exceptions -> exceptions
                    .authenticationEntryPoint(
                            new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                    .accessDeniedHandler((request, response, exception) -> {
                        response.setStatus(HttpStatus.FORBIDDEN.value());
                        response.setContentType("application/json");
                        response.setCharacterEncoding("UTF-8");
                        response.getWriter().write(
                                "{\"status\":403,\"message\":\"Access denied\"}");
                    }));

            http.authorizeHttpRequests(auth -> auth

                    // public endpoints
                    .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/health", "/api/status").permitAll()

                    // student management
                    .requestMatchers(HttpMethod.POST, "/api/students")
                    .hasRole("ADMIN")

                    .requestMatchers(HttpMethod.GET, "/api/students")
                    .hasAnyRole("ADMIN", "TEACHER")

                    .requestMatchers(HttpMethod.GET, "/api/students/{id}")
                    .access((authentication, context) -> new AuthorizationDecision(
                            studentAuthorizationService.canAccessStudent(
                                    authentication.get(),
                                    parseStudentId(context.getVariables().get("id")))))

                    .requestMatchers(HttpMethod.PUT, "/api/students/{id}")
                    .access((authentication, context) -> {
                        Long studentId = parseStudentId(
                                context.getVariables().get("id"));

                        boolean isAdmin = authentication.get()
                                .getAuthorities()
                                .stream()
                                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));

                        return new AuthorizationDecision(
                                isAdmin || studentAuthorizationService.isOwnStudent(
                                        authentication.get(), studentId));
                    })

                    // academic records
                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/students/{studentId}/academic-records")
                    .access((authentication, context) -> new AuthorizationDecision(
                            authentication.get().getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))
                            || (authentication.get().getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_TEACHER"))
                            && studentAuthorizationService.canAccessStudent(authentication.get(),
                                    parseStudentId(context.getVariables().get("studentId"))))))

                    .requestMatchers(
                            HttpMethod.GET,
                            "/api/students/{studentId}/academic-records")
                    .access((authentication, context) -> new AuthorizationDecision(
                            studentAuthorizationService.canAccessStudent(
                                    authentication.get(),
                                    parseStudentId(context.getVariables().get("studentId")))))

                    // course-specific competency catalogues
                    .requestMatchers(HttpMethod.GET, "/api/students/{id}/skills")
                    .access((authentication, context) -> new AuthorizationDecision(
                            studentAuthorizationService.canAccessStudent(authentication.get(),
                                    parseStudentId(context.getVariables().get("id")))))
                    .requestMatchers(HttpMethod.GET, "/api/courses/{id}/skills")
                    .hasAnyRole("ADMIN", "TEACHER")

                    // Student workspace and group messages: membership is also checked in the service.
                    .requestMatchers(HttpMethod.GET, "/api/me/activities").hasRole("STUDENT")
                    .requestMatchers(HttpMethod.GET, "/api/me/groups/{groupId}/messages").hasRole("STUDENT")
                    .requestMatchers(HttpMethod.POST, "/api/me/groups/{groupId}/messages").hasRole("STUDENT")

                    // competencies
                    .requestMatchers(
                            HttpMethod.GET,
                            "/api/students/{studentId}/competencies")
                    .access((authentication, context) -> new AuthorizationDecision(
                            studentAuthorizationService.canAccessStudent(
                                    authentication.get(),
                                    parseStudentId(context.getVariables().get("studentId")))))

                    // onboarding
                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/students/{studentId}/onboarding")
                    .access((authentication, context) -> new AuthorizationDecision(
                            studentAuthorizationService.isOwnStudent(
                                    authentication.get(),
                                    parseStudentId(context.getVariables().get("studentId")))))

                    // development goals: staff and the owner can read,
                    // only the owning student can create or delete
                    .requestMatchers(
                            HttpMethod.GET,
                            "/api/students/{studentId}/goals")
                    .access((authentication, context) -> new AuthorizationDecision(
                            studentAuthorizationService.canAccessStudent(
                                    authentication.get(),
                                    parseStudentId(context.getVariables().get("studentId")))))

                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/students/{studentId}/goals")
                    .access((authentication, context) -> new AuthorizationDecision(
                            studentAuthorizationService.isOwnStudent(
                                    authentication.get(),
                                    parseStudentId(context.getVariables().get("studentId")))))

                    .requestMatchers(
                            HttpMethod.DELETE,
                            "/api/students/{studentId}/goals/{goalId}")
                    .access((authentication, context) -> new AuthorizationDecision(
                            studentAuthorizationService.isOwnStudent(
                                    authentication.get(),
                                    parseStudentId(context.getVariables().get("studentId")))))

                    .requestMatchers("/api/academic-admin/**").hasRole("ADMIN")

                    // courses
                    .requestMatchers(HttpMethod.POST, "/api/courses")
                    .hasRole("ADMIN")

                    .requestMatchers(HttpMethod.GET, "/api/courses")
                    .hasAnyRole("ADMIN", "TEACHER")

                    // course units
                    .requestMatchers(HttpMethod.POST, "/api/course-units")
                    .hasRole("ADMIN")

                    .requestMatchers(HttpMethod.GET, "/api/course-units")
                    .hasAnyRole("ADMIN", "TEACHER")

                    // course unit skills
                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/course-units/{courseUnitId}/skills")
                    .access((authentication, context) -> new AuthorizationDecision(
                            studentAuthorizationService.canMapCourseUnit(authentication.get(),
                                    parseStudentId(context.getVariables().get("courseUnitId")))))
                    .requestMatchers(HttpMethod.PUT, "/api/course-units/{courseUnitId}/skills")
                    .access((authentication, context) -> new AuthorizationDecision(
                            studentAuthorizationService.canMapCourseUnit(authentication.get(),
                                    parseStudentId(context.getVariables().get("courseUnitId")))))

                    .requestMatchers(
                            HttpMethod.GET,
                            "/api/course-units/{courseUnitId}/skills")
                    .hasAnyRole("ADMIN", "TEACHER")

                    // skills catalog
                    .requestMatchers(HttpMethod.GET, "/api/skills")
                    .hasAnyRole("ADMIN", "TEACHER", "STUDENT")

                    // authenticated user information
                    .requestMatchers(HttpMethod.GET, "/api/auth/me")
                    .authenticated()

                    // future endpoints
                    .requestMatchers("/api/users/**")
                    .hasRole("ADMIN")

                    .requestMatchers("/api/formations/**")
                    .hasAnyRole("ADMIN", "TEACHER")

                    .requestMatchers("/api/dashboard/**", "/api/stats/**")
                    .hasAnyRole("ADMIN", "TEACHER")

                    // deny endpoints without an explicit permission
                    .requestMatchers("/api/**").denyAll()
                    .anyRequest().permitAll());

            http.addFilterBefore(
                    jwtAuthenticationFilter,
                    UsernamePasswordAuthenticationFilter.class);
        }

        http.formLogin(form -> form.disable());
        http.httpBasic(basic -> basic.disable());

        return http.build();
    }

    // safely convert the student id from the request path
    private Long parseStudentId(String value) {
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration(
            JwtAuthenticationFilter jwtAuthenticationFilter) {

        FilterRegistrationBean<JwtAuthenticationFilter> registration = new FilterRegistrationBean<>(
                jwtAuthenticationFilter);

        registration.setEnabled(false);

        return registration;
    }
}
