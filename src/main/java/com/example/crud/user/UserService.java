package com.example.crud.user;

import com.example.crud.global.security.TokenService;
import com.example.crud.global.security.Tokens;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final TokenService tokenService;

	public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, TokenService tokenService) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.tokenService = tokenService;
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
	public Tokens login(LoginRequest request) {
		User user = userRepository.findByUsername(request.username())
				.filter(found -> passwordEncoder.matches(request.password(), found.getPassword()))
				.orElseThrow(InvalidLoginException::new);
		return tokenService.issue(user.getId());
	}

	public Tokens refresh(String refreshToken) {
		return tokenService.refresh(refreshToken);
	}

	public void logout(String refreshToken) {
		tokenService.revoke(refreshToken);
	}

	@Transactional(readOnly = true)
	public UserResponse getUser(Long userId) {
		return userRepository.findById(userId)
				.map(UserResponse::from)
				.orElseThrow(UserNotFoundException::new);
	}

}
