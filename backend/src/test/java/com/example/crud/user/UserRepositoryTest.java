package com.example.crud.user;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

@DataJpaTest
class UserRepositoryTest {

	@Autowired
	private UserRepository userRepository;

	@Test
	@DisplayName("username 중복")
	void usernameIsUnique() {
		userRepository.save(new User("username", "qwer1234"));

		assertThatThrownBy(() -> userRepository.save(new User("username", "qwer1234")))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

}
