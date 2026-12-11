package com.campus.activity.dto;

public class ActivityQuery {
    private String keyword;
    private String category;
    private String status;
    private String college;
    private String sort = "time";

    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCollege() { return college; }
    public void setCollege(String college) { this.college = college; }
    public String getSort() { return sort; }
    public void setSort(String sort) { this.sort = sort; }
}
