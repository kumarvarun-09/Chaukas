package com.chaukas.monitor;

import com.chaukas.monitor.model.Monitor;
import com.chaukas.user.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MonitorRepository extends JpaRepository<Monitor, Long> {

    Optional<Monitor> findByUser_IdAndId(Long userId, Long monitorId);

    List<Monitor> findByUser_Id(Long userId);

}
