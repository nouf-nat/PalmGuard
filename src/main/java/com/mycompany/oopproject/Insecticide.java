/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.oopproject;

/**
 *
 * @author nat40
 */


public class Insecticide extends Pesticide {

    public Insecticide(int id, String name) {
        super(id, name, "Insecticide");
    }

    public String getPesticideCategory() {
        return "Insecticide";
    }
}
