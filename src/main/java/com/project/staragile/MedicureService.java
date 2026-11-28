package com.project.staragile;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MedicureService {

    @Autowired
    MedicureRepository doctorRepository;

    // Register a new doctor
    public Doctor registerDoctor(Doctor doctor) {
        return doctorRepository.save(doctor);
    }

    // Create sample doctor
    public Doctor createDoctor() {
        Doctor doctor = new Doctor(
            "MP1110",
            "Shubham",
            "Neurologist",
            "15 Years"
        );
        return doctorRepository.save(doctor);
    }

    // Get doctor by registration ID
    public Doctor getDoctorDetails(String doctorRegistrationId) {
        return doctorRepository.findById(doctorRegistrationId).orElse(null);
    }

    // Update doctor details
    public Doctor updateDoctor(String doctorRegNo, Doctor updatedDoctor) {

        Doctor existingDoctor = doctorRepository.findById(doctorRegNo).orElse(null);

        if (existingDoctor == null) {
            return null;
        }

        existingDoctor.setDoctorName(updatedDoctor.getDoctorName());
        existingDoctor.setDoctorSpeciality(updatedDoctor.getDoctorSpeciality());
        existingDoctor.setDoctorExperience(updatedDoctor.getDoctorExperience());

        return doctorRepository.save(existingDoctor);
    }

    // Search doctor by name
    public List<Doctor> searchDoctor(String doctorName) {
        return doctorRepository.findByDoctorName(doctorName);
    }

    // Delete doctor by registration ID
    public boolean deleteDoctor(String doctorRegNo) {

        if (!doctorRepository.existsById(doctorRegNo)) {
            return false;
        }

        doctorRepository.deleteById(doctorRegNo);
        return true;
    }

    public Doctor registerDummyDoctor() {
        Doctor doctor = new Doctor(
            "MP1110",
            "Shubham",
            "Neurologist",
            "15 Years"
        );
        return doctor;
    }

    public String sayHello() {
        return "Hello from Doctor Shubham";
    }
}
