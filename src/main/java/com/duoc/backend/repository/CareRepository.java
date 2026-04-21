package com.duoc.backend.repository;

import com.duoc.backend.model.Care;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CareRepository extends JpaRepository<Care, Long> {
}
