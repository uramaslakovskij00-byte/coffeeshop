package com.coffeehouse.coffee_shop.repository;

import com.coffeehouse.coffee_shop.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByInviteCode(String inviteCode);

    boolean existsByEmail(String email);
}
