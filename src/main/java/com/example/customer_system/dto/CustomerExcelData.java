package com.example.customer_system.dto;

import com.alibaba.excel.annotation.ExcelProperty;

public class CustomerExcelData {


    @ExcelProperty("Name")
    private String name;

    @ExcelProperty("DOB")
    private String dob;

    @ExcelProperty("NIC")
    private String nic;

    @ExcelProperty("Mobiles")
    private String mobiles;

    @ExcelProperty("Addresses")
    private String addresses;

    @ExcelProperty("Family NICs")
    private String familyNics;


    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDob() { return dob; }
    public void setDob(String dob) { this.dob = dob; }

    public String getNic() { return nic; }
    public void setNic(String nic) { this.nic = nic; }

    public String getMobiles() { return mobiles; }
    public void setMobiles(String mobiles) { this.mobiles = mobiles; }

    public String getAddresses() { return addresses; }
    public void setAddresses(String addresses) { this.addresses = addresses; }

    public String getFamilyNics() { return familyNics; }
    public void setFamilyNics(String familyNics) { this.familyNics = familyNics; }
}