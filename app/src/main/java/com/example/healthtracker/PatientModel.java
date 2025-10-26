package com.example.healthtracker;

import java.io.Serializable;

public class PatientModel implements Serializable {  // ✅ Implements Serializable
    private String patientId, name,age, gender, health_issue, admitteddate, deviceId;

    public PatientModel(String patientId, String name,String age, String gender, String health_issue, String admitteddate, String deviceId) {
        this.patientId = patientId;
        this.name = name;
        this.gender = gender;
        this.health_issue = health_issue;
        this.admitteddate = admitteddate;
        this.deviceId = deviceId;
        this.age = age;
    }

    public String getPatientId() { return patientId; }  // ✅ Fixed method name
    public void setPatientId(String patientId) { this.patientId = patientId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getgender() { return gender; }
    public void setgender(String gender) { this.gender = gender; }

    public String gethealth_issue() { return health_issue; }
    public void sethealth_issue(String health_issue) { this.health_issue = health_issue; }

    public String getadmitteddate() { return admitteddate; }
    public void setadmitteddate(String admitteddate) { this.admitteddate = admitteddate; }

    public String getdeviceId() { return deviceId; }
    public void setdeviceId(String deviceId) { this.deviceId = deviceId; }

    public String getAge(){
        return age;
    }

}

