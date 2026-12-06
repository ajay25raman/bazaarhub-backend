package com.bazaarhub.backend.identity.infrastructure.persistence.repository;

import com.bazaarhub.backend.identity.infrastructure.persistence.entity.UserDeviceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SpringDataUserDeviceRepository extends JpaRepository<UserDeviceEntity, Long> {

    Optional<UserDeviceEntity> findByDeviceId(String deviceId);

    Optional<UserDeviceEntity> findByUserIdAndDeviceId(Long userId, String deviceId);

    @Query("SELECT d.active FROM UserDeviceEntity d WHERE d.user.id = :userId AND d.deviceId = :deviceId")
    Optional<Boolean> findActiveByUserIdAndDeviceId(@Param("userId") Long userId, @Param("deviceId") String deviceId);

    List<UserDeviceEntity> findAllByUserId(Long userId);

    List<UserDeviceEntity> findAllByUserIdAndActiveTrue(Long userId);

    List<UserDeviceEntity> findAllByPushToken(String pushToken);

    @Query("SELECT d.pushToken FROM UserDeviceEntity d WHERE d.user.id = :userId AND d.active = true AND d.pushToken IS NOT NULL AND TRIM(d.pushToken) <> ''")
    List<String> findActivePushTokensByUserId(@Param("userId") Long userId);
}
