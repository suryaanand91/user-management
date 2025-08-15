package com.company.user.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "users")
public class User {

	  @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;

	    @NotBlank(message = "Username is required")
	    @Column(nullable = false, unique = true)
	    private String username;

	    @NotBlank(message = "Password is required")
	    @Column(nullable = false)
	    private String password;

	    @NotBlank(message = "Email is required")
	    @Email(message = "Invalid email format")
	    @Column(nullable = false, unique = true)
	    private String email;
	    
	 
	    //@OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
	    //private List<UserSession> sessions;
}
