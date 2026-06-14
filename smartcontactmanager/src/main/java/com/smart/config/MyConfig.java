package com.smart.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
//
//
//@Configuration
//@EnableWebSecurity
//public class MyConfig {
//	 @Bean
//	 public UserDetailsService getUserDetailsService(){
//		 return new UserDetailsServiceImpl();
//		 
//	 }
//	 @Bean
//	 public BCryptPasswordEncoder passwordEncoder() {
//		 return new BCryptPasswordEncoder();
//	 }
//	 @Bean
//	 public DaoAuthenticationProvider authenticationProvider()
//	 {
//		
//	DaoAuthenticationProvider daoAuthenticationProvider =new DaoAuthenticationProvider();
//	daoAuthenticationProvider.setUserDetailsService(this.getUserDetailsService());
//	daoAuthenticationProvider.setPasswordEncoder(passwordEncoder());
//	return daoAuthenticationProvider;	
// }
//		
//		     
//
//	 ///configure method
//	 @Bean
//	 public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//
//	     http
//	         .authenticationProvider(authenticationProvider())
//	         .authorizeHttpRequests(auth -> auth
//	             .anyRequest().authenticated()
//	         )
//	         .formLogin();
//
//	     return http.build();
//	 }
//
//}
@Configuration
@EnableWebSecurity
public class MyConfig {

    @Bean
    public UserDetailsService userDetailsService() {
        return new UserDetailsServiceImpl();
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }


    @Bean
   
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/user/**").hasRole("USER")
                .anyRequest().permitAll()
            )
            .formLogin(form -> form
                    .loginPage("/signin")            // GET login page
                    .loginProcessingUrl("/doLogin")    // POST URL that Spring Security uses
                    .defaultSuccessUrl("/user/index", true) // redirect after successful login
//                    .failureUrl("/signin?error")      // optional: show error message
                    .permitAll()
                )
                .logout(logout -> logout
                    .logoutUrl("/logout")
                    .logoutSuccessUrl("/signin?logout")
                    .permitAll()
                );

        return http.build();
    }

}

