package com.project.staragile;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicureRepository extends JpaRepository<Doctor, String> {

    List<Doctor> findByDoctorName(String doctorName);

}
