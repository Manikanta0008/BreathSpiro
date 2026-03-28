package com.simats.lungsapp.api;

import com.google.gson.annotations.SerializedName;

public class SessionRequest {
    @SerializedName("device_id")
    public String deviceId;
    
    @SerializedName("username")
    public String username;
    
    @SerializedName("completed_cycles")
    public int completedCycles;
    
    @SerializedName("breath_count")
    public int breathCount;
    
    @SerializedName("total_cycles")
    public int totalCycles;
    
    @SerializedName("session_duration_sec")
    public int sessionDurationSec;
    
    @SerializedName("inhale_accuracy")
    public int inhaleAccuracy;
    
    @SerializedName("hold_accuracy")
    public int holdAccuracy;
    
    @SerializedName("exhale_accuracy")
    public int exhaleAccuracy;
    
    @SerializedName("overall_accuracy")
    public int overallAccuracy;
}
