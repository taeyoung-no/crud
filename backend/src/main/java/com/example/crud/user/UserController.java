package com.example.crud.user;

import com.example.crud.global.security.InvalidRefreshTokenException;
import com.example.crud.global.security.TokenCookies;
import com.example.crud.global.security.Tokens;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

	private final UserService userService;
	private final TokenCookies tokenCookies;

	public UserController(UserService userService, TokenCookies tokenCookies) {
		this.userService = userService;
		this.tokenCookies = tokenCookies;
	}

	@PostMapping("/signup")
	public UserResponse signup(@Valid @RequestBody SignupRequest request) {
		return userService.signup(request);
	}

	@PostMapping("/login")
	public void login(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
		addTokenCookies(userService.login(request), response);
	}

	@PostMapping("/refresh")
	public void refresh(
			@CookieValue(name = TokenCookies.REFRESH_TOKEN, required = false) String refreshToken,
			HttpServletResponse response) {
		if (refreshToken == null) {
			throw new InvalidRefreshTokenException();
		}
		addTokenCookies(userService.refresh(refreshToken), response);
	}

	@PostMapping("/logout")
	public void logout(
			@CookieValue(name = TokenCookies.REFRESH_TOKEN, required = false) String refreshToken,
			HttpServletResponse response) {
		if (refreshToken != null) {
			userService.logout(refreshToken);
		}
		response.addHeader(HttpHeaders.SET_COOKIE, tokenCookies.expiredAccessToken().toString());
		response.addHeader(HttpHeaders.SET_COOKIE, tokenCookies.expiredRefreshToken().toString());
	}

	@GetMapping("/me")
	public UserResponse me(@AuthenticationPrincipal Long userId) {
		return userService.getUser(userId);
	}

	private void addTokenCookies(Tokens tokens, HttpServletResponse response) {
		response.addHeader(HttpHeaders.SET_COOKIE, tokenCookies.accessToken(tokens.accessToken()).toString());
		response.addHeader(HttpHeaders.SET_COOKIE, tokenCookies.refreshToken(tokens.refreshToken()).toString());
	}

}
