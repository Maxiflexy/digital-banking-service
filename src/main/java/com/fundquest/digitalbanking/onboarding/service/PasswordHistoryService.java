package com.fundquest.digitalbanking.onboarding.service;

import static com.fundquest.digitalbanking.common.constant.ErrorConstants.MSG_PASSWORD_RECENTLY_USED;
import static com.fundquest.digitalbanking.common.constant.ErrorConstants.PASSWORD_RECENTLY_USED;

import com.fundquest.digitalbanking.exception.AuthenticationException;
import com.fundquest.digitalbanking.models.entity.User;
import com.fundquest.digitalbanking.models.entity.UserPasswordHistory;
import com.fundquest.digitalbanking.repository.UserPasswordHistoryRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PasswordHistoryService {

  private static final int HISTORY_LIMIT = 5;

  private final UserPasswordHistoryRepository passwordHistoryRepository;
  private final PasswordEncoder passwordEncoder;

  public void checkNotRecentlyUsed(String newPassword, User user) {
    if (user.getPassword() != null && passwordEncoder.matches(newPassword, user.getPassword())) {
      throw new AuthenticationException(MSG_PASSWORD_RECENTLY_USED, PASSWORD_RECENTLY_USED);
    }

    List<UserPasswordHistory> history =
        passwordHistoryRepository.findTop5ByUserIdOrderByCreatedAtDesc(user.getId());

    for (UserPasswordHistory entry : history) {
      if (passwordEncoder.matches(newPassword, entry.getHashedPassword())) {
        throw new AuthenticationException(MSG_PASSWORD_RECENTLY_USED, PASSWORD_RECENTLY_USED);
      }
    }
  }

  @Transactional
  public void recordPasswordChange(User user) {
    if (user.getPassword() == null) return;

    UserPasswordHistory entry = new UserPasswordHistory();
    entry.setUserId(user.getId());
    entry.setHashedPassword(user.getPassword());
    passwordHistoryRepository.save(entry);

    passwordHistoryRepository.deleteOldBeyondLimit(user.getId(), HISTORY_LIMIT);
  }
}
