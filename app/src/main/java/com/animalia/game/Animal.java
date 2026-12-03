package com.animalia.game;

/** Un animal du jeu. */
public class Animal {
    public final String key, det, name, category, habitat, diet;

    public Animal(String key, String det, String name, String category, String habitat, String diet) {
        this.key = key;
        this.det = det;
        this.name = name;
        this.category = category;
        this.habitat = habitat;
        this.diet = diet;
    }

    /** Ex : "le Lion" ou "l'Éléphant". */
    public String label() {
        return det.endsWith("'") ? det + name : det + " " + name;
    }

    /** Ex : "Le Lion". */
    public String labelCap() {
        String l = label();
        return Character.toUpperCase(l.charAt(0)) + l.substring(1);
    }
}
