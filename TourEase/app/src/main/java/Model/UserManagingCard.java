package Model;

import android.widget.Button;

import java.io.Serializable;

public class UserManagingCard implements Serializable {

    private String id;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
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

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getActive_button() {
        return active_button;
    }

    public void setActive_button(String active_button) {
        this.active_button = active_button;
    }

    public UserManagingCard(String id, String image, String name, String email, String mobile, String role, String active_button) {
        this.id = id;
        this.image = image;
        this.name = name;
        this.email = email;
        this.mobile = mobile;
        this.role = role;
        this.active_button = active_button;
    }

    private String image;
    private String name;
    private String email;
    private String mobile;
    private String role;
    private String active_button;


}
