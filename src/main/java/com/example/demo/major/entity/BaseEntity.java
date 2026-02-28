package com.example.demo.major.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Transient;
import org.springframework.data.domain.Persistable;

public abstract class BaseEntity<ID> implements Persistable<ID> {
    @Transient
    private boolean isNew = true;

    @JsonIgnore
    @Override
    public boolean isNew() {
        return isNew;
    }

    public void setAsUpdate() {
        this.isNew = false;
    }
}
