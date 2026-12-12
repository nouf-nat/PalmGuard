/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.oopproject;

/**
 *
 * @author nat40
 */


public class Admin extends User {

    public Admin(int userID, String userName, String email, String password, Integer managerUserID) {
        super(userID, userName, email, password,"Admin", managerUserID);
    }
    
@Override
public String getDashboardMessage() {
    return "Admin Dashboard : Manage all system data and users.";
}

}
  

