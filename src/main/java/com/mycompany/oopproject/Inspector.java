/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.oopproject;

/**
 *
 * @author nat40
 */

public class Inspector extends User {

    public Inspector(int userID, String userName, String email,String password, Integer managerUserID) {

        super(userID, userName, email, password,"Inspector", managerUserID);
    }
    
@Override
public String getDashboardMessage() {
    return "Inspector Dashboard : Manage inspections and damage reports.";
}

}
