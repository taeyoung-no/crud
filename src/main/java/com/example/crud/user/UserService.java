package com.example.crud.user;

import com.example.crud.global.security.JwtProvider;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtProvider jwtProvider;

	public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtProvider jwtProvider) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtProvider = jwtProvider;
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

	@Transactional(readOnly = true)
	public LoginResponse login(LoginRequest request) {
		User user = userRepository.findByUsername(request.username())
				.filter(found -> passwordEncoder.matches(request.password(), found.getPassword()))
				.orElseThrow(InvalidLoginException::new);
		return new LoginResponse(jwtProvider.createToken(user.getId()));
	}

	@Transactional(readOnly = true)
	public UserResponse getUser(Long userId) {
		return userRepository.findById(userId)
				.map(UserResponse::from)
				.orElseThrow(UserNotFoundException::new);
	}

}
