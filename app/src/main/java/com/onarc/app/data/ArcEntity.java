package com.onarc.app.data;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "arcs",
        foreignKeys = @ForeignKey(
                entity = DialEntity.class,
                parentColumns = "dialId",
                childColumns = "dialId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {
                @Index(value = "dialId")
        }
)

public class ArcEntity {

    @PrimaryKey(autoGenerate = true)
    private long arcId;
    private long dialId;

    // Core fields
    private String name;
    private String emoji;
    private String notes;
    private int startMinute;
    private int endMinute;
    private int color;

    // Behaviors
    private boolean focusEnabled;
    private boolean isDefault;

    // Nudges
    private int nudgeMinutesBefore;
    private boolean nudgeEnabled;
    private boolean nudgeVibrate;
    private boolean nudgeSound;

    // Default Constructor required by Room
    public ArcEntity() {
    }

    // --- Getters & Setters ---

    public long getArcId() {
        return arcId;
    }

    public void setArcId(long arcId) {
        this.arcId = arcId;
    }

    public long getDialId() {
        return dialId;
    }

    public void setDialId(long dialId) {
        this.dialId = dialId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmoji() {
        return emoji;
    }

    public void setEmoji(String emoji) {
        this.emoji = emoji;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public int getStartMinute() {
        return startMinute;
    }

    public void setStartMinute(int startMinute) {
        this.startMinute = startMinute;
    }

    public int getEndMinute() {
        return endMinute;
    }

    public void setEndMinute(int endMinute) {
        this.endMinute = endMinute;
    }

    public int getColor() {
        return color;
    }

    public void setColor(int color) {
        this.color = color;
    }

    public boolean isFocusEnabled() {
        return focusEnabled;
    }

    public void setFocusEnabled(boolean focusEnabled) {
        this.focusEnabled = focusEnabled;
    }

    public boolean isDefault() {
        return isDefault;
    }

    public void setDefault(boolean isDefault) {
        this.isDefault = isDefault;
    }

    public int getNudgeMinutesBefore() {
        return nudgeMinutesBefore;
    }

    public void setNudgeMinutesBefore(int nudgeMinutesBefore) {
        this.nudgeMinutesBefore = nudgeMinutesBefore;
    }

    public boolean isNudgeEnabled() {
        return nudgeEnabled;
    }

    public void setNudgeEnabled(boolean nudgeEnabled) {
        this.nudgeEnabled = nudgeEnabled;
    }

    public boolean isNudgeVibrate() {
        return nudgeVibrate;
    }

    public void setNudgeVibrate(boolean nudgeVibrate) {
        this.nudgeVibrate = nudgeVibrate;
    }

    public boolean isNudgeSound() {
        return nudgeSound;
    }

    public void setNudgeSound(boolean nudgeSound) {
        this.nudgeSound = nudgeSound;
    }
}