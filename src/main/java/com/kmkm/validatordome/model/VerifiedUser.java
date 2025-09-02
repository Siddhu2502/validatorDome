package com.kmkm.validatordome.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class VerifiedUser {

    @Id
    private String kmkmId;
    
    private String name;
    private String dob;

    /**
     * JPA's no-arg cstr.
     */
    public VerifiedUser() {
    }


    public String getKmkmId() {
        return kmkmId;
    }

    public String getName() {
        return name;
    }

    public String getDob() {
        return dob;
    }


    public void setKmkmId(String kmkmId) {
        this.kmkmId = kmkmId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDob(String dob) {
        this.dob = dob;
    }
}