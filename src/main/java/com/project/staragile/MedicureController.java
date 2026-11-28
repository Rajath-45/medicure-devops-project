package com.project.staragile;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MedicureController {

    @Autowired
    MedicureService doctorService;

    @GetMapping("/hello")
    public String sayHello() {
        return "Hello from Doctor Shubham";
    }

    @GetMapping("/createDoctor")
    public Doctor createDoctor() {
        return doctorService.createDoctor();
    }

    // Register Doctor
    @PostMapping("/registerDoctor")
    public Doctor registerDoctor(@RequestBody Doctor doctor) {
        return doctorService.registerDoctor(doctor);
    }

    // Get Doctor by Registration ID
    @GetMapping("/getDoctor/{doctorRegistrationId}")
    public Doctor getDoctor(@PathVariable String doctorRegistrationId) {
        return doctorService.getDoctorDetails(doctorRegistrationId);
    }

    // Update Doctor
    @PutMapping("/updateDoctor/{doctorRegNo}")
    public Doctor updateDoctor(
            @PathVariable String doctorRegNo,
            @RequestBody Doctor doctor) {
        return doctorService.updateDoctor(doctorRegNo, doctor);
    }

    // Search Doctor by Name
    @GetMapping("/searchDoctor/{doctorName}")
    public List<Doctor> searchDoctor(@PathVariable String doctorName) {
        return doctorService.searchDoctor(doctorName);
    }

    // Delete Doctor
    @DeleteMapping("/deletePolicy/{doctorRegNo}")
    public String deleteDoctor(@PathVariable String doctorRegNo) {

        boolean deleted = doctorService.deleteDoctor(doctorRegNo);

        if (deleted) {
            return "Doctor deleted successfully";
        }

        return "Doctor not found";
    }
}
