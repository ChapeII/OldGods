/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package greekmythology;

// 1. Defines blessing and symbol data that can be displayed by either the GUI or CLI.
public interface Worshipable {
    String grantBlessing(String worshipperName, String prayer);
    String getSacredSymbol();
}

