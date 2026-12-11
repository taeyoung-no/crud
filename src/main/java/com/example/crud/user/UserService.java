package com.example.crud.user;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

	public UserService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Transactional
	public UserResponse signup(SignupRequest request) {
		if (userRepository.existsByUsername(request.username())) {
			throw new DuplicateUsernameException();
		}
		User user = new User(request.username(), passwordEncoder.encode(request.password()));
		try {
			return UserResponse.from(userRepository.save(user));
		} catch (DataIntegrityViolationException e) {
			throw new DuplicateUsernameException();
		}
	}

}
