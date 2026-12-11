package com.orphanageconnect.enums;

import java.util.Arrays;
import java.util.List;

public enum TamilNaduDistrict {
    ARIYALUR("Ariyalur"),
    CHENGALPATTU("Chengalpattu"),
    CHENNAI("Chennai"),
    COIMBATORE("Coimbatore"),
    CUDDALORE("Cuddalore"),
    DHARMAPURI("Dharmapuri"),
    DINDIGUL("Dindigul"),
    ERODE("Erode"),
    KALLAKURICHI("Kallakurichi"),
    KANCHIPURAM("Kanchipuram"),
    KANYAKUMARI("Kanyakumari"),
    KARUR("Karur"),
    KRISHNAGIRI("Krishnagiri"),
    MADURAI("Madurai"),
    MAYILADUTHURAI("Mayiladuthurai"),
    NAGAPATTINAM("Nagapattinam"),
    NAMAKKAL("Namakkal"),
    NILGIRIS("Nilgiris"),
    PERAMBALUR("Perambalur"),
    PUDUKKOTTAI("Pudukkottai"),
    RAMANATHAPURAM("Ramanathapuram"),
    RANIPET("Ranipet"),
    SALEM("Salem"),
    SIVAGANGA("Sivaganga"),
    TENKASI("Tenkasi"),
    THANJAVUR("Thanjavur"),
    THENI("Theni"),
    THOOTHUKUDI("Thoothukudi (Tuticorin)"),
    TIRUCHIRAPPALLI("Tiruchirappalli (Trichy)"),
    TIRUNELVELI("Tirunelveli"),
    TIRUPATHUR("Tirupathur"),
    TIRUPPUR("Tiruppur"),
    TIRUVALLUR("Tiruvallur"),
    TIRUVANNAMALAI("Tiruvannamalai"),
    TIRUVARUR("Tiruvarur"),
    VELLORE("Vellore"),
    VILUPPURAM("Viluppuram"),
    VIRUDHUNAGAR("Virudhunagar");

    private final String displayName;

    TamilNaduDistrict(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static List<TamilNaduDistrict> getAllDistricts() {
        return Arrays.asList(values());
    }

    public static TamilNaduDistrict fromString(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        String clean = text.trim();
        for (TamilNaduDistrict d : TamilNaduDistrict.values()) {
            if (d.name().equalsIgnoreCase(clean) || d.displayName.equalsIgnoreCase(clean)) {
                return d;
            }
        }
        return null;
    }
}
