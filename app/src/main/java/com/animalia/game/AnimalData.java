package com.animalia.game;

import android.content.Context;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Données des 20 animaux, habitats et alimentations. */
public class AnimalData {
    public static final String[] CATEGORIES = {"Mammifères", "Oiseaux", "Aquatiques", "Reptiles"};
    public static final String[] HABITATS = {"La forêt", "La mer", "La savane", "Le désert"};
    public static final String[] HABITAT_DESC = {
            "Un habitat riche en vie, plein d'arbres et d'ombre !",
            "Un habitat rempli d'eau et de vie marine.",
            "De grandes plaines d'herbe chaude, avec quelques arbres.",
            "Un lieu très sec et chaud, avec du sable et peu d'eau."};
    public static final String[] DIETS = {"Viande", "Herbes", "Poissons", "Fruits"};

    public static final List<Animal> ALL = Collections.unmodifiableList(Arrays.asList(
            new Animal("lion", "le", "Lion", "Mammifères", "La savane", "Viande"),
            new Animal("girafe", "la", "Girafe", "Mammifères", "La savane", "Herbes"),
            new Animal("elephant", "l'", "Éléphant", "Mammifères", "La savane", "Herbes"),
            new Animal("panda", "le", "Panda", "Mammifères", "La forêt", "Herbes"),
            new Animal("singe", "le", "Singe", "Mammifères", "La forêt", "Fruits"),
            new Animal("zebre", "le", "Zèbre", "Mammifères", "La savane", "Herbes"),
            new Animal("lapin", "le", "Lapin", "Mammifères", "La forêt", "Herbes"),
            new Animal("ours", "l'", "Ours", "Mammifères", "La forêt", "Fruits"),
            new Animal("dauphin", "le", "Dauphin", "Aquatiques", "La mer", "Poissons"),
            new Animal("poisson", "le", "Poisson", "Aquatiques", "La mer", "Herbes"),
            new Animal("tortue", "la", "Tortue", "Reptiles", "La mer", "Herbes"),
            new Animal("requin", "le", "Requin", "Aquatiques", "La mer", "Poissons"),
            new Animal("perroquet", "le", "Perroquet", "Oiseaux", "La forêt", "Fruits"),
            new Animal("aigle", "l'", "Aigle", "Oiseaux", "La forêt", "Viande"),
            new Animal("hibou", "le", "Hibou", "Oiseaux", "La forêt", "Viande"),
            new Animal("crocodile", "le", "Crocodile", "Reptiles", "La savane", "Viande"),
            new Animal("serpent", "le", "Serpent", "Reptiles", "Le désert", "Viande"),
            new Animal("chameau", "le", "Chameau", "Mammifères", "Le désert", "Herbes"),
            new Animal("renard", "le", "Renard", "Mammifères", "La forêt", "Viande"),
            new Animal("pingouin", "le", "Pingouin", "Oiseaux", "La mer", "Poissons")));

    public static List<Animal> byCategory(String category) {
        List<Animal> out = new ArrayList<>();
        for (Animal a : ALL) if (a.category.equals(category)) out.add(a);
        return out;
    }

    public static List<Animal> byHabitat(String habitat) {
        List<Animal> out = new ArrayList<>();
        for (Animal a : ALL) if (a.habitat.equals(habitat)) out.add(a);
        return out;
    }

    public static List<Animal> byDiet(String diet) {
        List<Animal> out = new ArrayList<>();
        for (Animal a : ALL) if (a.diet.equals(diet)) out.add(a);
        return out;
    }

    public static String names(List<Animal> list) {
        StringBuilder sb = new StringBuilder();
        for (Animal a : list) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(a.name);
        }
        return sb.toString();
    }

    /** Retrouve l'image (res/drawable/animal_xxx.xml) d'un animal. */
    public static int drawableId(Context c, String key) {
        return c.getResources().getIdentifier("animal_" + key, "drawable", c.getPackageName());
    }
}
