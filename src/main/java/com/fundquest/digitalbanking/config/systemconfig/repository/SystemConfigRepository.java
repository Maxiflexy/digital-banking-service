package com.fundquest.digitalbanking.config.systemconfig.repository;

import com.fundquest.digitalbanking.config.systemconfig.entity.SystemConfig;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SystemConfigRepository extends JpaRepository<SystemConfig, String> {

  Optional<SystemConfig> findByConfigKey(String configKey);

  List<SystemConfig> findByConfigKeyIn(List<String> configKeys);

  boolean existsByConfigKey(String configKey);

  boolean existsByConfigKeyAndIdNot(String configKey, String id);
}
