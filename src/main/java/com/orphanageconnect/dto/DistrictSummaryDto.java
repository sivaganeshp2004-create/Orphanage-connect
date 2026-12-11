package com.orphanageconnect.dto;

public class DistrictSummaryDto {

    private String code;
    private String displayName;
    private long orphanageCount;

    public DistrictSummaryDto() {
    }

    public DistrictSummaryDto(String code, String displayName, long orphanageCount) {
        this.code = code;
        this.displayName = displayName;
        this.orphanageCount = orphanageCount;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public long getOrphanageCount() {
        return orphanageCount;
    }

    public void setOrphanageCount(long orphanageCount) {
        this.orphanageCount = orphanageCount;
    }
}
