package com.animalia.game;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Une question du quiz avec 3 réponses. */
public class Question {
    public final Animal animal;
    public final String text;
    public final String[] options;
    public final int correct;
    public final String correctText;

    public Question(Animal animal, String text, String[] options, int correct, String correctText) {
        this.animal = animal;
        this.text = text;
        this.options = options;
        this.correct = correct;
        this.correctText = correctText;
    }

    /** Fabrique n questions au hasard (habitat ou alimentation). */
    public static List<Question> build(Random rnd, int n) {
        List<Animal> pool = new ArrayList<>(AnimalData.ALL);
        Collections.shuffle(pool, rnd);
        List<Question> out = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            Animal a = pool.get(i);
            boolean habitat = rnd.nextBoolean();
            String correct = habitat ? a.habitat : a.diet;
            String[] all = habitat ? AnimalData.HABITATS : AnimalData.DIETS;
            List<String> others = new ArrayList<>(Arrays.asList(all));
            others.remove(correct);
            Collections.shuffle(others, rnd);
            List<String> opts = new ArrayList<>();
            opts.add(correct);
            opts.add(others.get(0));
            opts.add(others.get(1));
            Collections.shuffle(opts, rnd);
            String text = habitat ? "Où vit " + a.label() + " ?" : "Que mange " + a.label() + " ?";
            out.add(new Question(a, text, opts.toArray(new String[0]), opts.indexOf(correct), correct));
        }
        return out;
    }
}
