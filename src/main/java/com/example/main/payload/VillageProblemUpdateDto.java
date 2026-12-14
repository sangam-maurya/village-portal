
package com.example.main.payload;

import jakarta.validation.constraints.Size;

public class VillageProblemUpdateDto {

    @Size(min = 5, max = 100,
          message = "Title must be between 5 and 100 characters")
    private String title;

    @Size(min = 10, max = 500,
          message = "Description must be between 10 and 500 characters")
    private String description;

    private String category;

    private String priority;

    private String status;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
