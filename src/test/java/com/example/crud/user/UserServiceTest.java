package com.example.crud.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.example.crud.global.security.JwtProvider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

	@Mock
	private UserRepository userRepository;

	@Mock
	private PasswordEncoder passwordEncoder;

	@Mock
	private JwtProvider jwtProvider;

	@InjectMocks
	private UserService userService;

	@Test
	@DisplayName("회원가입 성공 및 password 암호화")
	void signup() {
		given(passwordEncoder.encode("qwer1234")).willReturn("encoded");
		given(userRepository.save(any())).willAnswer(returnsFirstArg());

		UserResponse response = userService.signup(new SignupRequest("username", "qwer1234"));

		assertThat(response.username()).isEqualTo("username");
		verify(userRepository).save(argThat(user -> user.getPassword().equals("encoded")));
	}

	@Test
	@DisplayName("username 중복")
	void signupWithDuplicateUsername() {
		given(userRepository.existsByUsername("username")).willReturn(true);

		assertThatThrownBy(() -> userService.signup(new SignupRequest("username", "qwer1234")))
				.isInstanceOf(DuplicateUsernameException.class);
		verify(userRepository, never()).save(any());
	}

	@Test
	@DisplayName("username 중복 (unique 제약 위반)")
	void signupWithConcurrentDuplicate() {
		given(userRepository.save(any())).willThrow(new DataIntegrityViolationException("unique"));

		assertThatThrownBy(() -> userService.signup(new SignupRequest("username", "qwer1234")))
				.isInstanceOf(DuplicateUsernameException.class);
	}

}
