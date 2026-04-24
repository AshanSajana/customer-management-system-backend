package com.example.customer_system.entity;

import javax.persistence.*;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "customer")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private LocalDate dob;

    @Column(nullable = false, unique = true)
    private String nic;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CustomerMobile> mobiles;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CustomerAddress> addresses;


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public LocalDate getDob() { return dob; }
    public void setDob(LocalDate dob) { this.dob = dob; }

    public String getNic() { return nic; }
    public void setNic(String nic) { this.nic = nic; }

    public List<CustomerMobile> getMobiles() { return mobiles; }

    public void setMobiles(List<CustomerMobile> mobiles) {
        this.mobiles = mobiles;

        if (mobiles != null) {
            for (CustomerMobile mobile : mobiles) {
                mobile.setCustomer(this);
            }
        }
    }

    public List<CustomerAddress> getAddresses() { return addresses; }

    public void setAddresses(List<CustomerAddress> addresses) {
        this.addresses = addresses;
        if (addresses != null) {
            for (CustomerAddress address : addresses) {
                address.setCustomer(this);
            }
        }
    }
}