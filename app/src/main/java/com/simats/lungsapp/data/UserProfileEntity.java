package com.simats.lungsapp.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "user_profile")
public class UserProfileEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String deviceId;

    // Login credentials
    public String username;
    public String password;
    
    // Added Full Name field
    public String fullName;

    // Basic Profile
    public int age;
    public String gender;
    public float height;  // cm
    public float weight;  // kg

    // Diagnosis
    public String condition;

    // Smoking History
    public String smokingStatus;  // Never, Former, Current
    public String packYears;

    // Respiratory Rate
    public int respiratoryRate;

    // SpO2
    public int spo2Level;

    // Dyspnea Score (Borg Scale)
    public String dyspneaScore;
    public String dyspneaDescription;

    // Muscle Strength
    public String muscleStrengthLevel;
    public String muscleStrengthTitle;
    public float mipValue;
    public float mepValue;

    // Baseline Assessment
    public int baselineHoldTimeSec;

    // Timestamps
    public long createdAt;
    public long updatedAt;
}
