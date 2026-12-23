package com.rentnow.api.model;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity @Table(name = "media_files")
public class MediaFile {
    @Id public String name;
    @Column(name = "owner_id") public UUID ownerId;
    @Column(name = "content_type", nullable = false) public String contentType;
}
