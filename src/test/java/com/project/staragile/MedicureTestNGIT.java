package com.project.staragile;

import org.testng.Assert;
import org.testng.annotations.Test;

public class MedicureTestNGIT {

    @Test
    public void testDoctorRegistrationId() {
        Doctor doctor = new Doctor("DOC201", "Rahul", "Cardiologist", "5 Years");
        Assert.assertEquals(doctor.getDoctorRegistrationId(), "DOC201");
    }

    @Test
    public void testDoctorName() {
        Doctor doctor = new Doctor("DOC202", "Priya", "Dermatologist", "8 Years");
        Assert.assertEquals(doctor.getDoctorName(), "Priya");
    }

    @Test
    public void testDoctorSpeciality() {
        Doctor doctor = new Doctor("DOC203", "Arun", "Neurologist", "12 Years");
        Assert.assertEquals(doctor.getDoctorSpeciality(), "Neurologist");
    }
}
