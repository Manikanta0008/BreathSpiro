package com.simats.lungsapp.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "training_sessions")
public class TrainingSessionEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String username; // The user who performed this session

    public int sessionDurationSec;
    public int breathCount;
    public int completedCycles;
    public int totalCycles;
    public long timestamp;  // System.currentTimeMillis()
    public String notes;    // Patient remarks for the doctor
    
    // Real breathing accuracy scores (0-100) from touch-based detection
    public int inhaleAccuracy;   // How well user pressed during inhale phases
    public int holdAccuracy;     // How well user held during hold phases
    public int exhaleAccuracy;   // How well user released during exhale phases
    public int overallAccuracy;  // Average of all phase accuracies
}
