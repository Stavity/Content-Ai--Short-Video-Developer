package com.dxm.contentai.profile;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CreatorProfileRepository extends JpaRepository<CreatorProfileEntity, Long> {

    Optional<CreatorProfileEntity> findByUserId(Long userId);

    boolean existsByUserId(Long userId);
}
