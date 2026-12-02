package com.agilesh.jobapp.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.agilesh.jobapp.model.RefreshToken;

import jakarta.persistence.LockModeType;

public interface RefreshTokenRepo extends JpaRepository<RefreshToken, Long> {

	Optional<RefreshToken> findByToken(String token);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT r FROM RefreshToken r WHERE r.token = :token")
	Optional<RefreshToken> findByTokenForUpdate(@Param("token") String token);
}
