package com.arogya.repository;

import com.arogya.entity.Appointment;
import com.arogya.entity.enums.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByUserId(Long userId);

    List<Appointment> findByCounselorId(Long counselorId);

    List<Appointment> findByStatus(AppointmentStatus status);

    List<Appointment> findByUserIdOrderByAppointmentDateDesc(Long userId);

    List<Appointment> findByCounselorIdOrderByAppointmentDateDesc(Long counselorId);

    long countByStatus(AppointmentStatus status);
}
