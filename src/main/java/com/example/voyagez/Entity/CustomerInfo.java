package com.example.voyagez.Entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "customer_info")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class CustomerInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "email", nullable = false, length = 100)
    private String email;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "address", length = 255)
    private String address;

    @Column(name = "city", length = 50)
    private String city;

    @Column(name = "country", length = 50)
    private String country;

    // Constructeurs
    public CustomerInfo() {
        // Constructeur par défaut requis par JPA
    }

    public CustomerInfo(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public CustomerInfo(String name, String email, String phone) {
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    public CustomerInfo(String name, String email, String phone,
                        String address, String city, String country) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.city = city;
        this.country = country;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    // Méthodes utilitaires
    public String getFullAddress() {
        StringBuilder addressBuilder = new StringBuilder();
        if (address != null && !address.isEmpty()) {
            addressBuilder.append(address);
        }
        if (city != null && !city.isEmpty()) {
            if (addressBuilder.length() > 0) {
                addressBuilder.append(", ");
            }
            addressBuilder.append(city);
        }
        if (country != null && !country.isEmpty()) {
            if (addressBuilder.length() > 0) {
                addressBuilder.append(", ");
            }
            addressBuilder.append(country);
        }
        return addressBuilder.toString();
    }

    public boolean hasCompleteInfo() {
        return name != null && !name.isEmpty() &&
                email != null && !email.isEmpty() &&
                phone != null && !phone.isEmpty() &&
                address != null && !address.isEmpty() &&
                city != null && !city.isEmpty() &&
                country != null && !country.isEmpty();
    }

    public void updateFrom(CustomerInfo other) {
        if (other.name != null) {
            this.name = other.name;
        }
        if (other.email != null) {
            this.email = other.email;
        }
        if (other.phone != null) {
            this.phone = other.phone;
        }
        if (other.address != null) {
            this.address = other.address;
        }
        if (other.city != null) {
            this.city = other.city;
        }
        if (other.country != null) {
            this.country = other.country;
        }
    }

    // Méthodes equals et hashCode pour une comparaison correcte
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        CustomerInfo that = (CustomerInfo) o;

        if (!email.equals(that.email)) return false;
        return name.equals(that.name);
    }

    @Override
    public int hashCode() {
        int result = email.hashCode();
        result = 31 * result + name.hashCode();
        return result;
    }

    @Override
    public String toString() {
        return "CustomerInfo{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", address='" + address + '\'' +
                ", city='" + city + '\'' +
                ", country='" + country + '\'' +
                '}';
    }

    // Builder pattern pour une création facile
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String name;
        private String email;
        private String phone;
        private String address;
        private String city;
        private String country;

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder email(String email) {
            this.email = email;
            return this;
        }

        public Builder phone(String phone) {
            this.phone = phone;
            return this;
        }

        public Builder address(String address) {
            this.address = address;
            return this;
        }

        public Builder city(String city) {
            this.city = city;
            return this;
        }

        public Builder country(String country) {
            this.country = country;
            return this;
        }

        public CustomerInfo build() {
            CustomerInfo customerInfo = new CustomerInfo();
            customerInfo.setName(name);
            customerInfo.setEmail(email);
            customerInfo.setPhone(phone);
            customerInfo.setAddress(address);
            customerInfo.setCity(city);
            customerInfo.setCountry(country);
            return customerInfo;
        }
    }
}