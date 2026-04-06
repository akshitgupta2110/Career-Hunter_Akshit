package com.example.demo.service;

import java.util.List;

public class JobSearchCriteria {
    private List<String> locations;
    private List<String> countries;
    private Integer minSalary;
    private Integer maxSalary;
    private List<String> roleTitles;
    private List<String> companies;
    private List<String> industries;
    private List<String> requiredSkills;
    private Boolean remoteOnly;
    private Boolean hybridOnly;
    private Boolean openToRelocation;
    private String sortBy; // salary, recency, match

    public JobSearchCriteria() {}

    public List<String> getLocations() { return locations; }
    public void setLocations(List<String> locations) { this.locations = locations; }

    public List<String> getCountries() { return countries; }
    public void setCountries(List<String> countries) { this.countries = countries; }

    public Integer getMinSalary() { return minSalary; }
    public void setMinSalary(Integer minSalary) { this.minSalary = minSalary; }

    public Integer getMaxSalary() { return maxSalary; }
    public void setMaxSalary(Integer maxSalary) { this.maxSalary = maxSalary; }

    public List<String> getRoleTitles() { return roleTitles; }
    public void setRoleTitles(List<String> roleTitles) { this.roleTitles = roleTitles; }

    public List<String> getCompanies() { return companies; }
    public void setCompanies(List<String> companies) { this.companies = companies; }

    public List<String> getIndustries() { return industries; }
    public void setIndustries(List<String> industries) { this.industries = industries; }

    public List<String> getRequiredSkills() { return requiredSkills; }
    public void setRequiredSkills(List<String> requiredSkills) { this.requiredSkills = requiredSkills; }

    public Boolean getRemoteOnly() { return remoteOnly; }
    public boolean isRemoteOnly() { return remoteOnly != null && remoteOnly; }
    public void setRemoteOnly(Boolean remoteOnly) { this.remoteOnly = remoteOnly; }

    public Boolean getHybridOnly() { return hybridOnly; }
    public boolean isHybridOnly() { return hybridOnly != null && hybridOnly; }
    public void setHybridOnly(Boolean hybridOnly) { this.hybridOnly = hybridOnly; }

    public Boolean getOpenToRelocation() { return openToRelocation; }
    public boolean isOpenToRelocation() { return openToRelocation != null && openToRelocation; }
    public void setOpenToRelocation(Boolean openToRelocation) { this.openToRelocation = openToRelocation; }

    public String getSortBy() { return sortBy; }
    public void setSortBy(String sortBy) { this.sortBy = sortBy; }
    
    public boolean isSortBySalary() { return "salary".equalsIgnoreCase(sortBy); }
}
