package com.sangramjit.RagApp.common;

import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

//Soft delete allows preserve history without deleting the actual thing from the db
//It enables easy recovery data is hidden from normal queries but row is kept in the db
import java.time.Instant;

@MappedSuperclass
@Getter
@Setter
public abstract class SoftDeletableEntity extends AuditableEntity{

    private Instant deletedAt;

    //Check Whether entity has been deleted or not
    public boolean isDeleted(){
        return deletedAt!=null;
    }

    public void softDelete(){
        this.deletedAt=Instant.now();
    }
}
