/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.oopproject;

/**
 *
 * @author nat40
 */

public class FarmOwner extends User {

    public FarmOwner(int userID, String userName, String email,String password, Integer managerUserID) {

        super(userID, userName, email, password,"Farm Owner", managerUserID);
    }
    
@Override
public String getDashboardMessage() {
    return "Farm Owner Dashboard : Manage your farms and palms.";
}

}
