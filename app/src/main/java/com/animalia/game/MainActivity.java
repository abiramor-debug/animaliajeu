package com.animalia.game;

import android.app.Activity;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Activité unique : chaque écran est un fichier XML (screen_01 ... screen_20).
 * show(layout) affiche l'écran puis bind(layout) relie les boutons au code.
 */
public class MainActivity extends Activity {

    private static final int QUIZ_SIZE = 5;
    private static final long DAILY_TIME = 60000;

    private int current;
    private List<Animal> list = new ArrayList<>();
    private int index;
    private int habitatIndex;
    private List<Question> quiz = new ArrayList<>();
    private int qIndex, score;
    private boolean daily;
    private CountDownTimer timer;
    private long timeLeft = DAILY_TIME;
    private MediaPlayer music;
    private ToneGenerator tone;
    private final Random rnd = new Random();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            tone = new ToneGenerator(AudioManager.STREAM_MUSIC, 80);
        } catch (RuntimeException e) {
            tone = null;
        }
        show(R.layout.screen_01_accueil);
    }

    // ---------- outils ----------

    private void show(int layout) {
        current = layout;
        try {
            setContentView(layout);
            bind(layout);
        } catch (Exception e) {
            current = R.layout.screen_19_erreur;
            setContentView(current);
            bind(current);
        }
    }

    private void click(int id, View.OnClickListener l) {
        View v = findViewById(id);
        if (v != null) v.setOnClickListener(l);
    }

    private void text(int id, String s) {
        TextView t = findViewById(id);
        if (t != null) t.setText(s);
    }

    private void image(int id, int res) {
        ImageView v = findViewById(id);
        if (v != null) v.setImageResource(res);
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    private void menu() {
        show(R.layout.screen_02_menu);
    }

    // ---------- liaison écran par écran ----------

    private void bind(int layout) {
        if (layout == R.layout.screen_01_accueil) {
            click(R.id.btn_start, v -> menu());

        } else if (layout == R.layout.screen_02_menu) {
            click(R.id.btn_discover, v -> show(R.layout.screen_03_categories));
            click(R.id.btn_habitats, v -> show(R.layout.screen_05_habitats));
            click(R.id.btn_food, v -> show(R.layout.screen_07_alimentation));
            click(R.id.btn_quiz, v -> startQuiz(false));
            click(R.id.btn_daily, v -> show(R.layout.screen_17_defi));
            click(R.id.btn_collection, v -> show(R.layout.screen_18_collection));
            click(R.id.btn_settings, v -> show(R.layout.screen_12_parametres));
            click(R.id.btn_help, v -> show(R.layout.screen_13_aide));
            click(R.id.btn_about, v -> show(R.layout.screen_14_apropos));
            click(R.id.btn_home, v -> show(R.layout.screen_01_accueil));

        } else if (layout == R.layout.screen_03_categories) {
            int[] tiles = {R.id.tile_cat_0, R.id.tile_cat_1, R.id.tile_cat_2, R.id.tile_cat_3};
            for (int i = 0; i < tiles.length; i++) {
                final String cat = AnimalData.CATEGORIES[i];
                click(tiles[i], v -> openList(AnimalData.byCategory(cat)));
            }
            click(R.id.btn_back, v -> menu());

        } else if (layout == R.layout.screen_04_fiche_animal) {
            bindAnimalCard();

        } else if (layout == R.layout.screen_05_habitats) {
            int[] tiles = {R.id.tile_hab_0, R.id.tile_hab_1, R.id.tile_hab_2, R.id.tile_hab_3};
            for (int i = 0; i < tiles.length; i++) {
                final int h = i;
                click(tiles[i], v -> {
                    habitatIndex = h;
                    show(R.layout.screen_06_detail_habitat);
                });
            }
            click(R.id.btn_back, v -> menu());

        } else if (layout == R.layout.screen_06_detail_habitat) {
            String hab = AnimalData.HABITATS[habitatIndex];
            List<Animal> animals = AnimalData.byHabitat(hab);
            text(R.id.txt_hab_title, hab);
            text(R.id.txt_hab_desc, AnimalData.HABITAT_DESC[habitatIndex]);
            text(R.id.txt_hab_animals, "Animaux : " + AnimalData.names(animals));
            if (!animals.isEmpty()) image(R.id.img_hab, AnimalData.drawableId(this, animals.get(0).key));
            click(R.id.btn_back, v -> show(R.layout.screen_05_habitats));

        } else if (layout == R.layout.screen_07_alimentation) {
            int[] tiles = {R.id.tile_food_0, R.id.tile_food_1, R.id.tile_food_2, R.id.tile_food_3};
            for (int i = 0; i < tiles.length; i++) {
                final String diet = AnimalData.DIETS[i];
                click(tiles[i], v -> text(R.id.txt_food_result,
                        diet + " : " + AnimalData.names(AnimalData.byDiet(diet))));
            }
            click(R.id.btn_back, v -> menu());

        } else if (layout == R.layout.screen_08_quiz_question) {
            bindQuestion();

        } else if (layout == R.layout.screen_09_bonne_reponse) {
            text(R.id.txt_good_msg, "C'est " + quiz.get(qIndex).correctText + " !");
            click(R.id.btn_next_q, v -> nextQuestion());

        } else if (layout == R.layout.screen_10_mauvaise_reponse) {
            text(R.id.txt_correct_is, quiz.get(qIndex).correctText);
            click(R.id.btn_retry, v -> show(R.layout.screen_08_quiz_question));

        } else if (layout == R.layout.screen_11_resultat) {
            text(R.id.txt_score, "Score : " + score + " / " + quiz.size());
            text(R.id.txt_result_msg, score >= 3 ? "Tu as bien répondu !" : "Continue, tu vas y arriver !");
            click(R.id.btn_replay, v -> startQuiz(false));
            click(R.id.btn_menu, v -> menu());

        } else if (layout == R.layout.screen_12_parametres) {
            Switch musicSw = findViewById(R.id.tgl_music);
            Switch soundSw = findViewById(R.id.tgl_sound);
            musicSw.setChecked(Prefs.isMusicOn(this));
            soundSw.setChecked(Prefs.isSoundOn(this));
            musicSw.setOnCheckedChangeListener((b, on) -> {
                Prefs.setMusicOn(this, on);
                if (on) startMusic(); else stopMusic();
            });
            soundSw.setOnCheckedChangeListener((b, on) -> Prefs.setSoundOn(this, on));
            click(R.id.btn_back, v -> menu());

        } else if (layout == R.layout.screen_13_aide || layout == R.layout.screen_14_apropos) {
            click(R.id.btn_ok, v -> menu());

        } else if (layout == R.layout.screen_15_pause) {
            click(R.id.btn_resume, v -> {
                if (daily) startTimer();
                show(R.layout.screen_08_quiz_question);
            });
            click(R.id.btn_menu, v -> {
                stopTimer();
                menu();
            });
            click(R.id.btn_quit, v -> finish());

        } else if (layout == R.layout.screen_16_victoire) {
            click(R.id.btn_replay, v -> startQuiz(false));
            click(R.id.btn_menu, v -> menu());

        } else if (layout == R.layout.screen_17_defi) {
            click(R.id.btn_start_daily, v -> startQuiz(true));
            click(R.id.btn_back, v -> menu());

        } else if (layout == R.layout.screen_18_collection) {
            bindCollection();

        } else if (layout == R.layout.screen_19_erreur) {
            click(R.id.btn_retry, v -> menu());
            click(R.id.btn_menu, v -> show(R.layout.screen_01_accueil));

        } else if (layout == R.layout.screen_20_fin) {
            text(R.id.txt_final_score, "Score : " + score + " / " + quiz.size());
            click(R.id.btn_menu, v -> menu());
        }
    }

    // ---------- fiche animal ----------

    private void openList(List<Animal> animals) {
        list = animals;
        index = 0;
        show(R.layout.screen_04_fiche_animal);
    }

    private void bindAnimalCard() {
        Animal a = list.get(index);
        Prefs.addDiscovered(this, a.key);
        image(R.id.img_animal, AnimalData.drawableId(this, a.key));
        text(R.id.txt_name, a.labelCap());
        text(R.id.txt_category, "Catégorie : " + a.category);
        text(R.id.txt_habitat, "Habitat : " + a.habitat);
        text(R.id.txt_diet, "Alimentation : " + a.diet);
        click(R.id.btn_prev, v -> {
            index = (index - 1 + list.size()) % list.size();
            show(R.layout.screen_04_fiche_animal);
        });
        click(R.id.btn_next, v -> {
            index = (index + 1) % list.size();
            show(R.layout.screen_04_fiche_animal);
        });
        click(R.id.btn_back, v -> menu());
    }

    // ---------- quiz ----------

    private void startQuiz(boolean isDaily) {
        daily = isDaily;
        quiz = Question.build(rnd, QUIZ_SIZE);
        qIndex = 0;
        score = 0;
        stopTimer();
        if (daily) {
            timeLeft = DAILY_TIME;
            startTimer();
        }
        show(R.layout.screen_08_quiz_question);
    }

    private void bindQuestion() {
        Question q = quiz.get(qIndex);
        image(R.id.img_q, AnimalData.drawableId(this, q.animal.key));
        text(R.id.txt_question, q.text);
        updateProgress();
        int[] ids = {R.id.btn_a1, R.id.btn_a2, R.id.btn_a3};
        for (int i = 0; i < ids.length; i++) {
            final int choice = i;
            Button b = findViewById(ids[i]);
            b.setText(q.options[i]);
            b.setOnClickListener(v -> answer(choice));
        }
        click(R.id.btn_pause, v -> {
            stopTimer();
            show(R.layout.screen_15_pause);
        });
    }

    private void updateProgress() {
        if (quiz.isEmpty()) return;
        String s = "Question " + (qIndex + 1) + " / " + quiz.size();
        if (daily) s += "  -  " + (timeLeft / 1000) + " s";
        text(R.id.txt_progress, s);
    }

    private void answer(int choice) {
        Question q = quiz.get(qIndex);
        if (choice == q.correct) {
            score++;
            beep(true);
            show(R.layout.screen_09_bonne_reponse);
        } else {
            beep(false);
            show(R.layout.screen_10_mauvaise_reponse);
        }
    }

    private void nextQuestion() {
        qIndex++;
        if (qIndex >= quiz.size()) finishQuiz();
        else show(R.layout.screen_08_quiz_question);
    }

    private void finishQuiz() {
        stopTimer();
        Prefs.setBestScore(this, score);
        if (daily) show(R.layout.screen_20_fin);
        else if (score == quiz.size()) show(R.layout.screen_16_victoire);
        else show(R.layout.screen_11_resultat);
    }

    private void startTimer() {
        stopTimer();
        timer = new CountDownTimer(timeLeft, 1000) {
            @Override
            public void onTick(long ms) {
                timeLeft = ms;
                if (current == R.layout.screen_08_quiz_question) updateProgress();
            }

            @Override
            public void onFinish() {
                timeLeft = 0;
                finishQuiz();
            }
        }.start();
    }

    private void stopTimer() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    // ---------- collection ----------

    private void bindCollection() {
        GridLayout grid = findViewById(R.id.grid);
        final Set<String> found = Prefs.getDiscovered(this);
        int size = dp(72);
        for (final Animal a : AnimalData.ALL) {
            ImageView iv = new ImageView(this);
            iv.setImageResource(AnimalData.drawableId(this, a.key));
            GridLayout.LayoutParams p = new GridLayout.LayoutParams();
            p.width = size;
            p.height = size;
            p.setMargins(dp(4), dp(4), dp(4), dp(4));
            iv.setLayoutParams(p);
            boolean known = found.contains(a.key);
            iv.setAlpha(known ? 1f : 0.2f);
            if (known) {
                iv.setOnClickListener(v -> {
                    List<Animal> one = new ArrayList<>();
                    one.add(a);
                    openList(one);
                });
            }
            grid.addView(iv);
        }
        text(R.id.txt_collection_count, found.size() + " / " + AnimalData.ALL.size() + " animaux découverts");
        click(R.id.btn_back, v -> menu());
    }

    // ---------- sons et musique ----------

    private void beep(boolean good) {
        if (tone != null && Prefs.isSoundOn(this)) {
            tone.startTone(good ? ToneGenerator.TONE_PROP_ACK : ToneGenerator.TONE_PROP_NACK, 200);
        }
    }

    /** Joue res/raw/music.mp3 s'il existe (ajoute ton fichier de musique ici). */
    private void startMusic() {
        if (music != null || !Prefs.isMusicOn(this)) return;
        int id = getResources().getIdentifier("music", "raw", getPackageName());
        if (id == 0) return;
        music = MediaPlayer.create(this, id);
        if (music != null) {
            music.setLooping(true);
            music.start();
        }
    }

    private void stopMusic() {
        if (music != null) {
            music.release();
            music = null;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        startMusic();
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopMusic();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopTimer();
        stopMusic();
        if (tone != null) tone.release();
    }

    @Override
    public void onBackPressed() {
        if (current == R.layout.screen_01_accueil) {
            super.onBackPressed();
        } else if (current == R.layout.screen_02_menu) {
            show(R.layout.screen_01_accueil);
        } else {
            stopTimer();
            menu();
        }
    }
}
