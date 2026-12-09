package vn.edu.hcmute.catalog;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "catalog_seed")
class DemoSeed {
    @Id
    private String name;

    protected DemoSeed() {
    }

    DemoSeed(String name) {
        this.name = name;
    }
}
