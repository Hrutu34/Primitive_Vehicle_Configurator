package com.primitive.configurator.repository;

import com.primitive.configurator.domain.SavedConfiguration;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SavedConfigurationRepository extends JpaRepository<SavedConfiguration, String> {
}
