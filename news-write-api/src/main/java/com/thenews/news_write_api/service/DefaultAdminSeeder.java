package com.thenews.news_write_api.service;

import com.thenews.common.entity.Category;
import com.thenews.common.entity.User;
import com.thenews.news_write_api.repository.CategoryRepository;
import com.thenews.news_write_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.List;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class DefaultAdminSeeder implements CommandLineRunner {

  private final UserRepository userRepository;
  private final CategoryRepository categoryRepository;
  private final PasswordEncoder passwordEncoder;

  @Override
  public void run(String... args) {
    createUser("admin", "admin@example.com", "123456", User.Role.ADMIN);
    createUser("testuser", "testuser@example.com", "123456", User.Role.USER);
    createDefaultCategories();
  }

  private void createUser(String username, String email, String password, User.Role role) {
    userRepository.findByUsername(username).ifPresentOrElse(user -> {
      user.setPassword(passwordEncoder.encode(password));
      user.setRole(role);
      user.setEmail(user.getEmail() != null ? user.getEmail() : email);
      userRepository.save(user);
    }, () -> {
      User user = new User();
      user.setUsername(username);
      user.setPassword(passwordEncoder.encode(password));
      user.setEmail(email);
      user.setRole(role);
      userRepository.save(user);
    });
  }

  private void createDefaultCategories() {
    if (categoryRepository.count() > 0) {
      return;
    }

    List<Category> categories = List.of(
        Category.builder().name("Thế giới").slug(toSlug("Thế giới")).build(),
        Category.builder().name("Công nghệ").slug(toSlug("Công nghệ")).build(),
        Category.builder().name("Thể thao").slug(toSlug("Thể thao")).build(),
        Category.builder().name("Giải trí").slug(toSlug("Giải trí")).build()
    );

    categoryRepository.saveAll(categories);
  }

  private String toSlug(String input) {
    if (input == null) {
      return "";
    }
    String slug = input.toLowerCase();
    slug = Normalizer.normalize(slug, Normalizer.Form.NFD);
    Pattern pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
    slug = pattern.matcher(slug).replaceAll("");
    slug = slug.replace("đ", "d");
    slug = slug.replaceAll("[^a-z0-9\\s-]", "");
    slug = slug.trim().replaceAll("\\s+", "-");
    return slug;
  }
}
